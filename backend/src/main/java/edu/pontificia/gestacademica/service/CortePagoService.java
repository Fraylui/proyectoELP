package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.dto.CortePagoDTO;
import edu.pontificia.gestacademica.model.CortePago;
import edu.pontificia.gestacademica.model.Pago;
import edu.pontificia.gestacademica.model.Usuario;
import edu.pontificia.gestacademica.model.Auditoria;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar cortes de pago (quincenales y mensuales)
 */
@Service
public class CortePagoService {

    @Autowired
    private CortePagoRepository cortePagoRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private PdfGenerationService pdfGenerationService;

    /**
     * Crea un nuevo corte de pago
     */
    @Transactional
    public CortePago crearCortePago(LocalDate fechaInicio, LocalDate fechaFin, CortePago.TipoCorte tipoCorte) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Validar que no exista un corte para el mismo rango de fechas
        cortePagoRepository.findByFechaInicioAndFechaFin(fechaInicio, fechaFin)
                .ifPresent(corte -> {
                    throw new RuntimeException("Ya existe un corte para el rango de fechas especificado");
                });

        // Generar nombre del corte
        String nombreCorte = generarNombreCorte(fechaInicio, fechaFin, tipoCorte);

        CortePago corte = new CortePago();
        corte.setFechaInicio(fechaInicio);
        corte.setFechaFin(fechaFin);
        corte.setTipoCorte(tipoCorte);
        corte.setNombreCorte(nombreCorte);
        corte.setEstado(CortePago.EstadoCorte.PENDIENTE);
        corte.setArchivoPdfUrl(null); // Se establecerá cuando se genere el PDF
        corte.setGeneradoPor(usuario);
        corte.setFechaGeneracion(LocalDateTime.now());

        corte = cortePagoRepository.save(corte);

        // Registrar auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.CREAR,
                "CortePago",
                corte.getId(),
                null,
                null,
                null,
                true,
                null
        );

        return corte;
    }

    /**
     * Asocia pagos a un corte
     */
    @Transactional
    public void asociarPagosACorte(Long corteId, List<Long> pagoIds) {
        CortePago corte = cortePagoRepository.findById(corteId)
                .orElseThrow(() -> new RuntimeException("Corte no encontrado"));

        for (Long pagoId : pagoIds) {
            Pago pago = pagoRepository.findById(pagoId)
                    .orElseThrow(() -> new RuntimeException("Pago no encontrado: " + pagoId));
            pago.setCortePago(corte);
            pagoRepository.save(pago);
        }
    }

    /**
     * Genera el PDF del corte y lo envía a RRHH
     */
    @Transactional
    public void generarYEnviarPDFCorte(Long corteId, String archivoPdfPath) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        CortePago corte = cortePagoRepository.findById(corteId)
                .orElseThrow(() -> new RuntimeException("Corte no encontrado"));

        // Si no se proporciona ruta, generar el PDF automáticamente
        String rutaFinal = archivoPdfPath;
        if (rutaFinal == null || rutaFinal.trim().isEmpty()) {
            try {
                rutaFinal = pdfGenerationService.generarPdfCorte(corte);
            } catch (Exception e) {
                throw new RuntimeException("Error al generar PDF del corte: " + e.getMessage(), e);
            }
        }

        corte.setArchivoPdfUrl(rutaFinal);
        corte.setEstado(CortePago.EstadoCorte.ENVIADO_RRHH);
        corte.setEnviadoPor(usuario);
        corte.setFechaEnvioRRHH(LocalDateTime.now());

        cortePagoRepository.save(corte);
    }

    /**
     * Confirma recepción del corte por RRHH
     */
    @Transactional
    public void confirmarRecepcionRRHH(Long corteId) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        CortePago corte = cortePagoRepository.findById(corteId)
                .orElseThrow(() -> new RuntimeException("Corte no encontrado"));

        corte.setEstado(CortePago.EstadoCorte.RECIBIDO_RRHH);
        corte.setRecibidoPor(usuario);
        corte.setFechaRecepcionRRHH(LocalDateTime.now());

        cortePagoRepository.save(corte);
    }

    /**
     * Obtiene todos los cortes por estado
     */
    public List<CortePago> obtenerCortesPorEstado(CortePago.EstadoCorte estado) {
        return cortePagoRepository.findByEstadoOrderByFechaCreacionDesc(estado);
    }

    /**
     * Obtiene todos los cortes
     */
    public List<CortePago> obtenerTodosLosCortes() {
        return cortePagoRepository.findAll();
    }

    /**
     * Obtiene todos los cortes como DTOs
     */
    public List<CortePagoDTO> obtenerTodosLosCortesDTO() {
        return cortePagoRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene un corte por ID como DTO
     */
    public CortePagoDTO obtenerCortePorIdDTO(Long id) {
        CortePago corte = cortePagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Corte no encontrado"));
        return convertirADTO(corte);
    }

    /**
     * Crea un corte de pago y retorna DTO
     */
    @Transactional
    public CortePagoDTO crearCortePagoDTO(LocalDate fechaInicio, LocalDate fechaFin, CortePago.TipoCorte tipoCorte) {
        CortePago corte = crearCortePago(fechaInicio, fechaFin, tipoCorte);
        return convertirADTO(corte);
    }

    /**
     * Envía corte a RRHH y retorna DTO
     */
    @Transactional
    public CortePagoDTO enviarCorteARRHHDTO(Long corteId, String archivoPdfPath) {
        generarYEnviarPDFCorte(corteId, archivoPdfPath);
        CortePago corte = cortePagoRepository.findById(corteId)
                .orElseThrow(() -> new RuntimeException("Corte no encontrado"));
        return convertirADTO(corte);
    }

    /**
     * Confirma recepción y retorna DTO
     */
    @Transactional
    public CortePagoDTO confirmarRecepcionRRHHDTO(Long corteId) {
        confirmarRecepcionRRHH(corteId);
        CortePago corte = cortePagoRepository.findById(corteId)
                .orElseThrow(() -> new RuntimeException("Corte no encontrado"));
        return convertirADTO(corte);
    }

    /**
     * Convierte entidad CortePago a DTO
     */
    private CortePagoDTO convertirADTO(CortePago corte) {
        CortePagoDTO dto = new CortePagoDTO();
        dto.setId(corte.getId());
        dto.setTipoCorte(corte.getTipoCorte() != null ? corte.getTipoCorte().name() : null);
        dto.setFechaInicio(corte.getFechaInicio());
        dto.setFechaFin(corte.getFechaFin());
        if (corte.getFechaInicio() != null) {
            dto.setMes(corte.getFechaInicio().getMonthValue());
            dto.setAnio(corte.getFechaInicio().getYear());
        }
        dto.setEstado(corte.getEstado() != null ? corte.getEstado().name() : null);
        dto.setNombreCorte(corte.getNombreCorte());
        dto.setArchivoPdfUrl(corte.getArchivoPdfUrl());
        if (corte.getGeneradoPor() != null) {
            dto.setGeneradoPorId(corte.getGeneradoPor().getId());
            dto.setGeneradoPorNombre(corte.getGeneradoPor().getEmail());
        }
        dto.setFechaGeneracion(corte.getFechaGeneracion());
        if (corte.getEnviadoPor() != null) {
            dto.setEnviadoPorId(corte.getEnviadoPor().getId());
            dto.setEnviadoPorNombre(corte.getEnviadoPor().getEmail());
        }
        dto.setFechaEnvioRRHH(corte.getFechaEnvioRRHH());
        if (corte.getRecibidoPor() != null) {
            dto.setRecibidoPorId(corte.getRecibidoPor().getId());
            dto.setRecibidoPorNombre(corte.getRecibidoPor().getEmail());
        }
        dto.setFechaRecepcionRRHH(corte.getFechaRecepcionRRHH());
        dto.setFechaCreacion(corte.getFechaCreacion());
        dto.setFechaActualizacion(corte.getFechaActualizacion());
        
        // Calcular número de pagos y monto total
        List<Pago> pagos = pagoRepository.findByCortePago(corte);
        dto.setNumPagos(pagos.size());
        BigDecimal montoTotal = pagos.stream()
                .map(Pago::getMontoFinal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setMontoTotal(montoTotal);
        
        return dto;
    }

    /**
     * Genera nombre del corte basado en fechas y tipo
     */
    private String generarNombreCorte(LocalDate fechaInicio, LocalDate fechaFin, CortePago.TipoCorte tipoCorte) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
        String tipo = tipoCorte == CortePago.TipoCorte.QUINCENAL ? "Quincenal" : "Mensual";
        return String.format("Corte %s %s - %s", tipo,
                fechaInicio.format(formatter),
                fechaFin.format(formatter));
    }
}

