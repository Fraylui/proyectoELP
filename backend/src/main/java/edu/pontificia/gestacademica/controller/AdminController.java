package edu.pontificia.gestacademica.controller;

import edu.pontificia.gestacademica.dto.*;
import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import edu.pontificia.gestacademica.service.*;
import java.time.LocalDate;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMINISTRACION')")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PeriodoRepository periodoRepository;

    @Autowired
    private CarreraRepository carreraRepository;

    @Autowired
    private AulaRepository aulaRepository;

    @Autowired
    private AuditoriaRepository auditoriaRepository;

    @Autowired
    private ConfiguracionSistemaRepository configuracionSistemaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private CicloRepository cicloRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private PdfGenerationService pdfGenerationService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private HistorialConfiguracionRepository historialConfiguracionRepository;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private AsignacionCursoService asignacionCursoService;

    @Autowired
    private HorarioService horarioService;

    @Autowired
    private PagoService pagoService;

    @Autowired
    private AsignacionCursoRepository asignacionCursoRepository;

    @Autowired
    private HorarioRepository horarioRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private AsistenciaService asistenciaService;

    @Autowired
    private TramiteService tramiteService;

    @Autowired
    private PermisoService permisoService;

    @Autowired
    private DocumentoService documentoService;

    @Autowired
    private AsistenciaRepository asistenciaRepository;

    @Autowired
    private TramiteRepository tramiteRepository;

    @Autowired
    private PermisoRepository permisoRepository;

    @Autowired
    private DocumentoRepository documentoRepository;

    @Value("${spring.datasource.url:jdbc:postgresql://localhost:5432/escuela_pontificia}")
    private String datasourceUrl;

    @Value("${spring.datasource.username:postgres}")
    private String datasourceUsername;

    @Value("${spring.datasource.password:root}")
    private String datasourcePassword;

    @Autowired
    private ObjectMapper objectMapper;

    // ========== DOCENTES ==========
    
    @GetMapping("/docentes")
    public ResponseEntity<ApiResponse<List<DocenteDTO>>> obtenerDocentes() {
        try {
            List<Docente> docentes = docenteRepository.findAll();
            List<DocenteDTO> docentesDTO = docentes.stream()
                    .map(this::convertirDocenteADTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(docentesDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener docentes: " + e.getMessage(), "ADM_015"));
        }
    }

    @PostMapping("/docentes")
    public ResponseEntity<ApiResponse<DocenteDTO>> crearDocente(
            @Valid @RequestBody CrearDocenteRequest request) {
        try {
            // Verificar que el DNI no exista
            if (docenteRepository.findByDni(request.getDni()).isPresent()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Ya existe un docente con el DNI: " + request.getDni(), "ADM_016"));
            }

            // Verificar que el email no exista
            if (usuarioRepository.findByEmail(request.getEmail()).isPresent()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Ya existe un usuario con el email: " + request.getEmail(), "ADM_017"));
            }

            // Crear usuario primero
            Usuario usuario = new Usuario();
            usuario.setEmail(request.getEmail());
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
            usuario.setActivo(true);
            usuario.setFechaCreacion(LocalDateTime.now());

            // Asignar rol DOCENTE
            Set<Rol> roles = new HashSet<>();
            Rol rolDocente = rolRepository.findByNombre(Rol.TipoRol.DOCENTE)
                    .orElseThrow(() -> new RuntimeException("Rol DOCENTE no encontrado"));
            roles.add(rolDocente);
            usuario.setRoles(roles);

            usuario = usuarioRepository.save(usuario);

            // Crear docente
            Docente docente = new Docente();
            docente.setUsuario(usuario);
            docente.setDni(request.getDni());
            docente.setNombres(request.getNombres());
            docente.setApellidos(request.getApellidos());
            if (request.getTelefono() != null && !request.getTelefono().isEmpty()) {
                docente.setTelefono(request.getTelefono());
            }
            if (request.getDireccion() != null && !request.getDireccion().isEmpty()) {
                docente.setDireccion(request.getDireccion());
            }
            if (request.getFechaNacimiento() != null) {
                docente.setFechaNacimiento(request.getFechaNacimiento());
            }
            if (request.getEspecialidad() != null && !request.getEspecialidad().isEmpty()) {
                docente.setEspecialidad(request.getEspecialidad());
            }
            if (request.getGradoAcademico() != null && !request.getGradoAcademico().isEmpty()) {
                docente.setGradoAcademico(request.getGradoAcademico());
            }
            docente.setActivo(request.getActivo() != null ? request.getActivo() : true);
            docente.setFechaCreacion(LocalDateTime.now());

            docente = docenteRepository.save(docente);

            // Asociar docente al usuario
            usuario.setDocente(docente);
            usuarioRepository.save(usuario);

            // Registrar en auditoría
            UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            Usuario usuarioAdmin = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
            
            auditoriaService.registrarAccion(
                    usuarioAdmin,
                    usuarioAdmin != null && usuarioAdmin.getRolPrincipal() != null ? usuarioAdmin.getRolPrincipal().name() : "SIN_ROL",
                    Auditoria.TipoAccion.CREAR,
                    "Docente",
                    docente.getId(),
                    null,
                    null,
                    null,
                    true,
                    null
            );

            return ResponseEntity.ok(ApiResponse.success(convertirDocenteADTO(docente)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear docente: " + e.getMessage(), "ADM_018"));
        }
    }

    @PutMapping("/docentes/{id}")
    public ResponseEntity<ApiResponse<DocenteDTO>> actualizarDocente(
            @PathVariable Long id,
            @Valid @RequestBody CrearDocenteRequest request) {
        try {
            Docente docente = docenteRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

            // Verificar DNI único (excepto el actual)
            docenteRepository.findByDni(request.getDni())
                    .ifPresent(d -> {
                        if (!d.getId().equals(id)) {
                            throw new RuntimeException("Ya existe otro docente con el DNI: " + request.getDni());
                        }
                    });

            docente.setDni(request.getDni());
            docente.setNombres(request.getNombres());
            docente.setApellidos(request.getApellidos());
            docente.setTelefono(request.getTelefono());
            docente.setDireccion(request.getDireccion());
            docente.setFechaNacimiento(request.getFechaNacimiento());
            docente.setEspecialidad(request.getEspecialidad());
            docente.setGradoAcademico(request.getGradoAcademico());
            if (request.getActivo() != null) {
                docente.setActivo(request.getActivo());
            }

            // Actualizar email si es diferente
            if (docente.getUsuario() != null && 
                !docente.getUsuario().getEmail().equals(request.getEmail())) {
                // Verificar que el nuevo email no exista
                if (usuarioRepository.findByEmail(request.getEmail()).isPresent()) {
                    return ResponseEntity.badRequest()
                            .body(ApiResponse.error("Ya existe un usuario con el email: " + request.getEmail(), "ADM_019"));
                }
                docente.getUsuario().setEmail(request.getEmail());
                usuarioRepository.save(docente.getUsuario());
            }

            // Actualizar contraseña si se proporciona
            if (request.getPassword() != null && !request.getPassword().isEmpty()) {
                docente.getUsuario().setPassword(passwordEncoder.encode(request.getPassword()));
                usuarioRepository.save(docente.getUsuario());
            }

            docente = docenteRepository.save(docente);

            return ResponseEntity.ok(ApiResponse.success(convertirDocenteADTO(docente)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar docente: " + e.getMessage(), "ADM_020"));
        }
    }

    private DocenteDTO convertirDocenteADTO(Docente docente) {
        DocenteDTO dto = new DocenteDTO();
        dto.setId(docente.getId());
        dto.setDni(docente.getDni());
        dto.setNombres(docente.getNombres());
        dto.setApellidos(docente.getApellidos());
        dto.setNombreCompleto(docente.getNombreCompleto());
        dto.setTelefono(docente.getTelefono());
        dto.setDireccion(docente.getDireccion());
        dto.setFechaNacimiento(docente.getFechaNacimiento());
        dto.setEspecialidad(docente.getEspecialidad());
        dto.setGradoAcademico(docente.getGradoAcademico());
        dto.setActivo(docente.getActivo());
        
        if (docente.getUsuario() != null) {
            dto.setEmail(docente.getUsuario().getEmail());
        }
        
        return dto;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Object>> dashboard() {
        try {
            java.util.Map<String, Object> estadisticas = new java.util.HashMap<>();
            
            // Total de usuarios activos (optimizado - cuenta directamente en BD)
            long totalUsuarios = usuarioRepository.countActivos();
            
            // Total de periodos activos (ya optimizado - query específica)
            long totalPeriodosActivos = periodoRepository.findByEstado(Periodo.EstadoPeriodo.ACTIVO).size();
            
            // Total de carreras (ya optimizado - count en BD)
            long totalCarreras = carreraRepository.count();
            
            // Total de cursos activos (ya optimizado - query específica)
            long totalCursos = cursoRepository.countByActivoTrue();
            
            // Total de aulas (ya optimizado - count en BD)
            long totalAulas = aulaRepository.count();
            
            // Últimos 5 registros de auditoría (optimizado - query específica con LIMIT)
            List<Auditoria> ultimasAuditoriasEntidades = auditoriaRepository.findFirst5ByOrderByTimestampDesc();
            
            List<AuditoriaDTO> ultimasAuditorias = ultimasAuditoriasEntidades.stream()
                    .map(this::convertirAuditoriaADTO)
                    .collect(java.util.stream.Collectors.toList());
            
            estadisticas.put("totalUsuarios", totalUsuarios);
            estadisticas.put("totalPeriodosActivos", totalPeriodosActivos);
            estadisticas.put("totalCarreras", totalCarreras);
            estadisticas.put("totalCursos", totalCursos);
            estadisticas.put("totalAulas", totalAulas);
            estadisticas.put("ultimasAuditorias", ultimasAuditorias);
            
            return ResponseEntity.ok(ApiResponse.success(estadisticas));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener dashboard: " + e.getMessage(), "ADM_001"));
        }
    }

    @GetMapping("/usuarios")
    public ResponseEntity<ApiResponse<Map<String, Object>>> obtenerUsuarios(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Boolean activo) {
        try {
            // Configurar paginación (por defecto: página 0, tamaño 20)
            int pageNumber = (page != null && page >= 0) ? page : 0;
            int pageSize = (size != null && size > 0 && size <= 100) ? size : 20;
            Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("email").ascending());

            Page<Usuario> usuariosPage;
            if (activo != null) {
                // Filtrar por activo usando query específica
                List<Usuario> usuariosActivos = activo 
                    ? usuarioRepository.findActivos()
                    : usuarioRepository.findAll().stream()
                        .filter(u -> !u.getActivo())
                        .collect(Collectors.toList());
                
                // Paginación manual para usuarios filtrados
                int start = (int) pageable.getOffset();
                int end = Math.min((start + pageable.getPageSize()), usuariosActivos.size());
                List<Usuario> usuariosPaginated = usuariosActivos.subList(start, end);
                
                // Crear Page manual
                Page<Usuario> pageResult = new org.springframework.data.domain.PageImpl<>(
                    usuariosPaginated, pageable, usuariosActivos.size());
                usuariosPage = pageResult;
            } else {
                usuariosPage = usuarioRepository.findAll(pageable);
            }

            List<UsuarioDTO> usuariosDTO = usuariosPage.getContent().stream()
                    .map(this::convertirUsuarioADTO)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("content", usuariosDTO);
            response.put("totalElements", usuariosPage.getTotalElements());
            response.put("totalPages", usuariosPage.getTotalPages());
            response.put("currentPage", usuariosPage.getNumber());
            response.put("pageSize", usuariosPage.getSize());
            response.put("hasNext", usuariosPage.hasNext());
            response.put("hasPrevious", usuariosPage.hasPrevious());

            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener usuarios: " + e.getMessage(), "ADM_002"));
        }
    }

    @PostMapping("/usuarios")
    public ResponseEntity<ApiResponse<UsuarioDTO>> crearUsuario(
            @Valid @RequestBody CrearUsuarioRequest request) {
        try {
            // Verificar que el email no exista
            if (usuarioRepository.findByEmail(request.getEmail()).isPresent()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Ya existe un usuario con el email: " + request.getEmail(), "ADM_003"));
            }

            Usuario usuario = new Usuario();
            usuario.setEmail(request.getEmail());
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
            usuario.setActivo(true);
            usuario.setFechaCreacion(LocalDateTime.now());

            // Asignar roles
            Set<Rol> roles = new HashSet<>();
            for (String rolNombre : request.getRoles()) {
                Rol rol = rolRepository.findByNombre(Rol.TipoRol.valueOf(rolNombre))
                        .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + rolNombre));
                roles.add(rol);
            }
            usuario.setRoles(roles);

            // Si es docente, asociar perfil
            if (request.getDocenteId() != null) {
                Docente docente = docenteRepository.findById(request.getDocenteId())
                        .orElseThrow(() -> new RuntimeException("Docente no encontrado"));
                usuario.setDocente(docente);
            }

            usuario = usuarioRepository.save(usuario);

            return ResponseEntity.ok(ApiResponse.success(convertirUsuarioADTO(usuario)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear usuario: " + e.getMessage(), "ADM_003"));
        }
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<ApiResponse<UsuarioDTO>> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarUsuarioRequest request) {
        try {
            Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            
            if (request.getEmail() != null) {
                usuario.setEmail(request.getEmail());
            }
            if (request.getActivo() != null) {
                usuario.setActivo(request.getActivo());
            }
            
            usuario = usuarioRepository.save(usuario);
            return ResponseEntity.ok(ApiResponse.success(convertirUsuarioADTO(usuario)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar usuario: " + e.getMessage(), "ADM_004"));
        }
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<ApiResponse<String>> eliminarUsuario(@PathVariable Long id) {
        try {
            Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            
            usuario.setActivo(false);
            usuarioRepository.save(usuario);
            
            return ResponseEntity.ok(ApiResponse.success("Usuario desactivado exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al eliminar usuario: " + e.getMessage(), "ADM_005"));
        }
    }

    @GetMapping("/periodos")
    public ResponseEntity<ApiResponse<Map<String, Object>>> obtenerPeriodos(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        try {
            // Configurar paginación (por defecto: página 0, tamaño 50)
            int pageNumber = (page != null && page >= 0) ? page : 0;
            int pageSize = (size != null && size > 0 && size <= 100) ? size : 50;
            Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("fechaInicio").descending());

            Page<Periodo> periodosPage = periodoRepository.findAll(pageable);
            
            List<PeriodoDTO> periodosDTO = periodosPage.getContent().stream()
                    .map(this::convertirPeriodoADTO)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("content", periodosDTO);
            response.put("totalElements", periodosPage.getTotalElements());
            response.put("totalPages", periodosPage.getTotalPages());
            response.put("currentPage", periodosPage.getNumber());
            response.put("pageSize", periodosPage.getSize());
            response.put("hasNext", periodosPage.hasNext());
            response.put("hasPrevious", periodosPage.hasPrevious());

            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener periodos: " + e.getMessage(), "ADM_006"));
        }
    }

    @PostMapping("/periodos")
    public ResponseEntity<ApiResponse<PeriodoDTO>> crearPeriodo(
            @Valid @RequestBody CrearPeriodoRequest request) {
        try {
            Periodo periodo = new Periodo();
            periodo.setCodigo(request.getCodigo());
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
                    .body(ApiResponse.error("Error al crear periodo: " + e.getMessage(), "ADM_007"));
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
                    .body(ApiResponse.error("Error al activar periodo: " + e.getMessage(), "ADM_008"));
        }
    }

    @GetMapping("/carreras")
    public ResponseEntity<ApiResponse<Map<String, Object>>> obtenerCarreras(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        try {
            // Configurar paginación (por defecto: página 0, tamaño 50)
            int pageNumber = (page != null && page >= 0) ? page : 0;
            int pageSize = (size != null && size > 0 && size <= 100) ? size : 50;
            Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("codigo").ascending());

            Page<Carrera> carrerasPage = carreraRepository.findAll(pageable);
            
            List<CarreraDTO> carrerasDTO = carrerasPage.getContent().stream()
                    .map(this::convertirCarreraADTO)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("content", carrerasDTO);
            response.put("totalElements", carrerasPage.getTotalElements());
            response.put("totalPages", carrerasPage.getTotalPages());
            response.put("currentPage", carrerasPage.getNumber());
            response.put("pageSize", carrerasPage.getSize());
            response.put("hasNext", carrerasPage.hasNext());
            response.put("hasPrevious", carrerasPage.hasPrevious());

            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener carreras: " + e.getMessage(), "ADM_009"));
        }
    }

    @PostMapping("/carreras")
    public ResponseEntity<ApiResponse<CarreraDTO>> crearCarrera(
            @Valid @RequestBody CrearCarreraRequest request) {
        try {
            Carrera carrera = new Carrera();
            carrera.setCodigo(request.getCodigo());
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
                    .body(ApiResponse.error("Error al crear carrera: " + e.getMessage(), "ADM_010"));
        }
    }

    @GetMapping("/aulas")
    public ResponseEntity<ApiResponse<Map<String, Object>>> obtenerAulas(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        try {
            // Configurar paginación (por defecto: página 0, tamaño 50)
            int pageNumber = (page != null && page >= 0) ? page : 0;
            int pageSize = (size != null && size > 0 && size <= 100) ? size : 50;
            Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("codigo").ascending());

            Page<Aula> aulasPage = aulaRepository.findAll(pageable);
            
            List<AulaDTO> aulasDTO = aulasPage.getContent().stream()
                    .map(this::convertirAulaADTO)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("content", aulasDTO);
            response.put("totalElements", aulasPage.getTotalElements());
            response.put("totalPages", aulasPage.getTotalPages());
            response.put("currentPage", aulasPage.getNumber());
            response.put("pageSize", aulasPage.getSize());
            response.put("hasNext", aulasPage.hasNext());
            response.put("hasPrevious", aulasPage.hasPrevious());

            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener aulas: " + e.getMessage(), "ADM_011"));
        }
    }

    @PostMapping("/aulas")
    public ResponseEntity<ApiResponse<AulaDTO>> crearAula(
            @Valid @RequestBody CrearAulaRequest request) {
        try {
            Aula aula = new Aula();
            aula.setCodigo(request.getCodigo());
            aula.setNombre(request.getNombre());
            aula.setTipo(Aula.TipoAula.valueOf(request.getTipo()));
            aula.setCapacidad(request.getCapacidad());
            aula.setEquipamiento(request.getEquipamiento());
            aula.setEdificio(request.getEdificio());
            aula.setPiso(request.getPiso());
            aula.setEstado(Aula.EstadoAula.DISPONIBLE);
            
            aula = aulaRepository.save(aula);
            return ResponseEntity.ok(ApiResponse.success(convertirAulaADTO(aula)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear aula: " + e.getMessage(), "ADM_012"));
        }
    }

    @GetMapping("/auditoria")
    public ResponseEntity<ApiResponse<Object>> obtenerAuditoria(
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String accion,
            @RequestParam(required = false) String entidadAfectada,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "50") int size) {
        try {
            // Validar parámetros de paginación
            if (page < 0) page = 0;
            if (size < 1) size = 50;
            if (size > 100) size = 100; // Límite máximo
            
            // Convertir fechas
            java.time.LocalDateTime fechaInicioDateTime = null;
            java.time.LocalDateTime fechaFinDateTime = null;
            
            if (fechaInicio != null && !fechaInicio.isEmpty()) {
                try {
                    java.time.LocalDate fechaInicioDate = java.time.LocalDate.parse(fechaInicio);
                    fechaInicioDateTime = fechaInicioDate.atStartOfDay();
                } catch (Exception e) {
                    // Ignorar error de parsing
                }
            }
            
            if (fechaFin != null && !fechaFin.isEmpty()) {
                try {
                    java.time.LocalDate fechaFinDate = java.time.LocalDate.parse(fechaFin);
                    fechaFinDateTime = fechaFinDate.atTime(23, 59, 59);
                } catch (Exception e) {
                    // Ignorar error de parsing
                }
            }
            
            // Convertir acción a enum
            Auditoria.TipoAccion accionEnum = null;
            if (accion != null && !accion.isEmpty()) {
                try {
                    accionEnum = Auditoria.TipoAccion.valueOf(accion);
                } catch (Exception e) {
                    // Ignorar si no es un enum válido
                }
            }
            
            // Obtener total de registros
            long totalItems = auditoriaRepository.countWithFilters(
                    fechaInicioDateTime,
                    fechaFinDateTime,
                    usuarioId,
                    accionEnum,
                    entidadAfectada
            );
            
            // Obtener auditorías paginadas
            List<Auditoria> todasAuditorias = auditoriaRepository.findWithFilters(
                    fechaInicioDateTime,
                    fechaFinDateTime,
                    usuarioId,
                    accionEnum,
                    entidadAfectada
            );
            
            // Aplicar paginación manual (si no se usa Pageable de Spring Data)
            int startIndex = page * size;
            int endIndex = Math.min(startIndex + size, todasAuditorias.size());
            List<Auditoria> auditoriasPaginadas = todasAuditorias.stream()
                    .skip(startIndex)
                    .limit(size)
                    .collect(Collectors.toList());
            
            List<AuditoriaDTO> auditoriasDTO = auditoriasPaginadas.stream()
                    .map(this::convertirAuditoriaADTO)
                    .collect(Collectors.toList());
            
            // Si se solicita paginación (page > 0 o size != 50 por defecto), retornar PageResponse
            if (page > 0 || size != 50) {
                edu.pontificia.gestacademica.dto.PageResponse<AuditoriaDTO> pageResponse = 
                        edu.pontificia.gestacademica.dto.PageResponse.of(auditoriasDTO, page, size, totalItems);
                return ResponseEntity.ok(ApiResponse.success(pageResponse));
            } else {
                // Compatibilidad: Si no se solicita paginación explícita, retornar lista simple (limitado)
                List<AuditoriaDTO> auditoriasLimitadas = auditoriasDTO.stream()
                        .limit(1000) // Límite para mejor rendimiento
                        .collect(Collectors.toList());
                return ResponseEntity.ok(ApiResponse.success(auditoriasLimitadas));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener auditoría: " + e.getMessage(), "ADM_013"));
        }
    }

    @GetMapping("/auditoria/exportar-pdf")
    public ResponseEntity<Resource> exportarAuditoriaPDF(
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String accion,
            @RequestParam(required = false) String entidadAfectada) {
        try {
            // Obtener auditorías con los mismos filtros
            List<Auditoria> auditorias = obtenerAuditoriasFiltradas(fechaInicio, fechaFin, usuarioId, accion, entidadAfectada);
            
            // Convertir a DTOs
            List<AuditoriaDTO> auditoriasDTO = auditorias.stream()
                    .map(this::convertirAuditoriaADTO)
                    .limit(5000)
                    .collect(Collectors.toList());
            
            // Obtener información del usuario para el reporte
            String usuarioNombre = null;
            if (usuarioId != null) {
                Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
                if (usuario != null) {
                    usuarioNombre = usuario.getEmail();
                }
            }
            
            // Generar PDF
            String rutaPdf = pdfGenerationService.generarPdfAuditoria(
                    auditoriasDTO, fechaInicio, fechaFin, usuarioNombre, accion, entidadAfectada);
            
            // Leer archivo
            Path archivoPath = Paths.get(rutaPdf);
            Resource resource = new UrlResource(archivoPath.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.badRequest()
                        .body(null);
            }
            
            // Descargar archivo
            String nombreArchivo = "AUDITORIA_" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombreArchivo + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(null);
        }
    }

    @GetMapping("/auditoria/exportar-excel")
    public ResponseEntity<Resource> exportarAuditoriaExcel(
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String accion,
            @RequestParam(required = false) String entidadAfectada) {
        try {
            // Obtener auditorías con los mismos filtros
            List<Auditoria> auditorias = obtenerAuditoriasFiltradas(fechaInicio, fechaFin, usuarioId, accion, entidadAfectada);
            
            // Convertir a DTOs
            List<AuditoriaDTO> auditoriasDTO = auditorias.stream()
                    .map(this::convertirAuditoriaADTO)
                    .limit(5000)
                    .collect(Collectors.toList());
            
            // Obtener información del usuario para el reporte
            String usuarioNombre = null;
            if (usuarioId != null) {
                Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
                if (usuario != null) {
                    usuarioNombre = usuario.getEmail();
                }
            }
            
            // Generar Excel
            String rutaExcel = pdfGenerationService.generarExcelAuditoria(
                    auditoriasDTO, fechaInicio, fechaFin, usuarioNombre, accion, entidadAfectada);
            
            // Leer archivo
            Path archivoPath = Paths.get(rutaExcel);
            Resource resource = new UrlResource(archivoPath.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.badRequest()
                        .body(null);
            }
            
            // Descargar archivo
            String nombreArchivo = "AUDITORIA_" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombreArchivo + "\"")
                    .body(resource);
        } catch (Exception e) {
            logger.error("Error al obtener auditorías filtradas", e);
            return ResponseEntity.badRequest()
                    .body(null);
        }
    }

    /**
     * Método auxiliar optimizado para obtener auditorías filtradas usando queries JPA
     */
    private List<Auditoria> obtenerAuditoriasFiltradas(String fechaInicio, String fechaFin,
                                                       Long usuarioId, String accion, String entidadAfectada) {
        // Convertir parámetros a tipos necesarios
        java.time.LocalDateTime fechaInicioDateTime = null;
        java.time.LocalDateTime fechaFinDateTime = null;
        Auditoria.TipoAccion accionEnum = null;
        
        // Parsear fechas
        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            try {
                java.time.LocalDate fechaInicioDate = java.time.LocalDate.parse(fechaInicio);
                fechaInicioDateTime = fechaInicioDate.atStartOfDay();
            } catch (Exception e) {
                // Ignorar error de parsing
            }
        }
        
        if (fechaFin != null && !fechaFin.isEmpty()) {
            try {
                java.time.LocalDate fechaFinDate = java.time.LocalDate.parse(fechaFin);
                fechaFinDateTime = fechaFinDate.atTime(23, 59, 59);
            } catch (Exception e) {
                // Ignorar error de parsing
            }
        }
        
        // Convertir acción a enum
        if (accion != null && !accion.isEmpty()) {
            try {
                accionEnum = Auditoria.TipoAccion.valueOf(accion);
            } catch (Exception e) {
                // Ignorar si no es un enum válido
            }
        }
        
        // Usar query optimizada de JPA
        try {
            return auditoriaRepository.findWithFilters(
                fechaInicioDateTime,
                fechaFinDateTime,
                usuarioId,
                accionEnum,
                entidadAfectada
            );
        } catch (Exception e) {
            // Si falla la query optimizada, usar método anterior como fallback
            logger.warn("Error al usar query optimizada, usando fallback: {}", e.getMessage());
            return obtenerAuditoriasFiltradasFallback(fechaInicio, fechaFin, usuarioId, accion, entidadAfectada);
        }
    }
    
    /**
     * Método fallback para obtener auditorías filtradas (método anterior)
     */
    private List<Auditoria> obtenerAuditoriasFiltradasFallback(String fechaInicio, String fechaFin,
                                                               Long usuarioId, String accion, String entidadAfectada) {
        List<Auditoria> auditorias = auditoriaRepository.findAll();
        
        // Filtrar por fecha
        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            try {
                java.time.LocalDate fechaInicioDate = java.time.LocalDate.parse(fechaInicio);
                java.time.LocalDateTime fechaInicioDateTime = fechaInicioDate.atStartOfDay();
                auditorias = auditorias.stream()
                        .filter(a -> a.getTimestamp() != null && 
                                !a.getTimestamp().isBefore(fechaInicioDateTime))
                        .collect(Collectors.toList());
            } catch (Exception e) {
                // Ignorar error de parsing
            }
        }
        
        if (fechaFin != null && !fechaFin.isEmpty()) {
            try {
                java.time.LocalDate fechaFinDate = java.time.LocalDate.parse(fechaFin);
                java.time.LocalDateTime fechaFinDateTime = fechaFinDate.atTime(23, 59, 59);
                auditorias = auditorias.stream()
                        .filter(a -> a.getTimestamp() != null && 
                                !a.getTimestamp().isAfter(fechaFinDateTime))
                        .collect(Collectors.toList());
            } catch (Exception e) {
                // Ignorar error de parsing
            }
        }
        
        if (usuarioId != null) {
            auditorias = auditorias.stream()
                    .filter(a -> a.getUsuario() != null && a.getUsuario().getId().equals(usuarioId))
                    .collect(Collectors.toList());
        }
        
        if (accion != null && !accion.isEmpty()) {
            auditorias = auditorias.stream()
                    .filter(a -> a.getAccion() != null && a.getAccion().name().equals(accion))
                    .collect(Collectors.toList());
        }
        
        if (entidadAfectada != null && !entidadAfectada.isEmpty()) {
            auditorias = auditorias.stream()
                    .filter(a -> entidadAfectada.equals(a.getEntidadAfectada()))
                    .collect(Collectors.toList());
        }
        
        // Ordenar por fecha más reciente primero
        auditorias.sort((a1, a2) -> {
            if (a1.getTimestamp() == null && a2.getTimestamp() == null) return 0;
            if (a1.getTimestamp() == null) return 1;
            if (a2.getTimestamp() == null) return -1;
            return a2.getTimestamp().compareTo(a1.getTimestamp());
        });
        
        return auditorias;
    }

    @GetMapping("/configuracion")
    public ResponseEntity<ApiResponse<List<ConfiguracionDTO>>> obtenerConfiguraciones() {
        try {
            List<ConfiguracionSistema> configuraciones = configuracionSistemaRepository.findAll();
            List<ConfiguracionDTO> configsDTO = configuraciones.stream()
                    .map(this::convertirConfiguracionADTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(configsDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener configuraciones: " + e.getMessage(), "ADM_014"));
        }
    }

    @PutMapping("/configuracion/{clave}")
    public ResponseEntity<ApiResponse<ConfiguracionDTO>> actualizarConfiguracion(
            @PathVariable String clave,
            @RequestParam String valor,
            @RequestParam(required = false) String motivo) {
        try {
            ConfiguracionSistema config = configuracionSistemaRepository.findByClave(clave)
                    .orElseThrow(() -> new RuntimeException("Configuración no encontrada"));
            
            UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
            
            // Guardar valor anterior para el historial
            String valorAnterior = config.getValor();
            
            // Actualizar configuración
            config.setValor(valor);
            config.setModificadoPor(usuario);
            config.setFechaModificacion(LocalDateTime.now());
            config = configuracionSistemaRepository.save(config);
            
            // Guardar en historial
            HistorialConfiguracion historial = new HistorialConfiguracion();
            historial.setConfiguracion(config);
            historial.setClave(config.getClave());
            historial.setValorAnterior(valorAnterior);
            historial.setValorNuevo(valor);
            historial.setModificadoPor(usuario);
            historial.setFechaModificacion(LocalDateTime.now());
            if (motivo != null && !motivo.trim().isEmpty()) {
                historial.setMotivo(motivo);
            }
            historialConfiguracionRepository.save(historial);
            
            return ResponseEntity.ok(ApiResponse.success(convertirConfiguracionADTO(config)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar configuración: " + e.getMessage(), "ADM_015"));
        }
    }
    
    @GetMapping("/configuracion/historial")
    public ResponseEntity<ApiResponse<List<HistorialConfiguracionDTO>>> obtenerHistorialConfiguracion(
            @RequestParam(required = false) Long configuracionId,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String clave) {
        try {
            java.time.LocalDateTime fechaInicioDateTime = null;
            java.time.LocalDateTime fechaFinDateTime = null;
            
            if (fechaInicio != null && !fechaInicio.isEmpty()) {
                try {
                    java.time.LocalDate fechaInicioDate = java.time.LocalDate.parse(fechaInicio);
                    fechaInicioDateTime = fechaInicioDate.atStartOfDay();
                } catch (Exception e) {
                    // Ignorar error de parsing
                }
            }
            
            if (fechaFin != null && !fechaFin.isEmpty()) {
                try {
                    java.time.LocalDate fechaFinDate = java.time.LocalDate.parse(fechaFin);
                    fechaFinDateTime = fechaFinDate.atTime(23, 59, 59);
                } catch (Exception e) {
                    // Ignorar error de parsing
                }
            }
            
            List<HistorialConfiguracion> historiales = historialConfiguracionRepository.findWithFilters(
                    configuracionId,
                    fechaInicioDateTime,
                    fechaFinDateTime,
                    usuarioId,
                    clave
            );
            
            List<HistorialConfiguracionDTO> historialesDTO = historiales.stream()
                    .map(this::convertirHistorialADTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success(historialesDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener historial de configuración: " + e.getMessage(), "ADM_016"));
        }
    }

    // Métodos de conversión a DTO
    private UsuarioDTO convertirUsuarioADTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setEmail(usuario.getEmail());
        dto.setActivo(usuario.getActivo());
        dto.setFechaCreacion(usuario.getFechaCreacion());
        dto.setUltimoAcceso(usuario.getUltimoAcceso());
        if (usuario.getDocente() != null) {
            dto.setDocenteId(usuario.getDocente().getId());
            dto.setDocenteNombre(usuario.getDocente().getNombreCompleto());
        }
        dto.setRoles(usuario.getRoles().stream()
                .map(r -> r.getNombre().name())
                .collect(Collectors.toList()));
        return dto;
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
        dto.setEstado(periodo.getEstado().name());
        return dto;
    }

    private CarreraDTO convertirCarreraADTO(Carrera carrera) {
        CarreraDTO dto = new CarreraDTO();
        dto.setId(carrera.getId());
        dto.setCodigo(carrera.getCodigo());
        dto.setNombre(carrera.getNombre());
        dto.setDuracionCiclos(carrera.getDuracionCiclos());
        dto.setDescripcion(carrera.getDescripcion());
        dto.setActivo(carrera.getActivo());
        if (carrera.getCoordinador() != null) {
            dto.setCoordinadorId(carrera.getCoordinador().getId());
            dto.setCoordinadorNombre(carrera.getCoordinador().getNombreCompleto());
        }
        return dto;
    }

    private AulaDTO convertirAulaADTO(Aula aula) {
        AulaDTO dto = new AulaDTO();
        dto.setId(aula.getId());
        dto.setCodigo(aula.getCodigo());
        dto.setNombre(aula.getNombre());
        dto.setTipo(aula.getTipo().name());
        dto.setCapacidad(aula.getCapacidad());
        dto.setEquipamiento(aula.getEquipamiento());
        dto.setEdificio(aula.getEdificio());
        dto.setPiso(aula.getPiso());
        dto.setEstado(aula.getEstado().name());
        return dto;
    }

    private AuditoriaDTO convertirAuditoriaADTO(Auditoria auditoria) {
        AuditoriaDTO dto = new AuditoriaDTO();
        dto.setId(auditoria.getId());
        if (auditoria.getUsuario() != null) {
            dto.setUsuarioId(auditoria.getUsuario().getId());
            dto.setUsuarioEmail(auditoria.getUsuario().getEmail());
        }
        dto.setRol(auditoria.getRol());
        dto.setAccion(auditoria.getAccion().name());
        dto.setEntidadAfectada(auditoria.getEntidadAfectada());
        dto.setIdEntidad(auditoria.getIdEntidad());
        dto.setDetalles(auditoria.getDetalles());
        dto.setIpAddress(auditoria.getIpAddress());
        dto.setUserAgent(auditoria.getUserAgent());
        dto.setTimestamp(auditoria.getTimestamp());
        dto.setExitoso(auditoria.getExitoso());
        dto.setMensajeError(auditoria.getMensajeError());
        return dto;
    }

    private HistorialConfiguracionDTO convertirHistorialADTO(HistorialConfiguracion historial) {
        HistorialConfiguracionDTO dto = new HistorialConfiguracionDTO();
        dto.setId(historial.getId());
        if (historial.getConfiguracion() != null) {
            dto.setConfiguracionId(historial.getConfiguracion().getId());
        }
        dto.setClave(historial.getClave());
        dto.setValorAnterior(historial.getValorAnterior());
        dto.setValorNuevo(historial.getValorNuevo());
        if (historial.getModificadoPor() != null) {
            dto.setModificadoPorId(historial.getModificadoPor().getId());
            dto.setModificadoPorNombre(historial.getModificadoPor().getEmail());
        }
        dto.setFechaModificacion(historial.getFechaModificacion());
        dto.setMotivo(historial.getMotivo());
        return dto;
    }

    private ConfiguracionDTO convertirConfiguracionADTO(ConfiguracionSistema config) {
        ConfiguracionDTO dto = new ConfiguracionDTO();
        dto.setId(config.getId());
        dto.setClave(config.getClave());
        dto.setValor(config.getValor());
        dto.setTipo(config.getTipo().name());
        dto.setDescripcion(config.getDescripcion());
        dto.setFechaModificacion(config.getFechaModificacion());
        if (config.getModificadoPor() != null) {
            dto.setModificadoPor(config.getModificadoPor().getEmail());
        }
        return dto;
    }

    private void crearCiclosParaCarrera(Carrera carrera) {
        // Crear ciclos automáticamente según la duración de la carrera
        for (int i = 1; i <= carrera.getDuracionCiclos(); i++) {
            Ciclo ciclo = new Ciclo();
            ciclo.setCarrera(carrera);
            ciclo.setNumero(i);
            ciclo.setDescripcion("Ciclo " + i);
            cicloRepository.save(ciclo);
        }
    }

    // ========== CURSOS ==========

    @GetMapping("/cursos")
    public ResponseEntity<ApiResponse<PageResponse<CursoDTO>>> obtenerCursos(
            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) Long carreraId,
            @RequestParam(required = false) Boolean activo,
            Pageable pageable) {
        try {
            // Si no se proporciona Pageable, usar valores por defecto
            if (pageable == null || !pageable.getSort().isSorted()) {
                pageable = PageRequest.of(
                    pageable != null ? pageable.getPageNumber() : 0,
                    pageable != null && pageable.getPageSize() > 0 ? pageable.getPageSize() : 20,
                    Sort.by("codigo").ascending()
                );
            }
            
            // Usar paginación en base de datos (optimizado)
            Page<CursoDTO> cursosPage = cursoService.obtenerCursos(periodoId, carreraId, activo, pageable);
            
            // Convertir Page de Spring a PageResponse DTO
            PageResponse<CursoDTO> response = new PageResponse<>(
                cursosPage.getContent(),
                cursosPage.getNumber(),
                cursosPage.getSize(),
                cursosPage.getTotalElements(),
                cursosPage.getTotalPages(),
                cursosPage.hasNext(),
                cursosPage.hasPrevious()
            );
            
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            logger.error("Error al obtener cursos: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener cursos: " + e.getMessage(), "ADM_017"));
        }
    }

    @GetMapping("/cursos/{id}")
    public ResponseEntity<ApiResponse<CursoDTO>> obtenerCurso(@PathVariable Long id) {
        try {
            CursoDTO curso = cursoService.obtenerCursoPorId(id);
            return ResponseEntity.ok(ApiResponse.success(curso));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener curso: " + e.getMessage(), "ADM_018"));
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
                    .body(ApiResponse.error("Error al crear curso: " + e.getMessage(), "ADM_019"));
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
                    .body(ApiResponse.error("Error al actualizar curso: " + e.getMessage(), "ADM_020"));
        }
    }

    @PutMapping("/cursos/{id}/activar")
    public ResponseEntity<ApiResponse<CursoDTO>> activarCurso(@PathVariable Long id) {
        try {
            Curso curso = cursoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Curso no encontrado"));
            curso.setActivo(true);
            curso = cursoRepository.save(curso);
            return ResponseEntity.ok(ApiResponse.success(cursoService.obtenerCursoPorId(id)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al activar curso: " + e.getMessage(), "ADM_021"));
        }
    }

    @DeleteMapping("/cursos/{id}")
    public ResponseEntity<ApiResponse<String>> desactivarCurso(@PathVariable Long id) {
        try {
            Curso curso = cursoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Curso no encontrado"));
            curso.setActivo(false);
            cursoRepository.save(curso);
            return ResponseEntity.ok(ApiResponse.success("Curso desactivado exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al desactivar curso: " + e.getMessage(), "ADM_022"));
        }
    }

    // ========== ASIGNACIONES ==========

    @GetMapping("/asignaciones")
    public ResponseEntity<ApiResponse<Map<String, Object>>> obtenerAsignaciones(
            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) Long docenteId,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        try {
            // Usar directamente el servicio que ya tiene la lógica optimizada
            List<AsignacionCursoDTO> todasAsignaciones = asignacionCursoService.obtenerAsignaciones(periodoId, null, docenteId);
            
            // Filtrar por estado si se proporciona
            if (estado != null && !estado.isEmpty()) {
                todasAsignaciones = todasAsignaciones.stream()
                        .filter(a -> a.getEstado().equals(estado))
                        .collect(Collectors.toList());
            }

            // Aplicar paginación manual
            int pageNumber = (page != null && page >= 0) ? page : 0;
            int pageSize = (size != null && size > 0 && size <= 100) ? size : 20;
            int start = pageNumber * pageSize;
            int end = Math.min(start + pageSize, todasAsignaciones.size());
            
            List<AsignacionCursoDTO> asignacionesPaginated = (start < todasAsignaciones.size()) 
                ? todasAsignaciones.subList(start, end)
                : new ArrayList<>();

            Map<String, Object> response = new HashMap<>();
            response.put("content", asignacionesPaginated);
            response.put("totalElements", todasAsignaciones.size());
            response.put("totalPages", (int) Math.ceil((double) todasAsignaciones.size() / pageSize));
            response.put("currentPage", pageNumber);
            response.put("pageSize", pageSize);
            response.put("hasNext", end < todasAsignaciones.size());
            response.put("hasPrevious", pageNumber > 0);

            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener asignaciones: " + e.getMessage(), "ADM_023"));
        }
    }

    @GetMapping("/asignaciones/{id}")
    public ResponseEntity<ApiResponse<AsignacionCursoDTO>> obtenerAsignacion(@PathVariable Long id) {
        try {
            // Usar método optimizado del servicio que obtiene solo la asignación necesaria con una query
            AsignacionCursoDTO asignacionDTO = asignacionCursoService.obtenerAsignacionPorId(id);
            return ResponseEntity.ok(ApiResponse.success(asignacionDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener asignación: " + e.getMessage(), "ADM_024"));
        }
    }

    @DeleteMapping("/asignaciones/{id}")
    public ResponseEntity<ApiResponse<String>> cancelarAsignacion(@PathVariable Long id) {
        try {
            AsignacionCurso asignacion = asignacionCursoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Asignación no encontrada"));
            asignacion.setEstado(AsignacionCurso.EstadoAsignacion.CANCELADA);
            asignacionCursoRepository.save(asignacion);
            return ResponseEntity.ok(ApiResponse.success("Asignación cancelada exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al cancelar asignación: " + e.getMessage(), "ADM_025"));
        }
    }

    // ========== HORARIOS ==========

    @GetMapping("/horarios")
    public ResponseEntity<ApiResponse<Map<String, Object>>> obtenerHorarios(
            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) Long cursoId,
            @RequestParam(required = false) Long docenteId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        try {
            // Obtener todos los horarios usando el servicio
            List<HorarioDTO> todosHorarios = horarioService.obtenerTodosHorarios(periodoId);

            // Filtrar por curso si se proporciona
            if (cursoId != null) {
                todosHorarios = todosHorarios.stream()
                        .filter(h -> h.getCursoId() != null && h.getCursoId().equals(cursoId))
                        .collect(Collectors.toList());
            }

            // Filtrar por docente si se proporciona (optimizado - usa query en BD)
            if (docenteId != null) {
                // Usar método optimizado del servicio que filtra en la base de datos
                List<AsignacionCursoDTO> asignacionesDocente = asignacionCursoService.obtenerAsignaciones(periodoId, null, docenteId);
                
                // Filtrar solo asignaciones activas
                List<Long> cursoIds = asignacionesDocente.stream()
                        .filter(a -> "ACTIVA".equals(a.getEstado()))
                        .map(AsignacionCursoDTO::getCursoId)
                        .collect(Collectors.toList());

                // Filtrar horarios por cursos asignados al docente
                todosHorarios = todosHorarios.stream()
                        .filter(h -> h.getCursoId() != null && cursoIds.contains(h.getCursoId()))
                        .collect(Collectors.toList());
            }

            // Aplicar paginación manual
            int pageNumber = (page != null && page >= 0) ? page : 0;
            int pageSize = (size != null && size > 0 && size <= 100) ? size : 20;
            int start = pageNumber * pageSize;
            int end = Math.min(start + pageSize, todosHorarios.size());
            
            List<HorarioDTO> horariosPaginated = (start < todosHorarios.size()) 
                ? todosHorarios.subList(start, end)
                : new ArrayList<>();

            Map<String, Object> response = new HashMap<>();
            response.put("content", horariosPaginated);
            response.put("totalElements", todosHorarios.size());
            response.put("totalPages", (int) Math.ceil((double) todosHorarios.size() / pageSize));
            response.put("currentPage", pageNumber);
            response.put("pageSize", pageSize);
            response.put("hasNext", end < todosHorarios.size());
            response.put("hasPrevious", pageNumber > 0);

            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener horarios: " + e.getMessage(), "ADM_026"));
        }
    }

    @GetMapping("/horarios/conflictos")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> obtenerConflictosHorarios(
            @RequestParam(required = false) Long periodoId) {
        try {
            // Usar el método optimizado del servicio que ya existe
            List<ConflictoHorarioDTO> conflictosDTO = horarioService.detectarConflictos(periodoId);
            
            // Convertir a Map para mantener compatibilidad
            List<Map<String, Object>> conflictos = conflictosDTO.stream()
                    .map(c -> {
                        Map<String, Object> conflicto = new HashMap<>();
                        conflicto.put("tipo", c.getTipoConflicto());
                        conflicto.put("descripcion", c.getDescripcion());
                        conflicto.put("docenteId", c.getDocenteId());
                        conflicto.put("docenteNombre", c.getDocenteNombre());
                        if (c.getHorariosEnConflicto() != null && !c.getHorariosEnConflicto().isEmpty()) {
                            conflicto.put("horario1Id", c.getHorariosEnConflicto().get(0).getId());
                            if (c.getHorariosEnConflicto().size() > 1) {
                                conflicto.put("horario2Id", c.getHorariosEnConflicto().get(1).getId());
                            }
                        }
                        return conflicto;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(conflictos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener conflictos: " + e.getMessage(), "ADM_027"));
        }
    }

    @DeleteMapping("/horarios/{id}")
    public ResponseEntity<ApiResponse<String>> eliminarHorario(@PathVariable Long id) {
        try {
            Horario horario = horarioRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Horario no encontrado"));
            horarioRepository.delete(horario);
            return ResponseEntity.ok(ApiResponse.success("Horario eliminado exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al eliminar horario: " + e.getMessage(), "ADM_028"));
        }
    }

    // ========== PAGOS ==========

    @GetMapping("/pagos")
    public ResponseEntity<ApiResponse<List<PagoDTO>>> obtenerPagos(
            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) Long docenteId,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio) {
        try {
            // Optimizado: Usar método que incluye todos los filtros incluyendo docenteId
            List<PagoDTO> pagosDTO = pagoService.obtenerPagosConFiltrosCompletos(periodoId, docenteId, mes, anio, estado);

            return ResponseEntity.ok(ApiResponse.success(pagosDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener pagos: " + e.getMessage(), "ADM_029"));
        }
    }

    @GetMapping("/pagos/{id}")
    public ResponseEntity<ApiResponse<PagoDTO>> obtenerPagoDetallado(@PathVariable Long id) {
        try {
            PagoDTO pago = pagoService.obtenerPagoPorId(id);
            return ResponseEntity.ok(ApiResponse.success(pago));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener pago: " + e.getMessage(), "ADM_030"));
        }
    }

    @GetMapping("/pagos/estadisticas")
    public ResponseEntity<ApiResponse<Map<String, Object>>> obtenerEstadisticasPagos(
            @RequestParam(required = false) Long periodoId) {
        try {
            // Usar método público del servicio
            Map<String, Object> estadisticas = pagoService.obtenerEstadisticasPagos(periodoId);
            return ResponseEntity.ok(ApiResponse.success(estadisticas));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener estadísticas de pagos: " + e.getMessage(), "ADM_031"));
        }
    }

    // ========== CICLOS ==========

    @GetMapping("/ciclos")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> obtenerCiclos(
            @RequestParam(required = false) Long carreraId) {
        try {
            List<Ciclo> ciclos;
            if (carreraId != null) {
                ciclos = cicloRepository.findByCarreraId(carreraId);
            } else {
                ciclos = cicloRepository.findAll();
            }

            List<Map<String, Object>> ciclosDTO = ciclos.stream().map(ciclo -> {
                Map<String, Object> dto = new HashMap<>();
                dto.put("id", ciclo.getId());
                dto.put("numero", ciclo.getNumero());
                dto.put("descripcion", ciclo.getDescripcion());
                dto.put("carreraId", ciclo.getCarrera().getId());
                dto.put("carreraNombre", ciclo.getCarrera().getNombre());
                dto.put("fechaCreacion", ciclo.getFechaCreacion());
                return dto;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(ciclosDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener ciclos: " + e.getMessage(), "ADM_032"));
        }
    }

    @GetMapping("/ciclos/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> obtenerCiclo(@PathVariable Long id) {
        try {
            Ciclo ciclo = cicloRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Ciclo no encontrado"));

            Map<String, Object> dto = new HashMap<>();
            dto.put("id", ciclo.getId());
            dto.put("numero", ciclo.getNumero());
            dto.put("descripcion", ciclo.getDescripcion());
            dto.put("carreraId", ciclo.getCarrera().getId());
            dto.put("carreraNombre", ciclo.getCarrera().getNombre());
            dto.put("fechaCreacion", ciclo.getFechaCreacion());

            return ResponseEntity.ok(ApiResponse.success(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener ciclo: " + e.getMessage(), "ADM_033"));
        }
    }

    @PutMapping("/ciclos/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> actualizarCiclo(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            Ciclo ciclo = cicloRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Ciclo no encontrado"));

            if (request.containsKey("descripcion")) {
                ciclo.setDescripcion((String) request.get("descripcion"));
            }

            ciclo = cicloRepository.save(ciclo);

            Map<String, Object> dto = new HashMap<>();
            dto.put("id", ciclo.getId());
            dto.put("numero", ciclo.getNumero());
            dto.put("descripcion", ciclo.getDescripcion());
            dto.put("carreraId", ciclo.getCarrera().getId());
            dto.put("carreraNombre", ciclo.getCarrera().getNombre());

            return ResponseEntity.ok(ApiResponse.success(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar ciclo: " + e.getMessage(), "ADM_034"));
        }
    }

    @DeleteMapping("/ciclos/{id}")
    public ResponseEntity<ApiResponse<String>> eliminarCiclo(@PathVariable Long id) {
        try {
            Ciclo ciclo = cicloRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Ciclo no encontrado"));

            // Verificar si tiene cursos asociados
            if (ciclo.getCursos() != null && !ciclo.getCursos().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("No se puede eliminar el ciclo porque tiene cursos asociados", "ADM_035"));
            }

            cicloRepository.delete(ciclo);
            return ResponseEntity.ok(ApiResponse.success("Ciclo eliminado exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al eliminar ciclo: " + e.getMessage(), "ADM_036"));
        }
    }

    // ========== ASISTENCIAS ==========

    @GetMapping("/asistencias")
    public ResponseEntity<ApiResponse<List<AsistenciaDTO>>> obtenerAsistencias(
            @RequestParam(required = false) Long docenteId,
            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) String estado) {
        try {
            LocalDate fechaInicioDate = fechaInicio != null ? LocalDate.parse(fechaInicio) : null;
            LocalDate fechaFinDate = fechaFin != null ? LocalDate.parse(fechaFin) : null;

            List<AsistenciaDTO> asistencias;
            if (docenteId != null) {
                asistencias = asistenciaService.obtenerAsistenciasDocente(docenteId, fechaInicioDate, fechaFinDate);
            } else {
                // Obtener todas las asistencias
                List<Asistencia> todasAsistencias = asistenciaRepository.findAll();
                asistencias = todasAsistencias.stream()
                        .map(a -> {
                            AsistenciaDTO dto = new AsistenciaDTO();
                            dto.setId(a.getId());
                            dto.setDocenteId(a.getDocente().getId());
                            dto.setDocenteNombre(a.getDocente().getNombreCompleto());
                            dto.setCursoId(a.getCurso().getId());
                            dto.setCursoNombre(a.getCurso().getNombre());
                            dto.setHorarioId(a.getHorario().getId());
                            dto.setFecha(a.getFecha());
                            dto.setHoraEntrada(a.getHoraEntrada());
                            dto.setHoraSalida(a.getHoraSalida());
                            dto.setEstado(a.getEstado().name());
                            dto.setMinutosRetraso(a.getMinutosRetraso());
                            dto.setObservaciones(a.getObservaciones());
                            return dto;
                        })
                        .collect(Collectors.toList());
            }

            // Filtrar por estado si se proporciona
            if (estado != null && !estado.isEmpty()) {
                asistencias = asistencias.stream()
                        .filter(a -> a.getEstado().equals(estado))
                        .collect(Collectors.toList());
            }

            // Filtrar por rango de fechas si se proporciona y no hay docenteId
            if (docenteId == null && fechaInicioDate != null && fechaFinDate != null) {
                asistencias = asistencias.stream()
                        .filter(a -> !a.getFecha().isBefore(fechaInicioDate) && !a.getFecha().isAfter(fechaFinDate))
                        .collect(Collectors.toList());
            }

            return ResponseEntity.ok(ApiResponse.success(asistencias));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener asistencias: " + e.getMessage(), "ADM_037"));
        }
    }

    @PutMapping("/asistencias/{id}/ajustar")
    public ResponseEntity<ApiResponse<AsistenciaDTO>> ajustarAsistencia(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarAsistenciaRequest request) {
        try {
            AsistenciaDTO asistencia = asistenciaService.validarAsistencia(id, request);
            return ResponseEntity.ok(ApiResponse.success(asistencia));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al ajustar asistencia: " + e.getMessage(), "ADM_038"));
        }
    }

    // ========== TRÁMITES ==========

    @GetMapping("/tramites")
    public ResponseEntity<ApiResponse<List<TramiteDTO>>> obtenerTramites(
            @RequestParam(required = false) Long docenteId,
            @RequestParam(required = false) String estado) {
        try {
            List<TramiteDTO> tramites;
            if (docenteId != null) {
                tramites = tramiteService.obtenerTramitesDocente(docenteId);
            } else {
                // Usar método público que obtiene todos los trámites
                tramites = tramiteService.obtenerTramitesRRHH();
            }

            // Filtrar por estado si se proporciona
            if (estado != null && !estado.isEmpty()) {
                tramites = tramites.stream()
                        .filter(t -> t.getEstado().equals(estado))
                        .collect(Collectors.toList());
            }

            return ResponseEntity.ok(ApiResponse.success(tramites));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener trámites: " + e.getMessage(), "ADM_039"));
        }
    }

    @GetMapping("/tramites/{id}")
    public ResponseEntity<ApiResponse<TramiteDTO>> obtenerTramite(@PathVariable Long id) {
        try {
            Tramite tramite = tramiteRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Trámite no encontrado"));
            // Usar el método público del servicio
            TramiteDTO tramiteDTO = tramiteService.obtenerTramitePorIdParaRRHH(id);
            return ResponseEntity.ok(ApiResponse.success(tramiteDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener trámite: " + e.getMessage(), "ADM_040"));
        }
    }

    @PutMapping("/tramites/{id}/cambiar-estado")
    public ResponseEntity<ApiResponse<TramiteDTO>> cambiarEstadoTramite(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            Tramite tramite = tramiteRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Trámite no encontrado"));

            String nuevoEstado = request.get("estado");
            if (nuevoEstado != null) {
                tramite.setEstado(Tramite.EstadoTramite.valueOf(nuevoEstado));
                if (Tramite.EstadoTramite.valueOf(nuevoEstado) == Tramite.EstadoTramite.RESUELTO) {
                    tramite.setFechaRespuesta(LocalDateTime.now());
                }
                tramite = tramiteRepository.save(tramite);
            }

            TramiteDTO tramiteDTO = tramiteService.obtenerTramitePorIdParaRRHH(tramite.getId());
            return ResponseEntity.ok(ApiResponse.success(tramiteDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al cambiar estado del trámite: " + e.getMessage(), "ADM_041"));
        }
    }

    // ========== PERMISOS ==========

    @GetMapping("/permisos")
    public ResponseEntity<ApiResponse<List<PermisoDTO>>> obtenerPermisos(
            @RequestParam(required = false) Long docenteId,
            @RequestParam(required = false) String estado) {
        try {
            List<PermisoDTO> permisos;
            if (docenteId != null) {
                Docente docente = docenteRepository.findById(docenteId)
                        .orElseThrow(() -> new RuntimeException("Docente no encontrado"));
                // Obtener permisos del docente desde el repositorio y convertir
                List<Permiso> permisosEntidades = permisoRepository.findByDocente(docente);
                permisos = permisosEntidades.stream().map(p -> {
                    PermisoDTO dto = new PermisoDTO();
                    dto.setId(p.getId());
                    dto.setDocenteId(p.getDocente().getId());
                    dto.setDocenteNombre(p.getDocente().getNombreCompleto());
                    dto.setFechaInicio(p.getFechaInicio());
                    dto.setFechaFin(p.getFechaFin());
                    dto.setEstado(p.getEstado().name());
                    dto.setMotivo(p.getMotivo());
                    dto.setDetalles(p.getDetalles());
                    dto.setArchivoAdjunto(p.getArchivoAdjunto());
                    dto.setFechaSolicitud(p.getFechaSolicitud());
                    if (p.getRevisadoPor() != null) {
                        dto.setRevisadoPorId(p.getRevisadoPor().getId());
                        dto.setRevisadoPorNombre(p.getRevisadoPor().getEmail());
                    }
                    dto.setFechaRevision(p.getFechaRevision());
                    dto.setObservaciones(p.getObservaciones());
                    return dto;
                }).collect(Collectors.toList());
            } else {
                // Obtener todos los permisos desde el repositorio y convertir manualmente
                List<Permiso> permisosEntidades = permisoRepository.findAll();
                permisos = permisosEntidades.stream().map(p -> {
                    PermisoDTO dto = new PermisoDTO();
                    dto.setId(p.getId());
                    dto.setDocenteId(p.getDocente().getId());
                    dto.setDocenteNombre(p.getDocente().getNombreCompleto());
                    dto.setFechaInicio(p.getFechaInicio());
                    dto.setFechaFin(p.getFechaFin());
                    dto.setEstado(p.getEstado().name());
                    dto.setMotivo(p.getMotivo());
                    dto.setDetalles(p.getDetalles());
                    dto.setArchivoAdjunto(p.getArchivoAdjunto());
                    dto.setFechaSolicitud(p.getFechaSolicitud());
                    if (p.getRevisadoPor() != null) {
                        dto.setRevisadoPorId(p.getRevisadoPor().getId());
                        dto.setRevisadoPorNombre(p.getRevisadoPor().getEmail());
                    }
                    dto.setFechaRevision(p.getFechaRevision());
                    dto.setObservaciones(p.getObservaciones());
                    return dto;
                }).collect(Collectors.toList());
            }

            // Filtrar por estado si se proporciona
            if (estado != null && !estado.isEmpty()) {
                permisos = permisos.stream()
                        .filter(p -> p.getEstado().equals(estado))
                        .collect(Collectors.toList());
            }

            return ResponseEntity.ok(ApiResponse.success(permisos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener permisos: " + e.getMessage(), "ADM_042"));
        }
    }

    @GetMapping("/permisos/{id}")
    public ResponseEntity<ApiResponse<PermisoDTO>> obtenerPermiso(@PathVariable Long id) {
        try {
            Permiso permiso = permisoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Permiso no encontrado"));
            // Convertir manualmente
            PermisoDTO dto = new PermisoDTO();
            dto.setId(permiso.getId());
            dto.setDocenteId(permiso.getDocente().getId());
            dto.setDocenteNombre(permiso.getDocente().getNombreCompleto());
            dto.setFechaInicio(permiso.getFechaInicio());
            dto.setFechaFin(permiso.getFechaFin());
            // Permiso no tiene tipoPermiso
            dto.setEstado(permiso.getEstado().name());
            dto.setMotivo(permiso.getMotivo());
            return ResponseEntity.ok(ApiResponse.success(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener permiso: " + e.getMessage(), "ADM_043"));
        }
    }

    @PutMapping("/permisos/{id}/cambiar-estado")
    public ResponseEntity<ApiResponse<PermisoDTO>> cambiarEstadoPermiso(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            Permiso permiso = permisoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Permiso no encontrado"));

            String nuevoEstado = request.get("estado");
            if (nuevoEstado != null) {
                permiso.setEstado(Permiso.EstadoPermiso.valueOf(nuevoEstado));
                permiso = permisoRepository.save(permiso);
            }

            PermisoDTO dto = new PermisoDTO();
            dto.setId(permiso.getId());
            dto.setDocenteId(permiso.getDocente().getId());
            dto.setDocenteNombre(permiso.getDocente().getNombreCompleto());
            dto.setFechaInicio(permiso.getFechaInicio());
            dto.setFechaFin(permiso.getFechaFin());
            // Permiso no tiene tipoPermiso
            dto.setEstado(permiso.getEstado().name());
            dto.setMotivo(permiso.getMotivo());
            return ResponseEntity.ok(ApiResponse.success(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al cambiar estado del permiso: " + e.getMessage(), "ADM_044"));
        }
    }

    // ========== DOCUMENTOS ==========

    @GetMapping("/documentos")
    public ResponseEntity<ApiResponse<List<DocumentoDTO>>> obtenerDocumentos(
            @RequestParam(required = false) Long remitenteId,
            @RequestParam(required = false) String estado) {
        try {
            List<DocumentoDTO> documentos;
            if (remitenteId != null) {
                documentos = documentoService.obtenerDocumentosPorRemitente(remitenteId);
            } else {
                // Obtener todos los documentos desde el repositorio y convertir manualmente
                List<Documento> documentosEntidades = documentoRepository.findAll();
                documentos = documentosEntidades.stream().map(d -> {
                    DocumentoDTO dto = new DocumentoDTO();
                    dto.setId(d.getId());
                    dto.setTitulo(d.getTitulo());
                    dto.setDescripcion(d.getDescripcion());
                    dto.setTipoDocumento(d.getTipoDocumento().name());
                    dto.setFechaEnvio(d.getFechaEnvio().toLocalDate());
                    dto.setFechaLimite(d.getFechaLimite());
                    dto.setEstado(d.getEstado().name());
                    dto.setHashSHA256(d.getHashSHA256());
                    dto.setVersion(d.getVersion());
                    dto.setArchivoUrl(d.getArchivoUrl());
                    dto.setRequiereFirma(d.getRequiereFirma() != null ? d.getRequiereFirma() : true);
                    return dto;
                }).collect(Collectors.toList());
            }

            // Filtrar por estado si se proporciona
            if (estado != null && !estado.isEmpty()) {
                documentos = documentos.stream()
                        .filter(d -> d.getEstado().equals(estado))
                        .collect(Collectors.toList());
            }

            return ResponseEntity.ok(ApiResponse.success(documentos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener documentos: " + e.getMessage(), "ADM_045"));
        }
    }

    @GetMapping("/documentos/{id}")
    public ResponseEntity<ApiResponse<DocumentoDTO>> obtenerDocumento(@PathVariable Long id) {
        try {
            // Obtener documento y convertir manualmente
            Documento documentoEntidad = documentoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Documento no encontrado"));
            DocumentoDTO documentoDTO = new DocumentoDTO();
            documentoDTO.setId(documentoEntidad.getId());
            documentoDTO.setTitulo(documentoEntidad.getTitulo());
            documentoDTO.setDescripcion(documentoEntidad.getDescripcion());
            documentoDTO.setTipoDocumento(documentoEntidad.getTipoDocumento().name());
            documentoDTO.setFechaEnvio(documentoEntidad.getFechaEnvio().toLocalDate());
            documentoDTO.setFechaLimite(documentoEntidad.getFechaLimite());
            documentoDTO.setEstado(documentoEntidad.getEstado().name());
            documentoDTO.setHashSHA256(documentoEntidad.getHashSHA256());
            documentoDTO.setVersion(documentoEntidad.getVersion());
            documentoDTO.setArchivoUrl(documentoEntidad.getArchivoUrl());
            documentoDTO.setRequiereFirma(documentoEntidad.getRequiereFirma() != null ? documentoEntidad.getRequiereFirma() : true);
            return ResponseEntity.ok(ApiResponse.success(documentoDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener documento: " + e.getMessage(), "ADM_046"));
        }
    }

    // ========== RESPALDOS ==========

    @PostMapping("/respaldos/crear")
    public ResponseEntity<ApiResponse<Map<String, Object>>> crearRespaldo(
            @RequestParam(required = false) String nombre) {
        try {
            // Obtener configuración de base de datos desde properties o variables de entorno
            String dbUrl = datasourceUrl != null ? datasourceUrl : 
                System.getenv("SPRING_DATASOURCE_URL");
            if (dbUrl == null || dbUrl.isEmpty()) {
                dbUrl = "jdbc:postgresql://localhost:5432/escuela_pontificia";
            }
            
            // Extraer información de conexión
            String dbName = extraerNombreBaseDatos(dbUrl);
            String dbHost = extraerHostBaseDatos(dbUrl);
            String dbPort = extraerPuertoBaseDatos(dbUrl);
            
            String dbUser = datasourceUsername != null ? datasourceUsername :
                System.getenv("SPRING_DATASOURCE_USERNAME");
            if (dbUser == null || dbUser.isEmpty()) {
                dbUser = "postgres";
            }
            
            String dbPassword = datasourcePassword != null ? datasourcePassword :
                System.getenv("SPRING_DATASOURCE_PASSWORD");
            if (dbPassword == null || dbPassword.isEmpty()) {
                dbPassword = "root";
            }
            
            // Directorio de respaldos
            String respaldosDir = "uploads/respaldos/";
            java.io.File respaldosFolder = new java.io.File(respaldosDir);
            if (!respaldosFolder.exists()) {
                respaldosFolder.mkdirs();
            }
            
            // Generar nombre de archivo
            String timestamp = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String nombreArchivo = (nombre != null && !nombre.isEmpty()) 
                ? nombre + "_" + timestamp + ".sql"
                : "respaldo_" + timestamp + ".sql";
            String rutaCompleta = respaldosDir + nombreArchivo;
            
            // Comando pg_dump
            String comandoPgDump = String.format(
                "pg_dump -h %s -p %s -U %s -F p -f %s %s",
                dbHost, dbPort, dbUser, rutaCompleta, dbName
            );
            
            // Intentar ejecutar pg_dump (requiere que pg_dump esté instalado y en PATH)
            // Si falla, usar respaldo alternativo
            boolean pgDumpExitoso = false;
            try {
                String os = System.getProperty("os.name").toLowerCase();
                ProcessBuilder processBuilder = new ProcessBuilder();
                
                if (os.contains("win")) {
                    // Windows: usar cmd /c
                    processBuilder.command("cmd", "/c", 
                        String.format("set PGPASSWORD=%s && pg_dump -h %s -p %s -U %s -F p -f %s %s",
                            dbPassword, dbHost, dbPort, dbUser, rutaCompleta, dbName));
                } else {
                    // Linux/Mac: usar sh -c
                    processBuilder.command("sh", "-c", 
                        String.format("PGPASSWORD=%s pg_dump -h %s -p %s -U %s -F p -f %s %s",
                            dbPassword, dbHost, dbPort, dbUser, rutaCompleta, dbName));
                }
                
                processBuilder.directory(new java.io.File("."));
                Process process = processBuilder.start();
                
                int exitCode = process.waitFor();
                pgDumpExitoso = (exitCode == 0);
                
                // Leer errores del proceso si hay
                java.io.InputStream errorStream = process.getErrorStream();
                byte[] errorBytes = errorStream.readAllBytes();
                if (errorBytes.length > 0) {
                    String errorMsg = new String(errorBytes);
                    logger.error("Error en pg_dump: {}", errorMsg);
                }
            } catch (Exception e) {
                logger.error("Error al ejecutar pg_dump: {}", e.getMessage(), e);
                pgDumpExitoso = false;
            }
            
            if (!pgDumpExitoso) {
                // Si falla pg_dump, crear respaldo alternativo exportando datos críticos
                return crearRespaldoAlternativo(nombre, respaldosDir, timestamp);
            }
            
            java.io.File archivoRespaldo = new java.io.File(rutaCompleta);
            if (!archivoRespaldo.exists() || archivoRespaldo.length() == 0) {
                return crearRespaldoAlternativo(nombre, respaldosDir, timestamp);
            }
            
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("nombre", nombreArchivo);
            respuesta.put("ruta", rutaCompleta);
            respuesta.put("tamaño", archivoRespaldo.length());
            respuesta.put("fechaCreacion", LocalDateTime.now());
            respuesta.put("tipo", "COMPLETO");
            
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear respaldo: " + e.getMessage(), "ADM_047"));
        }
    }
    
    private ResponseEntity<ApiResponse<Map<String, Object>>> crearRespaldoAlternativo(
            String nombre, String respaldosDir, String timestamp) {
        try {
            // Respaldo alternativo: exportar datos críticos a JSON
            Map<String, Object> datosRespaldo = new HashMap<>();
            
            // Exportar configuraciones críticas
            List<ConfiguracionSistema> configuraciones = configuracionSistemaRepository.findAll();
            datosRespaldo.put("configuraciones", configuraciones);
            
            // Exportar estadísticas
            datosRespaldo.put("totalUsuarios", usuarioRepository.count());
            datosRespaldo.put("totalDocentes", docenteRepository.count());
            datosRespaldo.put("totalPeriodos", periodoRepository.count());
            datosRespaldo.put("totalCarreras", carreraRepository.count());
            datosRespaldo.put("totalCursos", cursoRepository.count());
            datosRespaldo.put("fechaRespaldo", LocalDateTime.now());
            
            // Guardar como JSON
            String nombreArchivo = (nombre != null && !nombre.isEmpty()) 
                ? nombre + "_" + timestamp + ".json"
                : "respaldo_metadata_" + timestamp + ".json";
            String rutaCompleta = respaldosDir + nombreArchivo;
            
            objectMapper.writeValue(new java.io.File(rutaCompleta), datosRespaldo);
            
            java.io.File archivoRespaldo = new java.io.File(rutaCompleta);
            
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("nombre", nombreArchivo);
            respuesta.put("ruta", rutaCompleta);
            respuesta.put("tamaño", archivoRespaldo.length());
            respuesta.put("fechaCreacion", LocalDateTime.now());
            respuesta.put("tipo", "METADATA");
            respuesta.put("advertencia", "Respaldado parcial: solo metadatos. Para respaldo completo, instale pg_dump.");
            
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear respaldo alternativo: " + e.getMessage(), "ADM_048"));
        }
    }
    
    private String extraerNombreBaseDatos(String url) {
        // jdbc:postgresql://localhost:5432/escuela_pontificia
        String[] partes = url.split("/");
        if (partes.length > 0) {
            String dbPart = partes[partes.length - 1];
            if (dbPart.contains("?")) {
                dbPart = dbPart.split("\\?")[0];
            }
            return dbPart;
        }
        return "escuela_pontificia";
    }
    
    private String extraerHostBaseDatos(String url) {
        // jdbc:postgresql://localhost:5432/escuela_pontificia
        try {
            String[] partes = url.split("//");
            if (partes.length > 1) {
                String hostPort = partes[1].split("/")[0];
                if (hostPort.contains(":")) {
                    return hostPort.split(":")[0];
                }
                return hostPort;
            }
        } catch (Exception e) {
            // Ignorar
        }
        return "localhost";
    }
    
    private String extraerPuertoBaseDatos(String url) {
        // jdbc:postgresql://localhost:5432/escuela_pontificia
        try {
            String[] partes = url.split("//");
            if (partes.length > 1) {
                String hostPort = partes[1].split("/")[0];
                if (hostPort.contains(":")) {
                    return hostPort.split(":")[1];
                }
            }
        } catch (Exception e) {
            // Ignorar
        }
        return "5432";
    }
    
    @GetMapping("/respaldos")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> listarRespaldos() {
        try {
            String respaldosDir = "uploads/respaldos/";
            java.io.File respaldosFolder = new java.io.File(respaldosDir);
            
            if (!respaldosFolder.exists() || !respaldosFolder.isDirectory()) {
                return ResponseEntity.ok(ApiResponse.success(new ArrayList<>()));
            }
            
            java.io.File[] archivos = respaldosFolder.listFiles((dir, name) -> 
                name.endsWith(".sql") || name.endsWith(".json"));
            
            if (archivos == null) {
                return ResponseEntity.ok(ApiResponse.success(new ArrayList<>()));
            }
            
            List<Map<String, Object>> respaldos = new ArrayList<>();
            for (java.io.File archivo : archivos) {
                Map<String, Object> respaldo = new HashMap<>();
                respaldo.put("nombre", archivo.getName());
                respaldo.put("tamaño", archivo.length());
                respaldo.put("fechaCreacion", new java.util.Date(archivo.lastModified()));
                respaldo.put("tipo", archivo.getName().endsWith(".sql") ? "COMPLETO" : "METADATA");
                respaldos.add(respaldo);
            }
            
            // Ordenar por fecha de creación descendente
            respaldos.sort((a, b) -> {
                java.util.Date fechaA = (java.util.Date) a.get("fechaCreacion");
                java.util.Date fechaB = (java.util.Date) b.get("fechaCreacion");
                return fechaB.compareTo(fechaA);
            });
            
            return ResponseEntity.ok(ApiResponse.success(respaldos));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al listar respaldos: " + e.getMessage(), "ADM_049"));
        }
    }
    
    @GetMapping("/respaldos/{nombre}/descargar")
    public ResponseEntity<Resource> descargarRespaldo(@PathVariable String nombre) {
        try {
            String respaldosDir = "uploads/respaldos/";
            String rutaCompleta = respaldosDir + nombre;
            
            Path archivoPath = Paths.get(rutaCompleta);
            Resource resource = new UrlResource(archivoPath.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.badRequest().body(null);
            }
            
            String contentType = nombre.endsWith(".sql") 
                ? "application/sql" 
                : "application/json";
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @DeleteMapping("/respaldos/{nombre}")
    public ResponseEntity<ApiResponse<String>> eliminarRespaldo(@PathVariable String nombre) {
        try {
            String respaldosDir = "uploads/respaldos/";
            String rutaCompleta = respaldosDir + nombre;
            
            java.io.File archivo = new java.io.File(rutaCompleta);
            if (!archivo.exists()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Respaldo no encontrado", "ADM_050"));
            }
            
            if (archivo.delete()) {
                return ResponseEntity.ok(ApiResponse.success("Respaldo eliminado exitosamente"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("No se pudo eliminar el respaldo", "ADM_051"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al eliminar respaldo: " + e.getMessage(), "ADM_052"));
        }
    }
}

