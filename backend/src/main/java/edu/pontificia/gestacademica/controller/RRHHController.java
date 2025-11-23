package edu.pontificia.gestacademica.controller;

import edu.pontificia.gestacademica.dto.*;
import edu.pontificia.gestacademica.service.DocumentoService;
import edu.pontificia.gestacademica.service.TramiteService;
import edu.pontificia.gestacademica.service.DocenteService;
import edu.pontificia.gestacademica.service.CortePagoService;
import edu.pontificia.gestacademica.service.BoletaPagoService;
import edu.pontificia.gestacademica.security.UserPrincipal;
import edu.pontificia.gestacademica.model.ConfiguracionSistema;
import edu.pontificia.gestacademica.repository.UsuarioRepository;
import edu.pontificia.gestacademica.repository.ConfiguracionSistemaRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import edu.pontificia.gestacademica.model.Documento;

import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/rrhh")
@PreAuthorize("hasRole('RRHH')")
public class RRHHController {

    private static final Logger logger = LoggerFactory.getLogger(RRHHController.class);

    @Autowired
    private DocumentoService documentoService;

    @Autowired
    private TramiteService tramiteService;

    @Autowired
    private DocenteService docenteService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ConfiguracionSistemaRepository configuracionSistemaRepository;

    @Autowired
    private CortePagoService cortePagoService;

    @Autowired
    private BoletaPagoService boletaPagoService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Object>> dashboard() {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            
            java.util.Map<String, Object> estadisticas = new java.util.HashMap<>();
            
            // Total de documentos enviados por RRHH
            List<DocumentoDTO> documentos = documentoService.obtenerDocumentosPorRemitente(userPrincipal.getId());
            estadisticas.put("totalDocumentos", documentos.size());
            
            // Total de documentos observados
            List<DocumentoDTO> documentosObservados = documentoService.obtenerDocumentosObservados();
            estadisticas.put("totalDocumentosObservados", documentosObservados.size());
            
            // Total de trámites pendientes
            List<TramiteDTO> tramites = tramiteService.obtenerTramitesNuevos();
            estadisticas.put("totalTramitesPendientes", tramites.size());
            
            // Trámites cerca de vencer SLA (3+ días)
            ConfiguracionSistema configSLA = configuracionSistemaRepository
                    .findByClave("DIAS_SLA_TRAMITES")
                    .orElse(null);
            int diasSLA = configSLA != null ? Integer.parseInt(configSLA.getValor()) : 5;
            
            java.time.LocalDateTime ahora = java.time.LocalDateTime.now();
            java.time.LocalDateTime fechaLimite = ahora.minusDays(diasSLA - 3);
            
            long tramitesCercaVencer = tramites.stream()
                    .filter(t -> t.getFechaSolicitud() != null && 
                            t.getFechaSolicitud().isBefore(fechaLimite))
                    .count();
            estadisticas.put("tramitesCercaVencerSLA", tramitesCercaVencer);
            
            // Total de docentes activos
            List<DocenteDTO> docentes = docenteService.obtenerTodosDocentes();
            long docentesActivos = docentes.stream()
                    .filter(DocenteDTO::getActivo)
                    .count();
            estadisticas.put("totalDocentesActivos", docentesActivos);
            
            return ResponseEntity.ok(ApiResponse.success(estadisticas));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener dashboard: " + e.getMessage(), "RRHH_001"));
        }
    }

    @PostMapping("/documentos")
    public ResponseEntity<ApiResponse<DocumentoDTO>> crearDocumento(
            @RequestParam("titulo") String titulo,
            @RequestParam(value = "descripcion", required = false) String descripcion,
            @RequestParam("tipoDocumento") String tipoDocumento,
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(value = "fechaLimite", required = false) LocalDate fechaLimite,
            @RequestParam("destinatarioIds") List<Long> destinatarioIds) {
        try {
            // Validar tipo de documento
            Documento.TipoDocumento tipo;
            try {
                tipo = Documento.TipoDocumento.valueOf(tipoDocumento.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Tipo de documento inválido: " + tipoDocumento + 
                              ". Tipos válidos: CONTRATO, MEMORANDUM, CITACION, RESOLUCION, BOLETA_PAGO, OTRO", "RRHH_002"));
            }
            
            DocumentoDTO documento = documentoService.crearDocumento(
                    titulo,
                    descripcion,
                    tipo,
                    archivo,
                    fechaLimite,
                    destinatarioIds
            );
            return ResponseEntity.ok(ApiResponse.success(documento));
        } catch (Exception e) {
            logger.error("Error al crear documento", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear documento: " + e.getMessage(), "RRHH_002"));
        }
    }

    @GetMapping("/documentos")
    public ResponseEntity<ApiResponse<List<DocumentoDTO>>> obtenerDocumentos() {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            List<DocumentoDTO> documentos = documentoService.obtenerDocumentosPorRemitente(userPrincipal.getId());
            return ResponseEntity.ok(ApiResponse.success(documentos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener documentos: " + e.getMessage(), "RRHH_003"));
        }
    }

    @GetMapping("/documentos/observados")
    public ResponseEntity<ApiResponse<List<DocumentoDTO>>> obtenerDocumentosObservados() {
        try {
            List<DocumentoDTO> documentos = documentoService.obtenerDocumentosObservados();
            return ResponseEntity.ok(ApiResponse.success(documentos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener documentos observados: " + e.getMessage(), "RRHH_004"));
        }
    }

    @GetMapping("/documentos/{id}/detalle")
    public ResponseEntity<ApiResponse<edu.pontificia.gestacademica.dto.DocumentoDetalleDTO>> obtenerDocumentoDetalle(@PathVariable Long id) {
        try {
            edu.pontificia.gestacademica.dto.DocumentoDetalleDTO detalle = documentoService.obtenerDocumentoDetalle(id);
            return ResponseEntity.ok(ApiResponse.success(detalle));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener detalle del documento: " + e.getMessage(), "RRHH_005"));
        }
    }

    @PostMapping("/documentos/{id}/destinatarios/{docenteId}/responder-observacion")
    public ResponseEntity<ApiResponse<String>> responderObservacion(
            @PathVariable Long id,
            @PathVariable Long docenteId,
            @Valid @RequestBody edu.pontificia.gestacademica.dto.ResponderObservacionRequest request) {
        try {
            documentoService.responderObservacion(id, docenteId, request.getRespuesta());
            return ResponseEntity.ok(ApiResponse.success("Observación respondida exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al responder observación: " + e.getMessage(), "RRHH_006"));
        }
    }

    @GetMapping("/tramites")
    public ResponseEntity<ApiResponse<List<TramiteDTO>>> obtenerTramites() {
        try {
            List<TramiteDTO> tramites = tramiteService.obtenerTramitesRRHH();
            return ResponseEntity.ok(ApiResponse.success(tramites));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener trámites: " + e.getMessage(), "RRHH_005"));
        }
    }

    @GetMapping("/tramites/nuevos")
    public ResponseEntity<ApiResponse<List<TramiteDTO>>> obtenerTramitesNuevos() {
        try {
            List<TramiteDTO> tramites = tramiteService.obtenerTramitesNuevos();
            return ResponseEntity.ok(ApiResponse.success(tramites));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener trámites nuevos: " + e.getMessage(), "RRHH_006"));
        }
    }

    @GetMapping("/tramites/{id}/detalle")
    public ResponseEntity<ApiResponse<TramiteDTO>> obtenerDetalleTramite(@PathVariable Long id) {
        try {
            TramiteDTO tramite = tramiteService.obtenerTramitePorIdParaRRHH(id);
            return ResponseEntity.ok(ApiResponse.success(tramite));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener detalle de trámite: " + e.getMessage(), "RRHH_010"));
        }
    }

    @PutMapping("/tramites/{id}/atender")
    public ResponseEntity<ApiResponse<TramiteDTO>> atenderTramite(@PathVariable Long id) {
        try {
            TramiteDTO tramite = tramiteService.atenderTramite(id);
            return ResponseEntity.ok(ApiResponse.success(tramite));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al atender trámite: " + e.getMessage(), "RRHH_007"));
        }
    }

    @PutMapping("/tramites/{id}/responder")
    public ResponseEntity<ApiResponse<TramiteDTO>> responderTramite(
            @PathVariable Long id,
            @Valid @RequestBody ResponderTramiteRequest request) {
        try {
            TramiteDTO tramite = tramiteService.responderTramite(id, request);
            return ResponseEntity.ok(ApiResponse.success(tramite));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al responder trámite: " + e.getMessage(), "RRHH_008"));
        }
    }

    @GetMapping("/docentes/buscar")
    public ResponseEntity<ApiResponse<List<DocenteDTO>>> buscarDocentes(
            @RequestParam(required = false) String query) {
        try {
            List<DocenteDTO> docentes = docenteService.buscarDocentes(query);
            return ResponseEntity.ok(ApiResponse.success(docentes));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al buscar docentes: " + e.getMessage(), "RRHH_009"));
        }
    }

    @GetMapping("/docentes")
    public ResponseEntity<ApiResponse<List<DocenteDTO>>> obtenerTodosDocentes() {
        try {
            List<DocenteDTO> docentes = docenteService.obtenerTodosDocentes();
            return ResponseEntity.ok(ApiResponse.success(docentes));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener docentes: " + e.getMessage(), "RRHH_010"));
        }
    }

    // ========== ENDPOINTS DE CORTES DE PAGO ==========

    @GetMapping("/cortes/recibidos")
    public ResponseEntity<ApiResponse<List<CortePagoDTO>>> obtenerCortesRecibidos() {
        try {
            List<CortePagoDTO> cortes = cortePagoService.obtenerTodosLosCortesDTO().stream()
                    .filter(c -> c.getEstado() != null && 
                            (c.getEstado().equals("ENVIADO_RRHH") || c.getEstado().equals("RECIBIDO_RRHH")))
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(cortes));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener cortes recibidos: " + e.getMessage(), "RRHH_011"));
        }
    }

    @PostMapping("/cortes/{id}/confirmar-recepcion")
    public ResponseEntity<ApiResponse<CortePagoDTO>> confirmarRecepcionCorte(@PathVariable Long id) {
        try {
            CortePagoDTO corte = cortePagoService.confirmarRecepcionRRHHDTO(id);
            return ResponseEntity.ok(ApiResponse.success(corte));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al confirmar recepción: " + e.getMessage(), "RRHH_012"));
        }
    }

    // ========== ENDPOINTS DE BOLETAS DE PAGO ==========

    @GetMapping("/boletas")
    public ResponseEntity<ApiResponse<List<BoletaPagoDTO>>> obtenerBoletas(
            @RequestParam(required = false) Long corteId,
            @RequestParam(required = false) String estado) {
        try {
            List<BoletaPagoDTO> boletas = boletaPagoService.obtenerBoletasConFiltros(corteId, estado);
            return ResponseEntity.ok(ApiResponse.success(boletas));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener boletas: " + e.getMessage(), "RRHH_013"));
        }
    }

    @GetMapping("/boletas/{id}")
    public ResponseEntity<ApiResponse<BoletaPagoDTO>> obtenerBoleta(@PathVariable Long id) {
        try {
            BoletaPagoDTO boleta = boletaPagoService.obtenerBoletaPorIdDTO(id);
            return ResponseEntity.ok(ApiResponse.success(boleta));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener boleta: " + e.getMessage(), "RRHH_014"));
        }
    }

    @PostMapping("/cortes/{id}/generar-boletas")
    public ResponseEntity<ApiResponse<List<BoletaPagoDTO>>> generarBoletasParaCorte(@PathVariable Long id) {
        try {
            List<BoletaPagoDTO> boletas = boletaPagoService.generarBoletasParaCorteDTO(id);
            return ResponseEntity.ok(ApiResponse.success(boletas));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al generar boletas: " + e.getMessage(), "RRHH_015"));
        }
    }

    @PostMapping("/boletas/{id}/enviar-docente")
    public ResponseEntity<ApiResponse<BoletaPagoDTO>> enviarBoletaADocente(
            @PathVariable Long id,
            @RequestBody(required = false) EnviarBoletaDocenteRequest request) {
        try {
            // Si se proporciona ruta, usarla; si no, se generará automáticamente
            String archivoPdfPath = (request != null && request.getArchivoPdfPath() != null) 
                    ? request.getArchivoPdfPath() 
                    : null;
            
            BoletaPagoDTO boleta = boletaPagoService.enviarBoletaADocenteDTO(id, archivoPdfPath);
            return ResponseEntity.ok(ApiResponse.success(boleta));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al enviar boleta: " + e.getMessage(), "RRHH_016"));
        }
    }

    @PostMapping("/boletas/{id}/responder-observacion")
    public ResponseEntity<ApiResponse<BoletaPagoDTO>> responderObservacionBoleta(
            @PathVariable Long id,
            @Valid @RequestBody ResponderObservacionBoletaRequest request) {
        try {
            BoletaPagoDTO boleta = boletaPagoService.responderObservacionRRHHDTO(id, request.getRespuesta());
            return ResponseEntity.ok(ApiResponse.success(boleta));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al responder observación: " + e.getMessage(), "RRHH_017"));
        }
    }

    @GetMapping("/boletas/{id}/descargar")
    public ResponseEntity<org.springframework.core.io.Resource> descargarBoleta(@PathVariable Long id) {
        try {
            BoletaPagoDTO boleta = boletaPagoService.obtenerBoletaPorIdDTO(id);
            
            if (boleta.getArchivoPdfUrl() == null || boleta.getArchivoPdfUrl().trim().isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            java.nio.file.Path archivoPath = java.nio.file.Paths.get(boleta.getArchivoPdfUrl());
            if (!java.nio.file.Files.exists(archivoPath)) {
                return ResponseEntity.notFound().build();
            }

            org.springframework.core.io.Resource resource = new org.springframework.core.io.UrlResource(archivoPath.toUri());
            
            return ResponseEntity.ok()
                    .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"boleta_" + boleta.getNumeroBoleta() + ".pdf\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}

// DTOs adicionales necesarios
class EnviarBoletaDocenteRequest {
    private String archivoPdfPath;
    
    public String getArchivoPdfPath() { return archivoPdfPath; }
    public void setArchivoPdfPath(String archivoPdfPath) { this.archivoPdfPath = archivoPdfPath; }
}

class ResponderObservacionBoletaRequest {
    private String respuesta;
    
    public String getRespuesta() { return respuesta; }
    public void setRespuesta(String respuesta) { this.respuesta = respuesta; }
}

