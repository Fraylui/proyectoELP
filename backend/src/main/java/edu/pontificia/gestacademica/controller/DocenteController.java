package edu.pontificia.gestacademica.controller;

import edu.pontificia.gestacademica.dto.*;
import edu.pontificia.gestacademica.service.AsistenciaService;
import edu.pontificia.gestacademica.service.DocenteService;
import edu.pontificia.gestacademica.service.DocumentoService;
import edu.pontificia.gestacademica.service.HorarioService;
import edu.pontificia.gestacademica.service.PagoService;
import edu.pontificia.gestacademica.service.TramiteService;
import edu.pontificia.gestacademica.service.PermisoService;
import edu.pontificia.gestacademica.service.FirmaElectronicaService;
import edu.pontificia.gestacademica.service.BoletaPagoService;
import edu.pontificia.gestacademica.service.HorasTrabajadasService;
import edu.pontificia.gestacademica.service.PdfGenerationService;
import jakarta.servlet.http.HttpServletRequest;
import edu.pontificia.gestacademica.security.UserPrincipal;
import edu.pontificia.gestacademica.model.Usuario;
import edu.pontificia.gestacademica.model.Docente;
import edu.pontificia.gestacademica.repository.UsuarioRepository;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.nio.file.Path;
import java.nio.file.Paths;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/docente")
@PreAuthorize("hasRole('DOCENTE')")
public class DocenteController {

    private static final Logger logger = LoggerFactory.getLogger(DocenteController.class);

    @Autowired
    private DocenteService docenteService;

    @Autowired
    private AsistenciaService asistenciaService;

    @Autowired
    private HorarioService horarioService;

    @Autowired
    private DocumentoService documentoService;

    @Autowired
    private PagoService pagoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TramiteService tramiteService;

    @Autowired
    private PermisoService permisoService;

    @Autowired
    private FirmaElectronicaService firmaElectronicaService;

    @Autowired
    private BoletaPagoService boletaPagoService;

    @Autowired
    private HorasTrabajadasService horasTrabajadasService;

    @Autowired
    private PdfGenerationService pdfGenerationService;

    @GetMapping("/perfil")
    public ResponseEntity<ApiResponse<DocenteDTO>> obtenerPerfil() {
        try {
            DocenteDTO perfil = docenteService.obtenerPerfilAutenticado();
            return ResponseEntity.ok(ApiResponse.success(perfil));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener perfil: " + e.getMessage(), "DOC_001"));
        }
    }

    @PutMapping("/perfil")
    public ResponseEntity<ApiResponse<DocenteDTO>> actualizarPerfil(
            @Valid @RequestBody UpdateDocenteRequest request) {
        try {
            DocenteDTO perfil = docenteService.obtenerPerfilAutenticado();
            DocenteDTO actualizado = docenteService.actualizarPerfil(perfil.getId(), request);
            return ResponseEntity.ok(ApiResponse.success(actualizado));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar perfil: " + e.getMessage(), "DOC_002"));
        }
    }

    @PostMapping("/asistencias/marcar")
    public ResponseEntity<ApiResponse<AsistenciaDTO>> marcarAsistencia(
            @Valid @RequestBody MarcarAsistenciaRequest request) {
        try {
            AsistenciaDTO asistencia = asistenciaService.marcarAsistencia(request);
            return ResponseEntity.ok(ApiResponse.success(asistencia));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al marcar asistencia: " + e.getMessage(), "ASIS_001"));
        }
    }

    @GetMapping("/asistencias")
    public ResponseEntity<ApiResponse<java.util.List<AsistenciaDTO>>> obtenerAsistencias(
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin) {
        try {
            java.time.LocalDate inicio = fechaInicio != null ? java.time.LocalDate.parse(fechaInicio) : null;
            java.time.LocalDate fin = fechaFin != null ? java.time.LocalDate.parse(fechaFin) : null;
            
            java.util.List<AsistenciaDTO> asistencias = asistenciaService.obtenerAsistenciasDocenteAutenticado(inicio, fin);
            return ResponseEntity.ok(ApiResponse.success(asistencias));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener asistencias: " + e.getMessage(), "ASIS_002"));
        }
    }

    @GetMapping("/horarios")
    public ResponseEntity<ApiResponse<java.util.List<HorarioDTO>>> obtenerHorarios(
            @RequestParam(required = false) Long periodoId) {
        try {
            java.util.List<HorarioDTO> horarios = horarioService.obtenerHorariosDocenteAutenticado(periodoId);
            return ResponseEntity.ok(ApiResponse.success(horarios));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener horarios: " + e.getMessage(), "HOR_001"));
        }
    }

    @GetMapping("/horarios/hoy")
    public ResponseEntity<ApiResponse<java.util.List<HorarioDTO>>> obtenerHorariosHoy() {
        try {
            java.time.DayOfWeek diaActual = java.time.LocalDate.now().getDayOfWeek();
            java.util.List<HorarioDTO> horarios = horarioService.obtenerHorariosPorDia(diaActual, null);
            return ResponseEntity.ok(ApiResponse.success(horarios));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener horarios de hoy: " + e.getMessage(), "HOR_002"));
        }
    }

    @GetMapping("/documentos")
    public ResponseEntity<ApiResponse<java.util.List<DocumentoDTO>>> obtenerDocumentos() {
        try {
            java.util.List<DocumentoDTO> documentos = documentoService.obtenerDocumentosDocenteAutenticado();
            return ResponseEntity.ok(ApiResponse.success(documentos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener documentos: " + e.getMessage(), "DOC_001"));
        }
    }

    @PostMapping("/documentos/{id}/marcar-visto")
    public ResponseEntity<ApiResponse<String>> marcarDocumentoComoVisto(@PathVariable Long id) {
        try {
            documentoService.marcarDocumentoComoVisto(id);
            return ResponseEntity.ok(ApiResponse.success("Documento marcado como visto"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al marcar documento como visto: " + e.getMessage(), "DOC_004"));
        }
    }

    @GetMapping("/documentos/{id}/descargar")
    public ResponseEntity<Resource> descargarDocumento(@PathVariable Long id) {
        try {
            // Registrar descarga
            documentoService.registrarDescargaDocumento(id);
            
            byte[] archivoBytes = documentoService.descargarDocumento(id);
            java.util.List<DocumentoDTO> documentos = documentoService.obtenerDocumentosDocenteAutenticado();
            DocumentoDTO documento = documentos.stream()
                    .filter(d -> d.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

            ByteArrayResource resource = new ByteArrayResource(archivoBytes);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + documento.getTitulo().replaceAll("[^a-zA-Z0-9]", "_") + ".pdf\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/documentos/{id}/firmar")
    public ResponseEntity<ApiResponse<String>> firmarDocumento(
            @PathVariable Long id,
            @Valid @RequestBody FirmarDocumentoRequest request,
            HttpServletRequest httpRequest) {
        try {
            // Validar que se proporcione la contraseña para verificar identidad
            if (request.getContraseña() == null || request.getContraseña().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("La contraseña es requerida para verificar su identidad al firmar electrónicamente", "DOC_002"));
            }

            // Usar el servicio de firma electrónica que cumple con la Ley 27269
            // La contraseña verifica la identidad del docente según Ley Nº 27269
            firmaElectronicaService.crearFirmaElectronica(
                    id, 
                    request.getComentarios(), 
                    request.getContraseña(),
                    request.getCertificadoDigital(),
                    httpRequest
            );
            return ResponseEntity.ok(ApiResponse.success("Documento firmado electrónicamente según Ley Nº 27269. Su identidad ha sido verificada."));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al firmar documento: " + e.getMessage(), "DOC_002"));
        }
    }

    @PostMapping("/documentos/{id}/observar")
    public ResponseEntity<ApiResponse<String>> observarDocumento(
            @PathVariable Long id,
            @Valid @RequestBody ObservarDocumentoRequest request) {
        try {
            documentoService.observarDocumento(id, request.getObservaciones());
            return ResponseEntity.ok(ApiResponse.success("Observaciones enviadas exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al enviar observaciones: " + e.getMessage(), "DOC_003"));
        }
    }

    @GetMapping("/pagos")
    public ResponseEntity<ApiResponse<java.util.List<PagoDTO>>> obtenerPagos(
            @RequestParam(required = false) Long periodoId) {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
            
            if (usuario == null || usuario.getDocente() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Usuario no tiene perfil de docente", "PAG_001"));
            }
            
            java.util.List<PagoDTO> pagos = pagoService.obtenerPagosDocente(usuario.getDocente().getId(), periodoId);
            return ResponseEntity.ok(ApiResponse.success(pagos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener pagos: " + e.getMessage(), "PAG_002"));
        }
    }

    @GetMapping("/pagos/{id}/detalle")
    public ResponseEntity<ApiResponse<PagoDTO>> obtenerDetallePago(@PathVariable Long id) {
        try {
            PagoDTO pago = pagoService.obtenerPagoPorId(id);
            return ResponseEntity.ok(ApiResponse.success(pago));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener detalle de pago: " + e.getMessage(), "PAG_003"));
        }
    }

    @PostMapping("/tramites")
    public ResponseEntity<ApiResponse<TramiteDTO>> crearTramite(
            @Valid @RequestBody CrearTramiteRequest request) {
        try {
            TramiteDTO tramite = tramiteService.crearTramite(request);
            return ResponseEntity.ok(ApiResponse.success(tramite));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear trámite: " + e.getMessage(), "TRA_001"));
        }
    }

    @GetMapping("/tramites")
    public ResponseEntity<ApiResponse<java.util.List<TramiteDTO>>> obtenerTramites() {
        try {
            java.util.List<TramiteDTO> tramites = tramiteService.obtenerTramitesDocenteAutenticado();
            return ResponseEntity.ok(ApiResponse.success(tramites));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener trámites: " + e.getMessage(), "TRA_002"));
        }
    }

    @GetMapping("/tramites/{id}/detalle")
    public ResponseEntity<ApiResponse<TramiteDTO>> obtenerDetalleTramite(@PathVariable Long id) {
        try {
            TramiteDTO tramite = tramiteService.obtenerTramitePorId(id);
            return ResponseEntity.ok(ApiResponse.success(tramite));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener detalle de trámite: " + e.getMessage(), "TRA_003"));
        }
    }

    @PostMapping("/permisos")
    public ResponseEntity<ApiResponse<PermisoDTO>> crearPermiso(
            @Valid @RequestBody CrearPermisoRequest request) {
        try {
            PermisoDTO permiso = permisoService.crearPermiso(request);
            return ResponseEntity.ok(ApiResponse.success(permiso));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear permiso: " + e.getMessage(), "PER_001"));
        }
    }

    @GetMapping("/permisos")
    public ResponseEntity<ApiResponse<java.util.List<PermisoDTO>>> obtenerPermisos() {
        try {
            java.util.List<PermisoDTO> permisos = permisoService.obtenerPermisosDocenteAutenticado();
            return ResponseEntity.ok(ApiResponse.success(permisos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener permisos: " + e.getMessage(), "PER_002"));
        }
    }

    // ========== ENDPOINTS DE BOLETAS DE PAGO ==========

    @GetMapping("/boletas")
    public ResponseEntity<ApiResponse<java.util.List<BoletaPagoDTO>>> obtenerBoletas() {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
            
            if (usuario == null || usuario.getDocente() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Usuario no tiene perfil de docente", "BOL_001"));
            }
            
            java.util.List<BoletaPagoDTO> boletas = boletaPagoService.obtenerBoletasPorDocenteDTO(usuario.getDocente().getId());
            return ResponseEntity.ok(ApiResponse.success(boletas));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener boletas: " + e.getMessage(), "BOL_002"));
        }
    }

    @GetMapping("/boletas/{id}")
    public ResponseEntity<ApiResponse<BoletaPagoDTO>> obtenerBoleta(@PathVariable Long id) {
        try {
            BoletaPagoDTO boleta = boletaPagoService.obtenerBoletaPorIdDTO(id);
            
            // Verificar que la boleta pertenece al docente autenticado
            UserPrincipal userPrincipal = (UserPrincipal) org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
            
            if (usuario == null || usuario.getDocente() == null || !usuario.getDocente().getId().equals(boleta.getDocenteId())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("No tienes permiso para ver esta boleta", "BOL_003"));
            }
            
            return ResponseEntity.ok(ApiResponse.success(boleta));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener boleta: " + e.getMessage(), "BOL_004"));
        }
    }

    @PostMapping("/boletas/{id}/confirmar-recepcion")
    public ResponseEntity<ApiResponse<BoletaPagoDTO>> confirmarRecepcionBoleta(@PathVariable Long id) {
        try {
            BoletaPagoDTO boleta = boletaPagoService.confirmarRecepcionDocenteDTO(id);
            return ResponseEntity.ok(ApiResponse.success(boleta));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al confirmar recepción: " + e.getMessage(), "BOL_005"));
        }
    }

    @PostMapping("/boletas/{id}/observacion")
    public ResponseEntity<ApiResponse<BoletaPagoDTO>> registrarObservacionBoleta(
            @PathVariable Long id,
            @Valid @RequestBody ObservarBoletaRequest request) {
        try {
            BoletaPagoDTO boleta = boletaPagoService.registrarObservacionDocenteDTO(id, request.getObservacion());
            return ResponseEntity.ok(ApiResponse.success(boleta));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al registrar observación: " + e.getMessage(), "BOL_006"));
        }
    }

    @PostMapping("/boletas/{id}/firmar")
    public ResponseEntity<ApiResponse<BoletaPagoDTO>> firmarBoleta(@PathVariable Long id) {
        try {
            BoletaPagoDTO boleta = boletaPagoService.firmarBoletaDTO(id);
            return ResponseEntity.ok(ApiResponse.success(boleta));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al firmar boleta: " + e.getMessage(), "BOL_007"));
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

    // ========== ENDPOINTS DE HORAS TRABAJADAS ==========

    @GetMapping("/horas-trabajadas")
    public ResponseEntity<ApiResponse<HorasTrabajadasDTO>> obtenerHorasTrabajadas(
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin) {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
            
            if (usuario == null || usuario.getDocente() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Usuario no tiene perfil de docente", "HOR_003"));
            }
            
            java.time.LocalDate inicio = java.time.LocalDate.parse(fechaInicio);
            java.time.LocalDate fin = java.time.LocalDate.parse(fechaFin);
            
            HorasTrabajadasDTO horas = horasTrabajadasService.calcularHorasTrabajadasDTO(
                    usuario.getDocente().getId(), 
                    inicio, 
                    fin
            );
            return ResponseEntity.ok(ApiResponse.success(horas));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener horas trabajadas: " + e.getMessage(), "HOR_004"));
        }
    }

    @GetMapping("/historial-dictados")
    public ResponseEntity<ApiResponse<HorasTrabajadasDTO>> obtenerHistorialDictados(
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin,
            @RequestParam(required = false, defaultValue = "dia") String tipo) {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
            
            if (usuario == null || usuario.getDocente() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Usuario no tiene perfil de docente", "HOR_005"));
            }
            
            java.time.LocalDate inicio = java.time.LocalDate.parse(fechaInicio);
            java.time.LocalDate fin = java.time.LocalDate.parse(fechaFin);
            
            HorasTrabajadasDTO horas = horasTrabajadasService.calcularHorasTrabajadasDTO(
                    usuario.getDocente().getId(), 
                    inicio, 
                    fin
            );
            return ResponseEntity.ok(ApiResponse.success(horas));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener historial: " + e.getMessage(), "HOR_006"));
        }
    }

    @GetMapping("/horas-trabajadas/por-dia")
    public ResponseEntity<ApiResponse<java.util.Map<java.time.LocalDate, java.math.BigDecimal>>> obtenerHorasPorDia(
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin) {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
            
            if (usuario == null || usuario.getDocente() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Usuario no tiene perfil de docente", "HOR_007"));
            }
            
            java.time.LocalDate inicio = java.time.LocalDate.parse(fechaInicio);
            java.time.LocalDate fin = java.time.LocalDate.parse(fechaFin);
            
            java.util.Map<java.time.LocalDate, java.math.BigDecimal> horasPorDia = 
                    horasTrabajadasService.calcularHorasPorDia(
                            usuario.getDocente().getId(), 
                            inicio, 
                            fin
                    );
            return ResponseEntity.ok(ApiResponse.success(horasPorDia));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener horas por día: " + e.getMessage(), "HOR_008"));
        }
    }

    @GetMapping("/horas-trabajadas/por-semana")
    public ResponseEntity<ApiResponse<java.util.Map<Integer, java.math.BigDecimal>>> obtenerHorasPorSemana(
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin) {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
            
            if (usuario == null || usuario.getDocente() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Usuario no tiene perfil de docente", "HOR_009"));
            }
            
            java.time.LocalDate inicio = java.time.LocalDate.parse(fechaInicio);
            java.time.LocalDate fin = java.time.LocalDate.parse(fechaFin);
            
            java.util.Map<Integer, java.math.BigDecimal> horasPorSemana = 
                    horasTrabajadasService.calcularHorasPorSemana(
                            usuario.getDocente().getId(), 
                            inicio, 
                            fin
                    );
            return ResponseEntity.ok(ApiResponse.success(horasPorSemana));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener horas por semana: " + e.getMessage(), "HOR_010"));
        }
    }

    @GetMapping("/horas-trabajadas/por-mes")
    public ResponseEntity<ApiResponse<java.util.Map<Integer, java.math.BigDecimal>>> obtenerHorasPorMes(
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin) {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
            
            if (usuario == null || usuario.getDocente() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Usuario no tiene perfil de docente", "HOR_011"));
            }
            
            java.time.LocalDate inicio = java.time.LocalDate.parse(fechaInicio);
            java.time.LocalDate fin = java.time.LocalDate.parse(fechaFin);
            
            java.util.Map<Integer, java.math.BigDecimal> horasPorMes = 
                    horasTrabajadasService.calcularHorasPorMes(
                            usuario.getDocente().getId(), 
                            inicio, 
                            fin
                    );
            return ResponseEntity.ok(ApiResponse.success(horasPorMes));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener horas por mes: " + e.getMessage(), "HOR_012"));
        }
    }

    @GetMapping("/asistencias/reporte-pdf")
    public ResponseEntity<Resource> exportarReporteAsistenciasPDF(
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin) {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
            
            if (usuario == null || usuario.getDocente() == null) {
                return ResponseEntity.badRequest()
                        .body(null);
            }
            
            Docente docente = usuario.getDocente();
            
            // Obtener asistencias
            java.time.LocalDate inicio = fechaInicio != null ? java.time.LocalDate.parse(fechaInicio) : null;
            java.time.LocalDate fin = fechaFin != null ? java.time.LocalDate.parse(fechaFin) : null;
            
            java.util.List<AsistenciaDTO> asistencias = asistenciaService.obtenerAsistenciasDocenteAutenticado(inicio, fin);
            
            // Generar PDF
            String rutaPdf = pdfGenerationService.generarPdfHistorialAsistencias(
                    asistencias, docente, fechaInicio, fechaFin);
            
            // Leer archivo
            Path archivoPath = Paths.get(rutaPdf);
            Resource resource = new UrlResource(archivoPath.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.badRequest()
                        .body(null);
            }
            
            // Descargar archivo
            String nombreArchivo = "REPORTE_ASISTENCIAS_" + 
                    java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombreArchivo + "\"")
                    .body(resource);
        } catch (Exception e) {
            logger.error("Error al descargar boleta de pago", e);
            return ResponseEntity.badRequest()
                    .body(null);
        }
    }
}

// DTOs adicionales necesarios
class ObservarBoletaRequest {
    private String observacion;
    
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}

