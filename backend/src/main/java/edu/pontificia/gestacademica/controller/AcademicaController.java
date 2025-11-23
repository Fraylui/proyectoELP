package edu.pontificia.gestacademica.controller;

import edu.pontificia.gestacademica.dto.*;
import edu.pontificia.gestacademica.service.*;
import edu.pontificia.gestacademica.model.Periodo;
import edu.pontificia.gestacademica.model.Carrera;
import edu.pontificia.gestacademica.model.Aula;
import edu.pontificia.gestacademica.model.Ciclo;
import edu.pontificia.gestacademica.model.Docente;
import edu.pontificia.gestacademica.repository.PeriodoRepository;
import edu.pontificia.gestacademica.repository.CarreraRepository;
import edu.pontificia.gestacademica.repository.AulaRepository;
import edu.pontificia.gestacademica.repository.CicloRepository;
import edu.pontificia.gestacademica.repository.DocenteRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/academica")
@PreAuthorize("hasRole('ACADEMICA')")
public class AcademicaController {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(AcademicaController.class);

    @Autowired
    private AsistenciaService asistenciaService;

    @Autowired
    private HorarioService horarioService;

    @Autowired
    private PermisoService permisoService;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private AsignacionCursoService asignacionCursoService;

    @Autowired
    private DocenteService docenteService;

    @Autowired
    private PeriodoRepository periodoRepository;

    @Autowired
    private CarreraRepository carreraRepository;

    @Autowired
    private AulaRepository aulaRepository;

    @Autowired
    private CicloRepository cicloRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Object>> dashboard() {
        try {
            java.util.Map<String, Object> estadisticas = new java.util.HashMap<>();
            
            // Obtener periodo activo
            Periodo periodo = periodoRepository.findFirstByEstado(Periodo.EstadoPeriodo.ACTIVO).orElse(null);
            Long periodoId = periodo != null ? periodo.getId() : null;
            
            // Total de asistencias pendientes
            List<AsistenciaDTO> asistenciasPendientes = asistenciaService.obtenerAsistenciasPendientes();
            estadisticas.put("totalAsistenciasPendientes", asistenciasPendientes.size());
            
            // Total de permisos pendientes
            List<PermisoDTO> permisosPendientes = permisoService.obtenerPermisosPendientes();
            estadisticas.put("totalPermisosPendientes", permisosPendientes.size());
            
            // Total de cursos activos
            List<CursoDTO> cursos = cursoService.obtenerCursos(null, null, true);
            estadisticas.put("totalCursosActivos", cursos.size());
            
            // Total de horarios del periodo
            List<HorarioDTO> horarios = horarioService.obtenerTodosHorarios(periodoId);
            estadisticas.put("totalHorarios", horarios.size());
            
            // Total de asignaciones activas
            List<AsignacionCursoDTO> asignaciones = asignacionCursoService.obtenerAsignaciones(periodoId, null, null);
            long asignacionesActivas = asignaciones.stream()
                    .filter(a -> "ACTIVA".equals(a.getEstado()))
                    .count();
            estadisticas.put("totalAsignacionesActivas", asignacionesActivas);
            
            return ResponseEntity.ok(ApiResponse.success(estadisticas));
        } catch (Exception e) {
            logger.error("Error al obtener dashboard", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener dashboard. Contacte al administrador.", "ACA_001"));
        }
    }

    @GetMapping("/asistencias/pendientes")
    public ResponseEntity<ApiResponse<List<AsistenciaDTO>>> obtenerAsistenciasPendientes() {
        try {
            List<AsistenciaDTO> asistencias = asistenciaService.obtenerAsistenciasPendientes();
            return ResponseEntity.ok(ApiResponse.success(asistencias));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener asistencias pendientes: " + e.getMessage(), "ACA_002"));
        }
    }

    @PutMapping("/asistencias/{id}/validar")
    public ResponseEntity<ApiResponse<AsistenciaDTO>> validarAsistencia(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarAsistenciaRequest request) {
        try {
            AsistenciaDTO asistencia = asistenciaService.validarAsistencia(id, request);
            return ResponseEntity.ok(ApiResponse.success(asistencia));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al validar asistencia: " + e.getMessage(), "ACA_003"));
        }
    }

    @GetMapping("/permisos/pendientes")
    public ResponseEntity<ApiResponse<List<PermisoDTO>>> obtenerPermisosPendientes() {
        try {
            List<PermisoDTO> permisos = permisoService.obtenerPermisosPendientes();
            return ResponseEntity.ok(ApiResponse.success(permisos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener permisos pendientes: " + e.getMessage(), "ACA_004"));
        }
    }

    @PutMapping("/permisos/{id}/aprobar")
    public ResponseEntity<ApiResponse<PermisoDTO>> aprobarPermiso(
            @PathVariable Long id,
            @RequestParam(required = false) String observaciones) {
        try {
            PermisoDTO permiso = permisoService.aprobarPermiso(id, observaciones);
            return ResponseEntity.ok(ApiResponse.success(permiso));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al aprobar permiso: " + e.getMessage(), "ACA_005"));
        }
    }

    @PutMapping("/permisos/{id}/rechazar")
    public ResponseEntity<ApiResponse<PermisoDTO>> rechazarPermiso(
            @PathVariable Long id,
            @Valid @RequestBody RechazarPermisoRequest request) {
        try {
            PermisoDTO permiso = permisoService.rechazarPermiso(id, request.getMotivo());
            return ResponseEntity.ok(ApiResponse.success(permiso));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al rechazar permiso: " + e.getMessage(), "ACA_006"));
        }
    }

    @GetMapping("/horarios")
    public ResponseEntity<ApiResponse<List<HorarioDTO>>> obtenerHorarios(
            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) Long cursoId) {
        try {
            List<HorarioDTO> horarios;
            if (cursoId != null && periodoId != null) {
                // Obtener horarios por curso y periodo
                horarios = horarioService.obtenerHorariosPorCursoYPeriodo(cursoId, periodoId);
            } else {
                horarios = horarioService.obtenerTodosHorarios(periodoId);
            }
            return ResponseEntity.ok(ApiResponse.success(horarios));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener horarios: " + e.getMessage(), "ACA_007"));
        }
    }

    @GetMapping("/horarios/conflictos")
    public ResponseEntity<ApiResponse<List<ConflictoHorarioDTO>>> obtenerConflictos(
            @RequestParam(required = false) Long periodoId) {
        try {
            List<ConflictoHorarioDTO> conflictos = horarioService.detectarConflictos(periodoId);
            return ResponseEntity.ok(ApiResponse.success(conflictos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener conflictos: " + e.getMessage(), "ACA_008"));
        }
    }

    @PostMapping("/horarios")
    public ResponseEntity<ApiResponse<HorarioDTO>> crearHorario(
            @Valid @RequestBody CrearHorarioRequest request) {
        try {
            HorarioDTO horario = horarioService.crearHorario(request);
            return ResponseEntity.ok(ApiResponse.success(horario));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear horario: " + e.getMessage(), "ACA_009"));
        }
    }

    @PutMapping("/horarios/{id}")
    public ResponseEntity<ApiResponse<HorarioDTO>> actualizarHorario(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarHorarioRequest request) {
        try {
            HorarioDTO horario = horarioService.actualizarHorario(id, request);
            return ResponseEntity.ok(ApiResponse.success(horario));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar horario: " + e.getMessage(), "ACA_010"));
        }
    }

    @DeleteMapping("/horarios/{id}")
    public ResponseEntity<ApiResponse<String>> eliminarHorario(@PathVariable Long id) {
        try {
            horarioService.eliminarHorario(id);
            return ResponseEntity.ok(ApiResponse.success("Horario eliminado exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al eliminar horario: " + e.getMessage(), "ACA_011"));
        }
    }

    @PostMapping("/cursos")
    public ResponseEntity<ApiResponse<CursoDTO>> crearCurso(
            @Valid @RequestBody CrearCursoRequest request) {
        try {
            CursoDTO curso = cursoService.crearCurso(request);
            return ResponseEntity.ok(ApiResponse.success(curso));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear curso: " + e.getMessage(), "ACA_012"));
        }
    }

    @GetMapping("/cursos")
    public ResponseEntity<ApiResponse<List<CursoDTO>>> obtenerCursos(
            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) Long carreraId,
            @RequestParam(required = false) Boolean activo) {
        try {
            List<CursoDTO> cursos = cursoService.obtenerCursos(periodoId, carreraId, activo);
            return ResponseEntity.ok(ApiResponse.success(cursos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener cursos: " + e.getMessage(), "ACA_013"));
        }
    }

    @GetMapping("/cursos/{id}")
    public ResponseEntity<ApiResponse<CursoDTO>> obtenerCurso(@PathVariable Long id) {
        try {
            CursoDTO curso = cursoService.obtenerCursoPorId(id);
            return ResponseEntity.ok(ApiResponse.success(curso));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener curso: " + e.getMessage(), "ACA_014"));
        }
    }

    @PutMapping("/cursos/{id}")
    public ResponseEntity<ApiResponse<CursoDTO>> actualizarCurso(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarCursoRequest request) {
        try {
            CursoDTO curso = cursoService.actualizarCurso(id, request);
            return ResponseEntity.ok(ApiResponse.success(curso));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar curso: " + e.getMessage(), "ACA_015"));
        }
    }

    @DeleteMapping("/cursos/{id}")
    public ResponseEntity<ApiResponse<String>> eliminarCurso(@PathVariable Long id) {
        try {
            cursoService.desactivarCurso(id);
            return ResponseEntity.ok(ApiResponse.success("Curso desactivado exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al desactivar curso: " + e.getMessage(), "ACA_016"));
        }
    }

    @PostMapping("/asignaciones")
    public ResponseEntity<ApiResponse<AsignacionCursoDTO>> asignarCurso(
            @Valid @RequestBody CrearAsignacionRequest request) {
        try {
            AsignacionCursoDTO asignacion = asignacionCursoService.asignarCurso(request);
            return ResponseEntity.ok(ApiResponse.success(asignacion));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al asignar curso: " + e.getMessage(), "ACA_017"));
        }
    }

    @GetMapping("/asignaciones")
    public ResponseEntity<ApiResponse<List<AsignacionCursoDTO>>> obtenerAsignaciones(
            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) Long cursoId,
            @RequestParam(required = false) Long docenteId) {
        try {
            List<AsignacionCursoDTO> asignaciones = asignacionCursoService.obtenerAsignaciones(periodoId, cursoId, docenteId);
            return ResponseEntity.ok(ApiResponse.success(asignaciones));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener asignaciones: " + e.getMessage(), "ACA_018"));
        }
    }

    @DeleteMapping("/asignaciones/{id}")
    public ResponseEntity<ApiResponse<String>> cancelarAsignacion(@PathVariable Long id) {
        try {
            asignacionCursoService.cancelarAsignacion(id);
            return ResponseEntity.ok(ApiResponse.success("Asignación cancelada exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al cancelar asignación: " + e.getMessage(), "ACA_019"));
        }
    }

    @PostMapping("/asignaciones/{id}/reasignar")
    public ResponseEntity<ApiResponse<String>> reasignarClase(
            @PathVariable Long id,
            @RequestParam Long docenteDestinoId) {
        try {
            asignacionCursoService.reasignarClase(id, docenteDestinoId);
            return ResponseEntity.ok(ApiResponse.success("Clase reasignada exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al reasignar clase: " + e.getMessage(), "ACA_020"));
        }
    }

    @GetMapping("/docentes/disponibles")
    public ResponseEntity<ApiResponse<List<DocenteDTO>>> obtenerDocentesDisponibles(
            @RequestParam Long horarioId,
            @RequestParam(required = false) Long asignacionId,
            @RequestParam String fecha) {
        try {
            java.time.LocalDate fechaDate = java.time.LocalDate.parse(fecha);
            List<DocenteDTO> docentes = docenteService.obtenerDocentesDisponibles(horarioId, asignacionId, fechaDate);
            return ResponseEntity.ok(ApiResponse.success(docentes));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener docentes disponibles: " + e.getMessage(), "ACA_021"));
        }
    }

    @GetMapping("/catalogo/carreras")
    public ResponseEntity<ApiResponse<List<CarreraDTO>>> obtenerCarrerasCatalogo() {
        try {
            List<Carrera> carreras = carreraRepository.findAll();
            List<CarreraDTO> carrerasDTO = carreras.stream()
                    .map(this::convertirCarreraADTO)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(carrerasDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener carreras: " + e.getMessage(), "ACA_021"));
        }
    }

    @GetMapping("/carreras")
    public ResponseEntity<ApiResponse<List<CarreraDTO>>> obtenerCarreras() {
        try {
            List<Carrera> carreras = carreraRepository.findAll();
            List<CarreraDTO> carrerasDTO = carreras.stream()
                    .map(this::convertirCarreraADTO)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(carrerasDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener carreras: " + e.getMessage(), "ACA_033"));
        }
    }

    @GetMapping("/catalogo/periodos")
    public ResponseEntity<ApiResponse<List<PeriodoDTO>>> obtenerPeriodosCatalogo() {
        try {
            List<Periodo> periodos = periodoRepository.findAll();
            List<PeriodoDTO> periodosDTO = periodos.stream()
                    .map(this::convertirPeriodoADTO)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(periodosDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener periodos: " + e.getMessage(), "ACA_022"));
        }
    }

    @GetMapping("/periodos")
    public ResponseEntity<ApiResponse<List<PeriodoDTO>>> obtenerPeriodos() {
        try {
            List<Periodo> periodos = periodoRepository.findAll();
            List<PeriodoDTO> periodosDTO = periodos.stream()
                    .map(this::convertirPeriodoADTO)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(periodosDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener periodos: " + e.getMessage(), "ACA_032"));
        }
    }

    @GetMapping("/catalogo/aulas")
    public ResponseEntity<ApiResponse<List<AulaDTO>>> obtenerAulasCatalogo() {
        try {
            List<Aula> aulas = aulaRepository.findAll().stream()
                    .filter(a -> a.getEstado() == Aula.EstadoAula.DISPONIBLE)
                    .collect(java.util.stream.Collectors.toList());
            List<AulaDTO> aulasDTO = aulas.stream()
                    .map(this::convertirAulaADTO)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(aulasDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener aulas: " + e.getMessage(), "ACA_023"));
        }
    }

    @GetMapping("/aulas")
    public ResponseEntity<ApiResponse<List<AulaDTO>>> obtenerAulas() {
        try {
            List<Aula> aulas = aulaRepository.findAll();
            List<AulaDTO> aulasDTO = aulas.stream()
                    .map(this::convertirAulaADTO)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(aulasDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener aulas: " + e.getMessage(), "ACA_034"));
        }
    }

    @PostMapping("/aulas")
    public ResponseEntity<ApiResponse<AulaDTO>> crearAula(
            @Valid @RequestBody CrearAulaRequest request) {
        try {
            Aula aula = new Aula();
            
            // Generar código automáticamente si no se proporciona
            String codigo = request.getCodigo();
            if (codigo == null || codigo.trim().isEmpty()) {
                codigo = generarCodigoAula(request.getNombre(), request.getTipo());
            }
            
            // Verificar que el código no exista
            while (aulaRepository.findByCodigo(codigo).isPresent()) {
                codigo = generarCodigoAulaUnico(request.getNombre(), request.getTipo());
            }
            
            aula.setCodigo(codigo);
            aula.setNombre(request.getNombre());
            aula.setCapacidad(request.getCapacidad());
            aula.setTipo(Aula.TipoAula.valueOf(request.getTipo()));
            aula.setEquipamiento(request.getEquipamiento());
            aula.setEdificio(request.getEdificio());
            aula.setPiso(request.getPiso());
            aula.setEstado(Aula.EstadoAula.DISPONIBLE);
            
            aula = aulaRepository.save(aula);
            return ResponseEntity.ok(ApiResponse.success(convertirAulaADTO(aula)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear aula: " + e.getMessage(), "ACA_035"));
        }
    }
    
    private String generarCodigoAula(String nombre, String tipo) {
        // Extraer prefijo del tipo
        String prefijo = "";
        switch (tipo.toUpperCase()) {
            case "TEORIA":
                prefijo = "T";
                break;
            case "LABORATORIO":
                prefijo = "LAB";
                break;
            case "AUDITORIO":
                prefijo = "AUD";
                break;
            default:
                prefijo = "A";
        }
        
        // Extraer números del nombre (si los hay)
        String numeros = nombre.replaceAll("[^0-9]", "");
        if (numeros.isEmpty()) {
            // Si no hay números, usar las primeras letras del nombre
            String letras = nombre.replaceAll("[^A-Za-z]", "").toUpperCase();
            if (letras.length() > 3) {
                letras = letras.substring(0, 3);
            }
            return prefijo + "-" + letras;
        } else {
            return prefijo + "-" + numeros;
        }
    }
    
    private String generarCodigoAulaUnico(String nombre, String tipo) {
        String baseCodigo = generarCodigoAula(nombre, tipo);
        int contador = 1;
        String codigo = baseCodigo;
        
        while (aulaRepository.findByCodigo(codigo).isPresent()) {
            codigo = baseCodigo + "-" + contador;
            contador++;
        }
        
        return codigo;
    }

    @PutMapping("/aulas/{id}")
    public ResponseEntity<ApiResponse<AulaDTO>> actualizarAula(
            @PathVariable Long id,
            @Valid @RequestBody CrearAulaRequest request) {
        try {
            Aula aula = aulaRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Aula no encontrada"));
            
            // Solo actualizar el código si se proporciona explícitamente
            if (request.getCodigo() != null && !request.getCodigo().trim().isEmpty()) {
                // Verificar que el código no exista en otra aula
                java.util.Optional<Aula> aulaConCodigo = aulaRepository.findByCodigo(request.getCodigo());
                if (aulaConCodigo.isPresent() && !aulaConCodigo.get().getId().equals(aula.getId())) {
                    throw new RuntimeException("El código ya está en uso por otra aula");
                }
                aula.setCodigo(request.getCodigo());
            }
            
            aula.setNombre(request.getNombre());
            aula.setCapacidad(request.getCapacidad());
            aula.setTipo(Aula.TipoAula.valueOf(request.getTipo()));
            if (request.getEquipamiento() != null) {
                aula.setEquipamiento(request.getEquipamiento());
            }
            if (request.getEdificio() != null) {
                aula.setEdificio(request.getEdificio());
            }
            if (request.getPiso() != null) {
                aula.setPiso(request.getPiso());
            }
            
            aula = aulaRepository.save(aula);
            return ResponseEntity.ok(ApiResponse.success(convertirAulaADTO(aula)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar aula: " + e.getMessage(), "ACA_036"));
        }
    }

    @PutMapping("/aulas/{id}/desactivar")
    public ResponseEntity<ApiResponse<AulaDTO>> desactivarAula(@PathVariable Long id) {
        try {
            Aula aula = aulaRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Aula no encontrada"));
            
            aula.setEstado(Aula.EstadoAula.MANTENIMIENTO);
            aula = aulaRepository.save(aula);
            
            return ResponseEntity.ok(ApiResponse.success(convertirAulaADTO(aula)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al desactivar aula: " + e.getMessage(), "ACA_037"));
        }
    }

    @GetMapping("/catalogo/ciclos")
    public ResponseEntity<ApiResponse<List<java.util.Map<String, Object>>>> obtenerCiclos(
            @RequestParam(required = false) Long carreraId) {
        try {
            List<Ciclo> ciclos;
            if (carreraId != null) {
                Carrera carrera = carreraRepository.findById(carreraId)
                        .orElseThrow(() -> new RuntimeException("Carrera no encontrada"));
                ciclos = cicloRepository.findByCarrera(carrera);
            } else {
                ciclos = cicloRepository.findAll();
            }
            
            List<java.util.Map<String, Object>> ciclosDTO = ciclos.stream()
                    .map(c -> {
                        java.util.Map<String, Object> dto = new java.util.HashMap<>();
                        dto.put("id", c.getId());
                        dto.put("numero", c.getNumero());
                        dto.put("descripcion", c.getDescripcion());
                        dto.put("carreraId", c.getCarrera().getId());
                        dto.put("carreraNombre", c.getCarrera().getNombre());
                        return dto;
                    })
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(ciclosDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener ciclos: " + e.getMessage(), "ACA_024"));
        }
    }

    @GetMapping("/catalogo/docentes")
    public ResponseEntity<ApiResponse<List<DocenteDTO>>> obtenerDocentes() {
        try {
            List<Docente> docentes = docenteRepository.findByActivoTrue();
            List<DocenteDTO> docentesDTO = docentes.stream()
                    .map(this::convertirDocenteADTO)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(docentesDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener docentes: " + e.getMessage(), "ACA_025"));
        }
    }

    private CarreraDTO convertirCarreraADTO(Carrera carrera) {
        CarreraDTO dto = new CarreraDTO();
        dto.setId(carrera.getId());
        dto.setCodigo(carrera.getCodigo());
        dto.setNombre(carrera.getNombre());
        dto.setDuracionCiclos(carrera.getDuracionCiclos());
        dto.setActivo(carrera.getActivo());
        return dto;
    }

    private PeriodoDTO convertirPeriodoADTO(Periodo periodo) {
        PeriodoDTO dto = new PeriodoDTO();
        dto.setId(periodo.getId());
        dto.setCodigo(periodo.getCodigo());
        dto.setNombre(periodo.getNombre());
        dto.setFechaInicio(periodo.getFechaInicio());
        dto.setFechaFin(periodo.getFechaFin());
        dto.setEstado(periodo.getEstado().name());
        return dto;
    }

    private AulaDTO convertirAulaADTO(Aula aula) {
        AulaDTO dto = new AulaDTO();
        dto.setId(aula.getId());
        dto.setCodigo(aula.getCodigo());
        dto.setNombre(aula.getNombre());
        dto.setCapacidad(aula.getCapacidad());
        dto.setTipo(aula.getTipo().name());
        dto.setEstado(aula.getEstado().name());
        return dto;
    }

    private DocenteDTO convertirDocenteADTO(Docente docente) {
        DocenteDTO dto = new DocenteDTO();
        dto.setId(docente.getId());
        dto.setDni(docente.getDni());
        dto.setNombres(docente.getNombres());
        dto.setApellidos(docente.getApellidos());
        dto.setNombreCompleto(docente.getNombreCompleto());
        dto.setEmail(docente.getUsuario().getEmail());
        dto.setEspecialidad(docente.getEspecialidad());
        dto.setActivo(docente.getActivo());
        return dto;
    }

    @PostMapping("/periodos")
    public ResponseEntity<ApiResponse<PeriodoDTO>> crearPeriodo(
            @Valid @RequestBody CrearPeriodoRequest request) {
        try {
            Periodo periodo = new Periodo();
            
            // Generar código automáticamente si no se proporciona
            String codigo = request.getCodigo();
            if (codigo == null || codigo.trim().isEmpty()) {
                codigo = generarCodigoPeriodo(request.getNombre(), request.getFechaInicio());
            }
            
            // Verificar que el código no exista
            while (periodoRepository.findByCodigo(codigo).isPresent()) {
                codigo = generarCodigoPeriodoUnico(request.getNombre(), request.getFechaInicio());
            }
            
            periodo.setCodigo(codigo);
            periodo.setNombre(request.getNombre());
            periodo.setFechaInicio(request.getFechaInicio());
            periodo.setFechaFin(request.getFechaFin());
            periodo.setFechaInicioMatricula(request.getFechaInicioMatricula());
            periodo.setFechaFinMatricula(request.getFechaFinMatricula());
            periodo.setFechaExamenes(request.getFechaExamenes());
            periodo.setEstado(Periodo.EstadoPeriodo.PROXIMO);
            
            periodo = periodoRepository.save(periodo);
            return ResponseEntity.ok(ApiResponse.success(convertirPeriodoADTO(periodo)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear periodo: " + e.getMessage(), "ACA_026"));
        }
    }
    
    private String generarCodigoPeriodo(String nombre, java.time.LocalDate fechaInicio) {
        // Extraer año de la fecha
        int año = fechaInicio.getYear();
        
        // Intentar extraer número de semestre del nombre (1, 2, I, II, etc.)
        String nombreLower = nombre.toLowerCase();
        String codigo;
        
        if (nombreLower.contains("primero") || nombreLower.contains("1") || nombreLower.contains("i ")) {
            codigo = año + "-I";
        } else if (nombreLower.contains("segundo") || nombreLower.contains("2") || nombreLower.contains("ii")) {
            codigo = año + "-II";
        } else if (nombreLower.contains("verano")) {
            codigo = año + "-V";
        } else {
            // Por defecto, usar año-mes
            int mes = fechaInicio.getMonthValue();
            if (mes <= 3) {
                codigo = año + "-I";
            } else if (mes <= 6) {
                codigo = año + "-II";
            } else if (mes <= 9) {
                codigo = año + "-III";
            } else {
                codigo = año + "-IV";
            }
        }
        
        return codigo;
    }
    
    private String generarCodigoPeriodoUnico(String nombre, java.time.LocalDate fechaInicio) {
        String baseCodigo = generarCodigoPeriodo(nombre, fechaInicio);
        int contador = 1;
        String codigo = baseCodigo;
        
        while (periodoRepository.findByCodigo(codigo).isPresent()) {
            codigo = baseCodigo + "-" + contador;
            contador++;
        }
        
        return codigo;
    }

    @PutMapping("/periodos/{id}")
    public ResponseEntity<ApiResponse<PeriodoDTO>> actualizarPeriodo(
            @PathVariable Long id,
            @Valid @RequestBody CrearPeriodoRequest request) {
        try {
            Periodo periodo = periodoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Periodo no encontrado"));
            
            // Solo actualizar el código si se proporciona explícitamente
            if (request.getCodigo() != null && !request.getCodigo().trim().isEmpty()) {
                // Verificar que el código no exista en otro periodo
                java.util.Optional<Periodo> periodoConCodigo = periodoRepository.findByCodigo(request.getCodigo());
                if (periodoConCodigo.isPresent() && !periodoConCodigo.get().getId().equals(periodo.getId())) {
                    throw new RuntimeException("El código ya está en uso por otro periodo");
                }
                periodo.setCodigo(request.getCodigo());
            }
            
            periodo.setNombre(request.getNombre());
            periodo.setFechaInicio(request.getFechaInicio());
            periodo.setFechaFin(request.getFechaFin());
            if (request.getFechaInicioMatricula() != null) {
                periodo.setFechaInicioMatricula(request.getFechaInicioMatricula());
            }
            if (request.getFechaFinMatricula() != null) {
                periodo.setFechaFinMatricula(request.getFechaFinMatricula());
            }
            if (request.getFechaExamenes() != null) {
                periodo.setFechaExamenes(request.getFechaExamenes());
            }
            
            periodo = periodoRepository.save(periodo);
            return ResponseEntity.ok(ApiResponse.success(convertirPeriodoADTO(periodo)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar periodo: " + e.getMessage(), "ACA_027"));
        }
    }

    @PutMapping("/periodos/{id}/activar")
    public ResponseEntity<ApiResponse<PeriodoDTO>> activarPeriodo(@PathVariable Long id) {
        try {
            Periodo periodo = periodoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Periodo no encontrado"));
            
            // Desactivar todos los demás periodos
            List<Periodo> periodosActivos = periodoRepository.findByEstado(Periodo.EstadoPeriodo.ACTIVO);
            for (Periodo p : periodosActivos) {
                p.setEstado(Periodo.EstadoPeriodo.CERRADO);
                periodoRepository.save(p);
            }
            
            periodo.setEstado(Periodo.EstadoPeriodo.ACTIVO);
            periodo = periodoRepository.save(periodo);
            
            return ResponseEntity.ok(ApiResponse.success(convertirPeriodoADTO(periodo)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al activar periodo: " + e.getMessage(), "ACA_028"));
        }
    }

    @PostMapping("/carreras")
    public ResponseEntity<ApiResponse<CarreraDTO>> crearCarrera(
            @Valid @RequestBody CrearCarreraRequest request) {
        try {
            Carrera carrera = new Carrera();
            
            // Generar código automáticamente si no se proporciona
            String codigo = request.getCodigo();
            if (codigo == null || codigo.trim().isEmpty()) {
                codigo = generarCodigoCarrera(request.getNombre());
            }
            
            // Verificar que el código no exista
            while (carreraRepository.findByCodigo(codigo).isPresent()) {
                codigo = generarCodigoCarreraUnico(request.getNombre());
            }
            
            carrera.setCodigo(codigo);
            carrera.setNombre(request.getNombre());
            carrera.setDuracionCiclos(request.getDuracionCiclos());
            carrera.setDescripcion(request.getDescripcion());
            carrera.setActivo(true);
            
            if (request.getCoordinadorId() != null) {
                Docente coordinador = docenteRepository.findById(request.getCoordinadorId())
                        .orElseThrow(() -> new RuntimeException("Coordinador no encontrado"));
                carrera.setCoordinador(coordinador);
            }
            
            carrera = carreraRepository.save(carrera);
            
            // Crear ciclos automáticamente
            crearCiclosParaCarrera(carrera);
            
            return ResponseEntity.ok(ApiResponse.success(convertirCarreraADTO(carrera)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear carrera: " + e.getMessage(), "ACA_029"));
        }
    }
    
    private String generarCodigoCarrera(String nombre) {
        // Extraer iniciales de las palabras importantes
        String[] palabras = nombre.toUpperCase().split(" ");
        StringBuilder codigo = new StringBuilder();
        
        for (String palabra : palabras) {
            // Saltar palabras comunes
            if (!palabra.equals("DE") && !palabra.equals("LA") && !palabra.equals("EL") && 
                !palabra.equals("EN") && !palabra.equals("Y") && palabra.length() > 2) {
                // Tomar las primeras letras de las palabras importantes
                if (codigo.length() < 4) {
                    codigo.append(palabra.charAt(0));
                }
            }
        }
        
        // Si no hay suficientes iniciales, usar las primeras letras del nombre
        if (codigo.length() < 2) {
            String sinEspacios = nombre.replaceAll("[^A-Za-z]", "").toUpperCase();
            if (sinEspacios.length() >= 3) {
                codigo = new StringBuilder(sinEspacios.substring(0, Math.min(3, sinEspacios.length())));
            } else {
                codigo = new StringBuilder(sinEspacios);
            }
        }
        
        return codigo.toString();
    }
    
    private String generarCodigoCarreraUnico(String nombre) {
        String baseCodigo = generarCodigoCarrera(nombre);
        int contador = 1;
        String codigo = baseCodigo;
        
        while (carreraRepository.findByCodigo(codigo).isPresent()) {
            codigo = baseCodigo + contador;
            contador++;
        }
        
        return codigo;
    }

    @PutMapping("/carreras/{id}")
    public ResponseEntity<ApiResponse<CarreraDTO>> actualizarCarrera(
            @PathVariable Long id,
            @Valid @RequestBody CrearCarreraRequest request) {
        try {
            Carrera carrera = carreraRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Carrera no encontrada"));
            
            // Solo actualizar el código si se proporciona explícitamente
            if (request.getCodigo() != null && !request.getCodigo().trim().isEmpty()) {
                // Verificar que el código no exista en otra carrera
                java.util.Optional<Carrera> carreraConCodigo = carreraRepository.findByCodigo(request.getCodigo());
                if (carreraConCodigo.isPresent() && !carreraConCodigo.get().getId().equals(carrera.getId())) {
                    throw new RuntimeException("El código ya está en uso por otra carrera");
                }
                carrera.setCodigo(request.getCodigo());
            }
            
            carrera.setNombre(request.getNombre());
            carrera.setDuracionCiclos(request.getDuracionCiclos());
            if (request.getDescripcion() != null) {
                carrera.setDescripcion(request.getDescripcion());
            }
            
            if (request.getCoordinadorId() != null) {
                Docente coordinador = docenteRepository.findById(request.getCoordinadorId())
                        .orElseThrow(() -> new RuntimeException("Coordinador no encontrado"));
                carrera.setCoordinador(coordinador);
            }
            
            carrera = carreraRepository.save(carrera);
            return ResponseEntity.ok(ApiResponse.success(convertirCarreraADTO(carrera)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar carrera: " + e.getMessage(), "ACA_030"));
        }
    }

    @PutMapping("/carreras/{id}/desactivar")
    public ResponseEntity<ApiResponse<CarreraDTO>> desactivarCarrera(@PathVariable Long id) {
        try {
            Carrera carrera = carreraRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Carrera no encontrada"));
            
            carrera.setActivo(false);
            carrera = carreraRepository.save(carrera);
            
            return ResponseEntity.ok(ApiResponse.success(convertirCarreraADTO(carrera)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al desactivar carrera: " + e.getMessage(), "ACA_031"));
        }
    }

    private void crearCiclosParaCarrera(Carrera carrera) {
        for (int i = 1; i <= carrera.getDuracionCiclos(); i++) {
            Ciclo ciclo = new Ciclo();
            ciclo.setCarrera(carrera);
            ciclo.setNumero(i);
            ciclo.setDescripcion("Ciclo " + i);
            cicloRepository.save(ciclo);
        }
    }
}

