package edu.pontificia.gestacademica.controller;

import edu.pontificia.gestacademica.dto.*;
import edu.pontificia.gestacademica.model.Periodo;
import edu.pontificia.gestacademica.repository.PeriodoRepository;
import edu.pontificia.gestacademica.service.DocenteService;
import edu.pontificia.gestacademica.service.PagoService;
import edu.pontificia.gestacademica.service.CortePagoService;
import edu.pontificia.gestacademica.service.BoletaPagoService;
import edu.pontificia.gestacademica.model.CortePago;
import edu.pontificia.gestacademica.repository.CortePagoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/contabilidad")
@PreAuthorize("hasRole('CONTABILIDAD')")
public class ContabilidadController {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(ContabilidadController.class);

    @Autowired
    private PagoService pagoService;

    @Autowired
    private PeriodoRepository periodoRepository;

    @Autowired
    private DocenteService docenteService;

    @Autowired
    private CortePagoService cortePagoService;

    @Autowired
    private BoletaPagoService boletaPagoService;

    @Autowired
    private CortePagoRepository cortePagoRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard(
            @RequestParam(required = false) Long periodoId) {
        try {
            Map<String, Object> estadisticas = pagoService.obtenerEstadisticasPagos(periodoId);
            return ResponseEntity.ok(ApiResponse.success(estadisticas));
        } catch (Exception e) {
            logger.error("Error al obtener dashboard", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener dashboard. Contacte al administrador.", "CONT_001"));
        }
    }

    @GetMapping("/pagos")
    public ResponseEntity<ApiResponse<List<PagoDTO>>> obtenerPagos(
            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio,
            @RequestParam(required = false) String estado) {
        try {
            List<PagoDTO> pagos = pagoService.obtenerPagosConFiltros(periodoId, mes, anio, estado);
            return ResponseEntity.ok(ApiResponse.success(pagos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener pagos: " + e.getMessage(), "CONT_002"));
        }
    }

    @GetMapping("/pagos/{id}")
    public ResponseEntity<ApiResponse<PagoDTO>> obtenerPago(@PathVariable Long id) {
        try {
            PagoDTO pago = pagoService.obtenerPagoPorId(id);
            return ResponseEntity.ok(ApiResponse.success(pago));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener pago: " + e.getMessage(), "CONT_003"));
        }
    }

    @PutMapping("/pagos/{id}/aprobar")
    public ResponseEntity<ApiResponse<PagoDTO>> aprobarPago(@PathVariable Long id) {
        try {
            PagoDTO pago = pagoService.aprobarPago(id);
            return ResponseEntity.ok(ApiResponse.success(pago));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al aprobar pago: " + e.getMessage(), "CONT_004"));
        }
    }

    @PutMapping("/pagos/{id}/rechazar")
    public ResponseEntity<ApiResponse<PagoDTO>> rechazarPago(
            @PathVariable Long id,
            @RequestParam(required = false) String motivo) {
        try {
            PagoDTO pago = pagoService.rechazarPago(id, motivo);
            return ResponseEntity.ok(ApiResponse.success(pago));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al rechazar pago: " + e.getMessage(), "CONT_009"));
        }
    }

    @PutMapping("/pagos/{id}/marcar-pagado")
    public ResponseEntity<ApiResponse<PagoDTO>> marcarComoPagado(
            @PathVariable Long id,
            @RequestParam(required = false) String referenciaBancaria) {
        try {
            PagoDTO pago = pagoService.marcarComoPagado(id, referenciaBancaria);
            return ResponseEntity.ok(ApiResponse.success(pago));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al marcar pago como pagado: " + e.getMessage(), "CONT_010"));
        }
    }

    @PostMapping("/pagos/{id}/ajustar")
    public ResponseEntity<ApiResponse<PagoDTO>> aplicarAjuste(
            @PathVariable Long id,
            @Valid @RequestBody AjustePagoRequest request) {
        try {
            PagoDTO pago = pagoService.aplicarAjuste(id, request);
            return ResponseEntity.ok(ApiResponse.success(pago));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al aplicar ajuste: " + e.getMessage(), "CONT_005"));
        }
    }

    /**
     * Calcula un pago por rango de fechas personalizado
     * Permite a contabilidad seleccionar días específicos o un rango completo
     */
    @PostMapping("/pagos/calcular-rango")
    public ResponseEntity<ApiResponse<PagoDTO>> calcularPagoPorRango(
            @Valid @RequestBody CalcularPagoRangoRequest request) {
        try {
            PagoDTO pago = pagoService.calcularPagoPorRango(
                    request.getDocenteId(),
                    request.getPeriodoId(),
                    request.getFechaInicio(),
                    request.getFechaFin(),
                    request.getDiasEspecificos(),
                    request.getDescripcion()
            );
            return ResponseEntity.ok(ApiResponse.success(pago));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al calcular pago por rango: " + e.getMessage(), "CONT_023"));
        }
    }

    @GetMapping("/pagos/pendientes")
    public ResponseEntity<ApiResponse<List<PagoDTO>>> obtenerPagosPendientes() {
        try {
            List<PagoDTO> pagos = pagoService.obtenerPagosPendientes();
            return ResponseEntity.ok(ApiResponse.success(pagos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener pagos pendientes: " + e.getMessage(), "CONT_006"));
        }
    }

    @GetMapping("/descuentos")
    public ResponseEntity<ApiResponse<List<DescuentoDTO>>> obtenerDescuentos(
            @RequestParam(required = false) Long periodoId) {
        try {
            List<DescuentoDTO> descuentos = pagoService.obtenerDescuentosConEstadisticas(periodoId);
            return ResponseEntity.ok(ApiResponse.success(descuentos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener descuentos: " + e.getMessage(), "CONT_007"));
        }
    }

    @GetMapping("/ajustes")
    public ResponseEntity<ApiResponse<List<AjustePagoDTO>>> obtenerAjustes() {
        try {
            List<AjustePagoDTO> ajustes = pagoService.obtenerHistorialAjustes();
            return ResponseEntity.ok(ApiResponse.success(ajustes));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener ajustes: " + e.getMessage(), "CONT_008"));
        }
    }

    @GetMapping("/periodos")
    public ResponseEntity<ApiResponse<List<PeriodoDTO>>> obtenerPeriodos() {
        try {
            List<Periodo> periodos = periodoRepository.findAll();
            List<PeriodoDTO> periodosDTO = periodos.stream()
                    .map(this::convertirPeriodoADTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(periodosDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener periodos: " + e.getMessage(), "CONT_011"));
        }
    }

    @GetMapping("/docentes")
    public ResponseEntity<ApiResponse<List<DocenteDTO>>> buscarDocentes(
            @RequestParam(required = false) String query) {
        try {
            List<DocenteDTO> docentes = docenteService.buscarDocentes(query != null ? query : "");
            return ResponseEntity.ok(ApiResponse.success(docentes));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al buscar docentes: " + e.getMessage(), "CONT_012"));
        }
    }

    @GetMapping("/docentes/{docenteId}/pagos")
    public ResponseEntity<ApiResponse<List<PagoDTO>>> obtenerPagosPorDocente(
            @PathVariable Long docenteId,
            @RequestParam(required = false) Long periodoId) {
        try {
            List<PagoDTO> pagos = pagoService.obtenerPagosDocente(docenteId, periodoId);
            return ResponseEntity.ok(ApiResponse.success(pagos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener pagos del docente: " + e.getMessage(), "CONT_013"));
        }
    }

    // ========== ENDPOINTS DE CORTES DE PAGO ==========

    @GetMapping("/cortes")
    public ResponseEntity<ApiResponse<List<CortePagoDTO>>> obtenerCortes(
            @RequestParam(required = false) String estado) {
        try {
            List<CortePagoDTO> cortes = cortePagoService.obtenerTodosLosCortesDTO();
            if (estado != null && !estado.isEmpty()) {
                cortes = cortes.stream()
                        .filter(c -> c.getEstado() != null && c.getEstado().equals(estado))
                        .collect(Collectors.toList());
            }
            return ResponseEntity.ok(ApiResponse.success(cortes));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener cortes: " + e.getMessage(), "CONT_014"));
        }
    }

    @GetMapping("/cortes/{id}")
    public ResponseEntity<ApiResponse<CortePagoDTO>> obtenerCorte(@PathVariable Long id) {
        try {
            CortePagoDTO corte = cortePagoService.obtenerCortePorIdDTO(id);
            return ResponseEntity.ok(ApiResponse.success(corte));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener corte: " + e.getMessage(), "CONT_015"));
        }
    }

    @PostMapping("/cortes")
    public ResponseEntity<ApiResponse<CortePagoDTO>> crearCorte(
            @Valid @RequestBody CrearCorteRequest request) {
        try {
            CortePago.TipoCorte tipoCorte;
            try {
                tipoCorte = CortePago.TipoCorte.valueOf(request.getTipoCorte().toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Tipo de corte inválido. Debe ser QUINCENAL o MENSUAL", "CONT_016"));
            }
            
            CortePagoDTO corte = cortePagoService.crearCortePagoDTO(
                    request.getFechaInicio(),
                    request.getFechaFin(),
                    tipoCorte
            );
            return ResponseEntity.ok(ApiResponse.success(corte));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear corte: " + e.getMessage(), "CONT_017"));
        }
    }

    @PostMapping("/cortes/{id}/pagos")
    public ResponseEntity<ApiResponse<CortePagoDTO>> asociarPagosACorte(
            @PathVariable Long id,
            @Valid @RequestBody AsociarPagosCorteRequest request) {
        try {
            cortePagoService.asociarPagosACorte(id, request.getPagoIds());
            CortePagoDTO corte = cortePagoService.obtenerCortePorIdDTO(id);
            return ResponseEntity.ok(ApiResponse.success(corte));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al asociar pagos al corte: " + e.getMessage(), "CONT_018"));
        }
    }

    @PostMapping("/cortes/{id}/generar-pdf")
    public ResponseEntity<ApiResponse<CortePagoDTO>> generarPdfCorte(
            @PathVariable Long id,
            @RequestBody(required = false) GenerarPdfCorteRequest request) {
        try {
            // Si se proporciona ruta, usarla; si no, generar automáticamente
            String archivoPdfPath = (request != null && request.getArchivoPdfPath() != null) 
                    ? request.getArchivoPdfPath() 
                    : null;
            
            // El servicio generará el PDF automáticamente si no se proporciona ruta
            cortePagoService.generarYEnviarPDFCorte(id, archivoPdfPath);
            
            CortePagoDTO corteDTO = cortePagoService.obtenerCortePorIdDTO(id);
            return ResponseEntity.ok(ApiResponse.success(corteDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al generar PDF del corte: " + e.getMessage(), "CONT_020"));
        }
    }

    @PostMapping("/cortes/{id}/enviar-rrhh")
    public ResponseEntity<ApiResponse<CortePagoDTO>> enviarCorteARRHH(
            @PathVariable Long id,
            @Valid @RequestBody EnviarCorteRRHHRequest request) {
        try {
            if (request.getArchivoPdfPath() == null || request.getArchivoPdfPath().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("La ruta del archivo PDF es requerida", "CONT_021"));
            }
            CortePagoDTO corte = cortePagoService.enviarCorteARRHHDTO(id, request.getArchivoPdfPath());
            return ResponseEntity.ok(ApiResponse.success(corte));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al enviar corte a RRHH: " + e.getMessage(), "CONT_022"));
        }
    }

    @PostMapping("/boletas/{id}/aplicar-ajuste")
    public ResponseEntity<ApiResponse<BoletaPagoDTO>> aplicarAjusteBoleta(
            @PathVariable Long id,
            @Valid @RequestBody AplicarAjusteBoletaRequest request) {
        try {
            edu.pontificia.gestacademica.model.BoletaPago boleta = boletaPagoService.aplicarAjusteContabilidad(
                    id,
                    request.getAjuste(),
                    request.getNuevoPdfPath()
            );
            BoletaPagoDTO dto = convertirBoletaADTO(boleta);
            return ResponseEntity.ok(ApiResponse.success(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al aplicar ajuste: " + e.getMessage(), "CONT_020"));
        }
    }

    @GetMapping("/cortes/{id}/descargar")
    public ResponseEntity<org.springframework.core.io.Resource> descargarCorte(@PathVariable Long id) {
        try {
            CortePagoDTO corte = cortePagoService.obtenerCortePorIdDTO(id);
            
            if (corte.getArchivoPdfUrl() == null || corte.getArchivoPdfUrl().trim().isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            java.nio.file.Path archivoPath = java.nio.file.Paths.get(corte.getArchivoPdfUrl());
            if (!java.nio.file.Files.exists(archivoPath)) {
                return ResponseEntity.notFound().build();
            }

            org.springframework.core.io.Resource resource = new org.springframework.core.io.UrlResource(archivoPath.toUri());
            
            String nombreArchivo = corte.getNombreCorte() != null 
                    ? corte.getNombreCorte().replaceAll("[^a-zA-Z0-9]", "_") 
                    : "corte_" + id;
            
            return ResponseEntity.ok()
                    .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + nombreArchivo + ".pdf\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    private PeriodoDTO convertirPeriodoADTO(Periodo periodo) {
        PeriodoDTO dto = new PeriodoDTO();
        dto.setId(periodo.getId());
        dto.setCodigo(periodo.getCodigo());
        dto.setNombre(periodo.getNombre());
        dto.setFechaInicio(periodo.getFechaInicio());
        dto.setFechaFin(periodo.getFechaFin());
        dto.setFechaInicioMatricula(periodo.getFechaInicioMatricula());
        dto.setFechaFinMatricula(periodo.getFechaFinMatricula());
        dto.setFechaExamenes(periodo.getFechaExamenes());
        dto.setEstado(periodo.getEstado() != null ? periodo.getEstado().name() : null);
        return dto;
    }

    private BoletaPagoDTO convertirBoletaADTO(edu.pontificia.gestacademica.model.BoletaPago boleta) {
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

// DTOs adicionales necesarios
class AsociarPagosCorteRequest {
    private List<Long> pagoIds;
    
    public List<Long> getPagoIds() { return pagoIds; }
    public void setPagoIds(List<Long> pagoIds) { this.pagoIds = pagoIds; }
}

class GenerarPdfCorteRequest {
    private String archivoPdfPath;
    
    public String getArchivoPdfPath() { return archivoPdfPath; }
    public void setArchivoPdfPath(String archivoPdfPath) { this.archivoPdfPath = archivoPdfPath; }
}

class EnviarCorteRRHHRequest {
    private String archivoPdfPath;
    
    public String getArchivoPdfPath() { return archivoPdfPath; }
    public void setArchivoPdfPath(String archivoPdfPath) { this.archivoPdfPath = archivoPdfPath; }
}

