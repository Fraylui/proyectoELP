package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.dto.HorarioDTO;
import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import edu.pontificia.gestacademica.dto.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class HorarioService {

    @Autowired
    private HorarioRepository horarioRepository;

    @Autowired
    private AsignacionCursoRepository asignacionCursoRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private AulaRepository aulaRepository;

    @Autowired
    private PeriodoRepository periodoRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    public List<HorarioDTO> obtenerHorariosDocenteAutenticado(Long periodoId) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }

        Docente docente = usuario.getDocente();

        // Obtener asignaciones activas del docente
        List<AsignacionCurso> asignaciones;
        if (periodoId != null) {
            asignaciones = asignacionCursoRepository.findByDocenteAndPeriodoId(docente, periodoId);
        } else {
            asignaciones = asignacionCursoRepository.findByDocenteAndEstado(
                    docente, AsignacionCurso.EstadoAsignacion.ACTIVA);
        }

        // Filtrar solo asignaciones activas
        asignaciones = asignaciones.stream()
                .filter(a -> a.getEstado() == AsignacionCurso.EstadoAsignacion.ACTIVA)
                .collect(Collectors.toList());

        // Obtener todos los horarios de los cursos asignados en el periodo correcto
        List<Horario> horarios = asignaciones.stream()
                .flatMap(asignacion -> {
                    // Obtener horarios del curso en el periodo de la asignación
                    Long periodoAsignacion = asignacion.getPeriodo().getId();
                    List<Horario> horariosCurso = horarioRepository.findByCursoIdAndPeriodoId(
                            asignacion.getCurso().getId(), 
                            periodoAsignacion
                    );
                    return horariosCurso.stream();
                })
                .distinct() // Evitar duplicados
                .collect(Collectors.toList());

        // Si hay periodoId específico, filtrar también por ese periodo
        if (periodoId != null) {
            horarios = horarios.stream()
                    .filter(h -> h.getPeriodo() != null && h.getPeriodo().getId().equals(periodoId))
                    .collect(Collectors.toList());
        }

        return horarios.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<HorarioDTO> obtenerHorariosPorDia(DayOfWeek diaSemana, Long periodoId) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }

        Docente docente = usuario.getDocente();

        // Obtener asignaciones activas del docente (sin filtrar por periodo si periodoId es null)
        List<AsignacionCurso> asignaciones;
        if (periodoId != null) {
            asignaciones = asignacionCursoRepository.findByDocenteAndPeriodoId(docente, periodoId);
        } else {
            // Obtener todas las asignaciones activas del docente en cualquier periodo activo
            asignaciones = asignacionCursoRepository.findByDocenteAndEstado(
                    docente, AsignacionCurso.EstadoAsignacion.ACTIVA);
        }

        // Filtrar solo asignaciones activas
        asignaciones = asignaciones.stream()
                .filter(a -> a.getEstado() == AsignacionCurso.EstadoAsignacion.ACTIVA)
                .collect(Collectors.toList());

        if (asignaciones.isEmpty()) {
            return new ArrayList<>();
        }

        // Obtener todos los horarios de los cursos asignados que coincidan con el día y periodo
        List<Horario> horarios = asignaciones.stream()
                .flatMap(asignacion -> {
                    // Obtener horarios del curso en el periodo de la asignación
                    Long periodoAsignacion = asignacion.getPeriodo().getId();
                    List<Horario> horariosCurso = horarioRepository.findByCursoIdAndPeriodoId(
                            asignacion.getCurso().getId(), 
                            periodoAsignacion
                    );
                    return horariosCurso.stream()
                            .filter(h -> h.getDiaSemana() == diaSemana);
                })
                .distinct() // Evitar duplicados
                .collect(Collectors.toList());

        // Si hay periodoId específico, filtrar también por ese periodo
        if (periodoId != null) {
            horarios = horarios.stream()
                    .filter(h -> h.getPeriodo() != null && h.getPeriodo().getId().equals(periodoId))
                    .collect(Collectors.toList());
        }

        return horarios.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public HorarioDTO convertirADTO(Horario horario) {
        HorarioDTO dto = new HorarioDTO();
        dto.setId(horario.getId());
        
        if (horario.getCurso() != null) {
            dto.setCursoId(horario.getCurso().getId());
            dto.setCursoNombre(horario.getCurso().getNombre());
            dto.setCursoCodigo(horario.getCurso().getCodigo());
            
            if (horario.getCurso().getCarrera() != null) {
                dto.setCarreraNombre(horario.getCurso().getCarrera().getNombre());
            }
            
            if (horario.getCurso().getCiclo() != null) {
                dto.setCiclo(horario.getCurso().getCiclo().getNumero());
            }
        }
        
        if (horario.getDiaSemana() != null) {
            dto.setDiaSemana(horario.getDiaSemana().name());
            dto.setDiaSemanaNombre(obtenerNombreDia(horario.getDiaSemana()));
        }
        
        dto.setHoraInicio(horario.getHoraInicio());
        dto.setHoraFin(horario.getHoraFin());
        
        if (horario.getAula() != null) {
            dto.setAulaId(horario.getAula().getId());
            dto.setAulaNombre(horario.getAula().getNombre());
            if (horario.getAula().getCodigo() != null) {
                dto.setAulaCodigo(horario.getAula().getCodigo());
            }
        }
        
        if (horario.getTipoAula() != null) {
            dto.setTipoAula(horario.getTipoAula().name());
        }
        
        if (horario.getPeriodo() != null) {
            dto.setPeriodoId(horario.getPeriodo().getId());
            dto.setPeriodoCodigo(horario.getPeriodo().getCodigo());
        }
        
        return dto;
    }

    private String obtenerNombreDia(DayOfWeek diaSemana) {
        String[] nombres = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
        return nombres[diaSemana.getValue() - 1];
    }

    public List<HorarioDTO> obtenerTodosHorarios(Long periodoId) {
        List<Horario> horarios;
        if (periodoId != null) {
            horarios = horarioRepository.findByPeriodoIdWithRelations(periodoId);
        } else {
            horarios = horarioRepository.findAllWithRelations();
        }
        return horarios.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene horarios con paginación (optimizado - pagina en BD)
     */
    @Transactional(readOnly = true)
    public Page<HorarioDTO> obtenerTodosHorarios(Long periodoId, Pageable pageable) {
        Page<Horario> horariosPage;
        if (periodoId != null) {
            horariosPage = horarioRepository.findByPeriodoIdWithRelations(periodoId, pageable);
        } else {
            horariosPage = horarioRepository.findAllWithRelations(pageable);
        }
        return horariosPage.map(this::convertirADTO);
    }

    public List<HorarioDTO> obtenerHorariosPorCursoYPeriodo(Long cursoId, Long periodoId) {
        List<Horario> horarios = horarioRepository.findByCursoIdAndPeriodoId(cursoId, periodoId);
        return horarios.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public HorarioDTO crearHorario(CrearHorarioRequest request) {
        Curso curso = cursoRepository.findById(request.getCursoId())
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        Periodo periodo = periodoRepository.findById(request.getPeriodoId())
                .orElseThrow(() -> new RuntimeException("Periodo no encontrado"));

        // Validar que la hora de fin sea mayor a la hora de inicio
        if (request.getHoraFin().isBefore(request.getHoraInicio()) || 
            request.getHoraFin().equals(request.getHoraInicio())) {
            throw new RuntimeException("La hora de fin debe ser posterior a la hora de inicio");
        }

        // Verificar conflictos antes de crear
        List<ConflictoHorarioDTO> conflictos = detectarConflictos(request, null);
        if (!conflictos.isEmpty()) {
            throw new RuntimeException("Existen conflictos de horario: " + conflictos.get(0).getDescripcion());
        }

        Horario horario = new Horario();
        horario.setCurso(curso);
        horario.setDiaSemana(DayOfWeek.valueOf(request.getDiaSemana()));
        horario.setHoraInicio(request.getHoraInicio());
        horario.setHoraFin(request.getHoraFin());
        horario.setPeriodo(periodo);
        
        // El aula es opcional en horarios (se asigna en Asignaciones)
        if (request.getAulaId() != null && request.getAulaId() > 0) {
            Aula aula = aulaRepository.findById(request.getAulaId())
                    .orElseThrow(() -> new RuntimeException("Aula no encontrada"));
            horario.setAula(aula);
            horario.setTipoAula(aula.getTipo());
        } else {
            // Si no hay aula, usar tipo por defecto
            horario.setAula(null);
            horario.setTipoAula(Aula.TipoAula.TEORIA);
        }

        horario = horarioRepository.save(horario);

        // Registrar en auditoría
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        if (usuario != null) {
            auditoriaService.registrarAccion(
                    usuario,
                    usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                    Auditoria.TipoAccion.CREAR,
                    "Horario",
                    horario.getId(),
                    null,
                    null,
                    null,
                    true,
                    null
            );
        }

        return convertirADTO(horario);
    }

    @Transactional
    public HorarioDTO actualizarHorario(Long horarioId, ActualizarHorarioRequest request) {
        Horario horario = horarioRepository.findById(horarioId)
                .orElseThrow(() -> new RuntimeException("Horario no encontrado"));

        if (request.getDiaSemana() != null) {
            horario.setDiaSemana(DayOfWeek.valueOf(request.getDiaSemana()));
        }
        if (request.getHoraInicio() != null) {
            horario.setHoraInicio(request.getHoraInicio());
        }
        if (request.getHoraFin() != null) {
            horario.setHoraFin(request.getHoraFin());
        }
        if (request.getAulaId() != null && request.getAulaId() > 0) {
            Aula aula = aulaRepository.findById(request.getAulaId())
                    .orElseThrow(() -> new RuntimeException("Aula no encontrada"));
            horario.setAula(aula);
            horario.setTipoAula(aula.getTipo());
        } else if (request.getAulaId() != null && request.getAulaId() == 0) {
            // Si se envía 0 explícitamente, remover el aula
            horario.setAula(null);
            horario.setTipoAula(Aula.TipoAula.TEORIA);
        }

        // Validar horas
        if (horario.getHoraFin().isBefore(horario.getHoraInicio()) || 
            horario.getHoraFin().equals(horario.getHoraInicio())) {
            throw new RuntimeException("La hora de fin debe ser posterior a la hora de inicio");
        }

        horario = horarioRepository.save(horario);

        // Registrar en auditoría
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        if (usuario != null) {
            auditoriaService.registrarAccion(
                    usuario,
                    usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                    Auditoria.TipoAccion.ACTUALIZAR,
                    "Horario",
                    horarioId,
                    null,
                    null,
                    null,
                    true,
                    null
            );
        }

        return convertirADTO(horario);
    }

    @Transactional
    public void eliminarHorario(Long horarioId) {
        Horario horario = horarioRepository.findById(horarioId)
                .orElseThrow(() -> new RuntimeException("Horario no encontrado"));

        horarioRepository.delete(horario);

        // Registrar en auditoría
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        if (usuario != null) {
            auditoriaService.registrarAccion(
                    usuario,
                    usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                    Auditoria.TipoAccion.ELIMINAR,
                    "Horario",
                    horarioId,
                    null,
                    null,
                    null,
                    true,
                    null
            );
        }
    }

    public List<ConflictoHorarioDTO> detectarConflictos(Long periodoId) {
        // Optimizado: Cargar horarios con relaciones en una sola query
        List<Horario> horarios = periodoId != null 
                ? horarioRepository.findByPeriodoIdWithRelations(periodoId)
                : horarioRepository.findAllWithRelations();

        List<ConflictoHorarioDTO> conflictos = new ArrayList<>();

        // Optimizado: Obtener todas las asignaciones activas del periodo de una vez
        List<AsignacionCurso> todasAsignaciones = periodoId != null
                ? asignacionCursoRepository.findByPeriodoId(periodoId).stream()
                        .filter(a -> a.getEstado() == AsignacionCurso.EstadoAsignacion.ACTIVA)
                        .collect(Collectors.toList())
                : asignacionCursoRepository.findAll().stream()
                        .filter(a -> a.getEstado() == AsignacionCurso.EstadoAsignacion.ACTIVA)
                        .collect(Collectors.toList());

        // Crear mapa de cursoId -> lista de docenteIds (optimizado)
        Map<Long, List<Long>> cursoDocentesMap = new HashMap<>();
        for (AsignacionCurso asignacion : todasAsignaciones) {
            Long cursoId = asignacion.getCurso().getId();
            Long docenteId = asignacion.getDocente().getId();
            cursoDocentesMap.computeIfAbsent(cursoId, k -> new ArrayList<>()).add(docenteId);
        }

        // Agrupar horarios por docente (optimizado - sin queries dentro del loop)
        Map<Long, List<Horario>> horariosPorDocente = new HashMap<>();
        for (Horario horario : horarios) {
            Long cursoId = horario.getCurso().getId();
            List<Long> docenteIds = cursoDocentesMap.get(cursoId);
            if (docenteIds != null) {
                for (Long docenteId : docenteIds) {
                    horariosPorDocente.computeIfAbsent(docenteId, k -> new ArrayList<>()).add(horario);
                }
            }
        }
        
        // Optimizado: Cargar todos los docentes de una vez para evitar N+1 queries
        Set<Long> docenteIdsUnicos = horariosPorDocente.keySet();
        Map<Long, Docente> docentesMap = new HashMap<>();
        if (!docenteIdsUnicos.isEmpty()) {
            List<Docente> docentes = docenteRepository.findAllById(docenteIdsUnicos);
            for (Docente docente : docentes) {
                docentesMap.put(docente.getId(), docente);
            }
        }

        // Detectar conflictos de docentes (mismo docente, mismo día, horarios solapados)
        for (Map.Entry<Long, List<Horario>> entry : horariosPorDocente.entrySet()) {
            Long docenteId = entry.getKey();
            List<Horario> horariosDocente = entry.getValue();
            
            for (int i = 0; i < horariosDocente.size(); i++) {
                for (int j = i + 1; j < horariosDocente.size(); j++) {
                    Horario h1 = horariosDocente.get(i);
                    Horario h2 = horariosDocente.get(j);
                    
                    if (h1.getDiaSemana() == h2.getDiaSemana() && 
                        horariosSolapan(h1.getHoraInicio(), h1.getHoraFin(), 
                                       h2.getHoraInicio(), h2.getHoraFin())) {
                        // Optimizado: Usar docentes ya cargados en memoria
                        Docente docente = docentesMap.get(docenteId);
                        if (docente != null) {
                            ConflictoHorarioDTO conflicto = new ConflictoHorarioDTO();
                            conflicto.setDocenteId(docenteId);
                            conflicto.setDocenteNombre(docente.getNombreCompleto());
                            conflicto.setHorariosEnConflicto(Arrays.asList(
                                    convertirADTO(h1), convertirADTO(h2)));
                            conflicto.setTipoConflicto("DOCENTE");
                            conflicto.setDescripcion("El docente " + docente.getNombreCompleto() + 
                                    " tiene horarios solapados el " + h1.getDiaSemana() + 
                                    " de " + h1.getHoraInicio() + " a " + h1.getHoraFin() + 
                                    " y de " + h2.getHoraInicio() + " a " + h2.getHoraFin());
                            conflictos.add(conflicto);
                        }
                    }
                }
            }
        }

        // Detectar conflictos de aula (mismo aula, mismo día, horarios solapados)
        // Solo verificar conflictos de aula si los horarios tienen aula asignada
        Map<Long, List<Horario>> horariosPorAula = horarios.stream()
                .filter(h -> h.getAula() != null)
                .collect(Collectors.groupingBy(h -> h.getAula().getId()));

        for (Map.Entry<Long, List<Horario>> entry : horariosPorAula.entrySet()) {
            List<Horario> horariosAula = entry.getValue();
            
            for (int i = 0; i < horariosAula.size(); i++) {
                for (int j = i + 1; j < horariosAula.size(); j++) {
                    Horario h1 = horariosAula.get(i);
                    Horario h2 = horariosAula.get(j);
                    
                    if (h1.getAula() != null && h2.getAula() != null &&
                        h1.getDiaSemana() == h2.getDiaSemana() && 
                        horariosSolapan(h1.getHoraInicio(), h1.getHoraFin(), 
                                       h2.getHoraInicio(), h2.getHoraFin())) {
                        ConflictoHorarioDTO conflicto = new ConflictoHorarioDTO();
                        conflicto.setDocenteId(null);
                        conflicto.setDocenteNombre("Aula: " + h1.getAula().getNombre());
                        conflicto.setHorariosEnConflicto(Arrays.asList(
                                convertirADTO(h1), convertirADTO(h2)));
                        conflicto.setTipoConflicto("AULA");
                        conflicto.setDescripcion("El aula " + h1.getAula().getNombre() + 
                                " tiene horarios solapados el " + h1.getDiaSemana() + 
                                " de " + h1.getHoraInicio() + " a " + h1.getHoraFin() + 
                                " y de " + h2.getHoraInicio() + " a " + h2.getHoraFin());
                        conflictos.add(conflicto);
                    }
                }
            }
        }

        return conflictos;
    }

    public List<ConflictoHorarioDTO> detectarConflictos(CrearHorarioRequest request, Long horarioIdExcluir) {
        List<Horario> horarios = horarioRepository.findByPeriodoId(request.getPeriodoId());
        
        if (horarioIdExcluir != null) {
            horarios = horarios.stream()
                    .filter(h -> !h.getId().equals(horarioIdExcluir))
                    .collect(Collectors.toList());
        }

        List<ConflictoHorarioDTO> conflictos = new ArrayList<>();
        DayOfWeek diaSemana = DayOfWeek.valueOf(request.getDiaSemana());

        // Obtener asignaciones del curso nuevo
        List<AsignacionCurso> asignacionesNuevo = asignacionCursoRepository
                .findByCursoIdAndPeriodoId(request.getCursoId(), request.getPeriodoId())
                .stream()
                .filter(asig -> asig.getEstado() == AsignacionCurso.EstadoAsignacion.ACTIVA)
                .collect(Collectors.toList());

        // Verificar conflictos con el nuevo horario
        for (Horario horarioExistente : horarios) {
            // Conflicto de aula (solo si ambos horarios tienen aula asignada)
            if (request.getAulaId() != null && horarioExistente.getAula() != null &&
                horarioExistente.getAula().getId().equals(request.getAulaId()) &&
                horarioExistente.getDiaSemana() == diaSemana &&
                horariosSolapan(request.getHoraInicio(), request.getHoraFin(),
                               horarioExistente.getHoraInicio(), horarioExistente.getHoraFin())) {
                
                ConflictoHorarioDTO conflicto = new ConflictoHorarioDTO();
                conflicto.setTipoConflicto("AULA");
                conflicto.setDescripcion("El aula está ocupada en este horario por el curso: " + 
                        horarioExistente.getCurso().getNombre());
                conflictos.add(conflicto);
            }

            // Verificar si los horarios se solapan (mismo día y horas)
            if (horarioExistente.getDiaSemana() == diaSemana &&
                horariosSolapan(request.getHoraInicio(), request.getHoraFin(),
                               horarioExistente.getHoraInicio(), horarioExistente.getHoraFin())) {
                
                // Conflicto de docente: verificar si el mismo docente está asignado a ambos cursos
                List<AsignacionCurso> asignacionesExistente = asignacionCursoRepository
                        .findByCursoIdAndPeriodoId(horarioExistente.getCurso().getId(), request.getPeriodoId())
                        .stream()
                        .filter(asig -> asig.getEstado() == AsignacionCurso.EstadoAsignacion.ACTIVA)
                        .collect(Collectors.toList());

                // Verificar conflictos de docente entre el nuevo curso y el curso existente
                for (AsignacionCurso asigNuevo : asignacionesNuevo) {
                    for (AsignacionCurso asigExistente : asignacionesExistente) {
                        if (asigNuevo.getDocente().getId().equals(asigExistente.getDocente().getId())) {
                            // Mismo docente en ambos cursos en el mismo horario
                            ConflictoHorarioDTO conflicto = new ConflictoHorarioDTO();
                            conflicto.setDocenteId(asigNuevo.getDocente().getId());
                            conflicto.setDocenteNombre(asigNuevo.getDocente().getNombreCompleto());
                            conflicto.setTipoConflicto("DOCENTE");
                            conflicto.setDescripcion("El docente " + asigNuevo.getDocente().getNombreCompleto() + 
                                    " ya tiene una clase en este horario: " + horarioExistente.getCurso().getNombre());
                            conflictos.add(conflicto);
                            break; // Evitar duplicados
                        }
                    }
                }

                // Si es el mismo curso, también es un conflicto (no se puede tener el mismo curso dos veces en el mismo horario)
                if (request.getCursoId().equals(horarioExistente.getCurso().getId())) {
                    ConflictoHorarioDTO conflicto = new ConflictoHorarioDTO();
                    conflicto.setTipoConflicto("CURSO");
                    conflicto.setDescripcion("El curso " + horarioExistente.getCurso().getNombre() + 
                            " ya tiene un horario en este mismo día y hora");
                    conflictos.add(conflicto);
                }

            }
        }

        return conflictos;
    }

    private boolean horariosSolapan(LocalTime inicio1, LocalTime fin1, 
                                    LocalTime inicio2, LocalTime fin2) {
        return inicio1.isBefore(fin2) && fin1.isAfter(inicio2);
    }
}

