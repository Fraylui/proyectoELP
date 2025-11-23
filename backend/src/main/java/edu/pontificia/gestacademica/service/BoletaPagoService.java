package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.dto.BoletaPagoDTO;
import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar boletas de pago
 */
@Service
public class BoletaPagoService {

    private static final Logger logger = LoggerFactory.getLogger(BoletaPagoService.class);

    @Autowired
    private BoletaPagoRepository boletaPagoRepository;

    @Autowired
    private CortePagoRepository cortePagoRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private NotificacionService notificacionService;

    @Autowired
    private PdfGenerationService pdfGenerationService;

    /**
     * Genera boletas para todos los pagos de un corte
     */
    @Transactional
    public List<BoletaPago> generarBoletasParaCorte(Long corteId) {
        CortePago corte = cortePagoRepository.findById(corteId)
                .orElseThrow(() -> new RuntimeException("Corte no encontrado"));

        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Obtener todos los pagos del corte
        List<Pago> pagos = pagoRepository.findAll().stream()
                .filter(p -> p.getCortePago() != null && p.getCortePago().getId().equals(corteId))
                .collect(Collectors.toList());

        List<BoletaPago> boletas = pagos.stream()
                .map(pago -> {
                    // Verificar si ya existe una boleta para este pago
                    BoletaPago boletaExistente = boletaPagoRepository.findAll().stream()
                            .filter(b -> b.getPago().getId().equals(pago.getId()) && b.getVersion() == 1)
                            .findFirst()
                            .orElse(null);

                    if (boletaExistente != null) {
                        return boletaExistente;
                    }

                    // Crear nueva boleta
                    BoletaPago boleta = new BoletaPago();
                    boleta.setNumeroBoleta(generarNumeroBoleta(pago));
                    boleta.setDocente(pago.getDocente());
                    boleta.setPago(pago);
                    boleta.setCortePago(corte);
                    boleta.setEstado(BoletaPago.EstadoBoleta.GENERADA);
                    boleta.setArchivoPdfUrl(null); // Se establecerá cuando se genere el PDF
                    boleta.setFechaGeneracion(LocalDate.now());
                    boleta.setGeneradoPor(usuario);
                    boleta.setRequiereFirma(true);
                    boleta.setFirmado(false);
                    boleta.setVersion(1);

                    boleta = boletaPagoRepository.save(boleta);

                    // Generar PDF de la boleta
                    try {
                        String rutaPdf = pdfGenerationService.generarPdfBoleta(boleta);
                        boleta.setArchivoPdfUrl(rutaPdf);
                        boleta = boletaPagoRepository.save(boleta);
                    } catch (Exception e) {
                        logger.error("Error al generar PDF de boleta: {}", e.getMessage(), e);
                        // Continuar aunque falle la generación del PDF
                    }

                    return boleta;
                })
                .collect(Collectors.toList());

        // Actualizar estado del corte
        corte.setEstado(CortePago.EstadoCorte.BOLETAS_GENERADAS);
        cortePagoRepository.save(corte);

        return boletas;
    }

    /**
     * Envía boleta al docente
     */
    @Transactional
    public void enviarBoletaADocente(Long boletaId, String archivoPdfPath) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        BoletaPago boleta = boletaPagoRepository.findById(boletaId)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));

        boleta.setArchivoPdfUrl(archivoPdfPath);
        boleta.setEstado(BoletaPago.EstadoBoleta.ENVIADA_DOCENTE);
        boleta.setFechaEnvioDocente(LocalDateTime.now());
        boleta.setEnviadoPor(usuario);

        boleta = boletaPagoRepository.save(boleta);

        // Enviar notificación al docente
        if (boleta.getDocente().getUsuario() != null) {
            notificacionService.enviarNotificacionBoletaGenerada(
                    boleta.getDocente().getUsuario(),
                    boleta
            );
        }
    }

    /**
     * Docente confirma recepción de la boleta
     */
    @Transactional
    public void confirmarRecepcionDocente(Long boletaId) {
        BoletaPago boleta = boletaPagoRepository.findById(boletaId)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));

        boleta.setEstado(BoletaPago.EstadoBoleta.RECIBIDA_DOCENTE);
        boleta.setFechaRecepcionDocente(LocalDateTime.now());

        boletaPagoRepository.save(boleta);
    }

    /**
     * Docente registra observación sobre la boleta
     */
    @Transactional
    public void registrarObservacionDocente(Long boletaId, String observacion) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        BoletaPago boleta = boletaPagoRepository.findById(boletaId)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));

        boleta.setObservacionDocente(observacion);
        boleta.setEstado(BoletaPago.EstadoBoleta.OBSERVACION);

        boleta = boletaPagoRepository.save(boleta);

        // Notificar a RRHH
        notificacionService.enviarNotificacionObservacionBoleta(usuario, boleta);
    }

    /**
     * RRHH responde a la observación del docente
     */
    @Transactional
    public void responderObservacionRRHH(Long boletaId, String respuesta) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        BoletaPago boleta = boletaPagoRepository.findById(boletaId)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));

        boleta.setRespuestaRRHH(respuesta);
        boleta.setEstado(BoletaPago.EstadoBoleta.EN_REVISION_CONTABILIDAD);

        boleta = boletaPagoRepository.save(boleta);

        // Notificar a contabilidad
        notificacionService.enviarNotificacionAjusteNecesario(boleta);
    }

    /**
     * Contabilidad aplica ajuste y genera nueva boleta
     */
    @Transactional
    public BoletaPago aplicarAjusteContabilidad(Long boletaId, String ajuste, String nuevoPdfPath) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        BoletaPago boletaAnterior = boletaPagoRepository.findById(boletaId)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));

        // Crear nueva versión de la boleta
        BoletaPago nuevaBoleta = new BoletaPago();
        nuevaBoleta.setNumeroBoleta(boletaAnterior.getNumeroBoleta() + "-V" + (boletaAnterior.getVersion() + 1));
        nuevaBoleta.setDocente(boletaAnterior.getDocente());
        nuevaBoleta.setPago(boletaAnterior.getPago());
        nuevaBoleta.setCortePago(boletaAnterior.getCortePago());
        nuevaBoleta.setEstado(BoletaPago.EstadoBoleta.CORREGIDA);
        nuevaBoleta.setArchivoPdfUrl(nuevoPdfPath);
        nuevaBoleta.setFechaGeneracion(LocalDate.now());
        nuevaBoleta.setGeneradoPor(usuario);
        nuevaBoleta.setAjusteContabilidad(ajuste);
        nuevaBoleta.setBoletaAnterior(boletaAnterior);
        nuevaBoleta.setVersion(boletaAnterior.getVersion() + 1);
        nuevaBoleta.setRequiereFirma(true);
        nuevaBoleta.setFirmado(false);

        // Actualizar boleta anterior
        boletaAnterior.setEstado(BoletaPago.EstadoBoleta.CANCELADA);

        nuevaBoleta = boletaPagoRepository.save(nuevaBoleta);
        boletaPagoRepository.save(boletaAnterior);

        // Actualizar estado del corte
        CortePago corte = boletaAnterior.getCortePago();
        corte.setEstado(CortePago.EstadoCorte.CORREGIDO);
        cortePagoRepository.save(corte);

        return nuevaBoleta;
    }

    /**
     * Docente firma la boleta
     */
    @Transactional
    public void firmarBoleta(Long boletaId) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        BoletaPago boleta = boletaPagoRepository.findById(boletaId)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));

        if (!boleta.getDocente().getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("Solo el docente puede firmar su propia boleta");
        }

        boleta.setFirmado(true);
        boleta.setFechaFirma(LocalDateTime.now());
        boleta.setFirmadoPor(usuario);
        boleta.setEstado(BoletaPago.EstadoBoleta.FIRMADA);

        boleta = boletaPagoRepository.save(boleta);

        // Verificar si todas las boletas del corte están firmadas
        List<BoletaPago> boletasCorte = boletaPagoRepository.findByCortePago(boleta.getCortePago());
        boolean todasFirmadas = boletasCorte.stream()
                .allMatch(BoletaPago::getFirmado);

        if (todasFirmadas) {
            CortePago corte = boleta.getCortePago();
            corte.setEstado(CortePago.EstadoCorte.COMPLETADO);
            cortePagoRepository.save(corte);
        }
    }

    /**
     * Genera número único de boleta
     */
    private String generarNumeroBoleta(Pago pago) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        return String.format("BOL-%s-%03d", 
                pago.getFechaCalculo().format(formatter),
                pago.getId());
    }

    /**
     * Obtiene boletas de un docente
     */
    public List<BoletaPago> obtenerBoletasPorDocente(Long docenteId) {
        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));
        return boletaPagoRepository.findByDocenteOrderByFechaCreacionDesc(docente);
    }

    /**
     * Obtiene boletas de un docente como DTOs
     */
    public List<BoletaPagoDTO> obtenerBoletasPorDocenteDTO(Long docenteId) {
        return obtenerBoletasPorDocente(docenteId).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene boleta por ID como DTO
     */
    public BoletaPagoDTO obtenerBoletaPorIdDTO(Long id) {
        BoletaPago boleta = boletaPagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));
        return convertirADTO(boleta);
    }

    /**
     * Obtiene todas las boletas de un corte como DTOs
     */
    public List<BoletaPagoDTO> obtenerBoletasPorCorteDTO(Long corteId) {
        CortePago corte = cortePagoRepository.findById(corteId)
                .orElseThrow(() -> new RuntimeException("Corte no encontrado"));
        List<BoletaPago> boletas = boletaPagoRepository.findByCortePago(corte);
        return boletas.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene boletas con filtros
     */
    public List<BoletaPagoDTO> obtenerBoletasConFiltros(Long corteId, String estado) {
        List<BoletaPago> boletas;
        if (corteId != null) {
            CortePago corte = cortePagoRepository.findById(corteId)
                    .orElseThrow(() -> new RuntimeException("Corte no encontrado"));
            if (estado != null && !estado.isEmpty()) {
                try {
                    BoletaPago.EstadoBoleta estadoEnum = BoletaPago.EstadoBoleta.valueOf(estado);
                    boletas = boletaPagoRepository.findByCortePagoAndEstado(corte, estadoEnum);
                } catch (IllegalArgumentException e) {
                    boletas = boletaPagoRepository.findByCortePago(corte);
                }
            } else {
                boletas = boletaPagoRepository.findByCortePago(corte);
            }
        } else {
            boletas = boletaPagoRepository.findAll();
            if (estado != null && !estado.isEmpty()) {
                try {
                    BoletaPago.EstadoBoleta estadoEnum = BoletaPago.EstadoBoleta.valueOf(estado);
                    boletas = boletas.stream()
                            .filter(b -> b.getEstado() == estadoEnum)
                            .collect(Collectors.toList());
                } catch (IllegalArgumentException e) {
                    // Estado inválido, retornar todas
                }
            }
        }
        return boletas.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Envía boleta a docente y retorna DTO
     */
    @Transactional
    public BoletaPagoDTO enviarBoletaADocenteDTO(Long boletaId, String archivoPdfPath) {
        enviarBoletaADocente(boletaId, archivoPdfPath);
        BoletaPago boleta = boletaPagoRepository.findById(boletaId)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));
        return convertirADTO(boleta);
    }

    /**
     * Confirma recepción y retorna DTO
     */
    @Transactional
    public BoletaPagoDTO confirmarRecepcionDocenteDTO(Long boletaId) {
        confirmarRecepcionDocente(boletaId);
        BoletaPago boleta = boletaPagoRepository.findById(boletaId)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));
        return convertirADTO(boleta);
    }

    /**
     * Registra observación y retorna DTO
     */
    @Transactional
    public BoletaPagoDTO registrarObservacionDocenteDTO(Long boletaId, String observacion) {
        registrarObservacionDocente(boletaId, observacion);
        BoletaPago boleta = boletaPagoRepository.findById(boletaId)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));
        return convertirADTO(boleta);
    }

    /**
     * Responde observación RRHH y retorna DTO
     */
    @Transactional
    public BoletaPagoDTO responderObservacionRRHHDTO(Long boletaId, String respuesta) {
        responderObservacionRRHH(boletaId, respuesta);
        BoletaPago boleta = boletaPagoRepository.findById(boletaId)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));
        return convertirADTO(boleta);
    }

    /**
     * Firma boleta y retorna DTO
     */
    @Transactional
    public BoletaPagoDTO firmarBoletaDTO(Long boletaId) {
        firmarBoleta(boletaId);
        BoletaPago boleta = boletaPagoRepository.findById(boletaId)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada"));
        return convertirADTO(boleta);
    }

    /**
     * Genera boletas para corte y retorna DTOs
     */
    @Transactional
    public List<BoletaPagoDTO> generarBoletasParaCorteDTO(Long corteId) {
        List<BoletaPago> boletas = generarBoletasParaCorte(corteId);
        return boletas.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Convierte entidad BoletaPago a DTO
     */
    private BoletaPagoDTO convertirADTO(BoletaPago boleta) {
        BoletaPagoDTO dto = new BoletaPagoDTO();
        dto.setId(boleta.getId());
        dto.setNumeroBoleta(boleta.getNumeroBoleta());
        if (boleta.getPago() != null) {
            dto.setPagoId(boleta.getPago().getId());
        }
        if (boleta.getDocente() != null) {
            dto.setDocenteId(boleta.getDocente().getId());
            dto.setDocenteNombre(boleta.getDocente().getNombreCompleto());
        }
        if (boleta.getCortePago() != null) {
            dto.setCortePagoId(boleta.getCortePago().getId());
        }
        dto.setEstado(boleta.getEstado() != null ? boleta.getEstado().name() : null);
        dto.setArchivoPdfUrl(boleta.getArchivoPdfUrl());
        dto.setFechaGeneracion(boleta.getFechaGeneracion());
        dto.setFechaEnvioDocente(boleta.getFechaEnvioDocente());
        dto.setFechaRecepcionDocente(boleta.getFechaRecepcionDocente());
        dto.setFechaFirma(boleta.getFechaFirma());
        dto.setRequiereFirma(boleta.getRequiereFirma());
        dto.setFirmado(boleta.getFirmado());
        dto.setObservacionDocente(boleta.getObservacionDocente());
        dto.setRespuestaRRHH(boleta.getRespuestaRRHH());
        dto.setAjusteContabilidad(boleta.getAjusteContabilidad());
        dto.setVersion(boleta.getVersion());
        if (boleta.getGeneradoPor() != null) {
            dto.setGeneradoPorId(boleta.getGeneradoPor().getId());
            dto.setGeneradoPorNombre(boleta.getGeneradoPor().getEmail());
        }
        if (boleta.getEnviadoPor() != null) {
            dto.setEnviadoPorId(boleta.getEnviadoPor().getId());
            dto.setEnviadoPorNombre(boleta.getEnviadoPor().getEmail());
        }
        if (boleta.getFirmadoPor() != null) {
            dto.setFirmadoPorId(boleta.getFirmadoPor().getId());
            dto.setFirmadoPorNombre(boleta.getFirmadoPor().getEmail());
        }
        dto.setFechaCreacion(boleta.getFechaCreacion());
        dto.setFechaActualizacion(boleta.getFechaActualizacion());
        return dto;
    }
}

