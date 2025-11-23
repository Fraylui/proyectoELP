package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.dto.AsignacionCursoDTO;
import edu.pontificia.gestacademica.dto.CrearAsignacionRequest;
import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AsignacionCursoService {

    @Autowired
    private AsignacionCursoRepository asignacionCursoRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private PeriodoRepository periodoRepository;

    @Autowired
    private AulaRepository aulaRepository;

    @Autowired
    private HorarioRepository horarioRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private NotificacionService notificacionService;

    @Transactional
    public AsignacionCursoDTO asignarCurso(CrearAsignacionRequest request) {
        Docente docente = docenteRepository.findById(request.getDocenteId())
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

        Curso curso = cursoRepository.findById(request.getCursoId())
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        Periodo periodo = periodoRepository.findById(request.getPeriodoId())
                .orElseThrow(() -> new RuntimeException("Periodo no encontrado"));

        Aula aula = aulaRepository.findById(request.getAulaId())
                .orElseThrow(() -> new RuntimeException("Aula no encontrada"));

        // Verificar si existe una asignación para este docente, curso y periodo
        Optional<AsignacionCurso> asignacionExistente = asignacionCursoRepository
                .findByDocenteAndCursoIdAndPeriodoId(docente, request.getCursoId(), request.getPeriodoId());

        AsignacionCurso asignacion;
        Long asignacionId = null;
        
        if (asignacionExistente.isPresent()) {
            // Actualizar asignación existente
            asignacion = asignacionExistente.get();
            asignacionId = asignacion.getId();
            asignacion.setEstado(AsignacionCurso.EstadoAsignacion.ACTIVA);
            asignacion.setFechaAsignacion(LocalDate.now());
            asignacion.setAula(aula);
            // Si tenía horarios con otra aula, los actualizamos también
        } else {
            // Crear nueva asignación
            asignacion = new AsignacionCurso();
            asignacion.setDocente(docente);
            asignacion.setCurso(curso);
            asignacion.setPeriodo(periodo);
            asignacion.setAula(aula);
            asignacion.setEstado(AsignacionCurso.EstadoAsignacion.ACTIVA);
            asignacion.setFechaAsignacion(LocalDate.now());
        }

        if (request.getObservaciones() != null) {
            asignacion.setObservaciones(request.getObservaciones());
        }

        asignacion = asignacionCursoRepository.save(asignacion);
        asignacionId = asignacion.getId();

        // Asignar horarios seleccionados (actualizar el aula de los horarios)
        if (request.getHorariosIds() != null && !request.getHorariosIds().isEmpty()) {
            List<Horario> horarios = horarioRepository.findAllById(request.getHorariosIds());
            
            // Validar que todos los horarios fueron encontrados
            if (horarios.size() != request.getHorariosIds().size()) {
                throw new RuntimeException("Algunos horarios seleccionados no fueron encontrados");
            }
            
            // Verificar que los horarios pertenezcan al curso y periodo correctos
            for (Horario horario : horarios) {
                if (horario.getCurso() == null || horario.getPeriodo() == null ||
                    !horario.getCurso().getId().equals(curso.getId()) || 
                    !horario.getPeriodo().getId().equals(periodo.getId())) {
                    throw new RuntimeException("Los horarios seleccionados deben corresponder al curso y periodo seleccionados");
                }
            }
            
            // Validar conflictos de horario del docente antes de asignar
            validarConflictosHorarioDocente(docente, horarios, periodo.getId(), asignacionId);
            
            // Actualizar el aula de los horarios
            for (Horario horario : horarios) {
                horario.setAula(aula);
                if (aula != null) {
                    horario.setTipoAula(aula.getTipo());
                }
            }
            horarioRepository.saveAll(horarios);
        }

        // Registrar en auditoría
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        if (usuario != null) {
            auditoriaService.registrarAccion(
                    usuario,
                    usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                    Auditoria.TipoAccion.CREAR,
                    "AsignacionCurso",
                    asignacion.getId(),
                    null,
                    null,
                    null,
                    true,
                    null
            );
        }

        // Notificar al docente
        notificacionService.enviarNotificacionAsignacionCurso(docente.getUsuario(), curso);

        return convertirADTO(asignacion);
    }

    @Transactional
    public void cancelarAsignacion(Long asignacionId) {
        AsignacionCurso asignacion = asignacionCursoRepository.findById(asignacionId)
                .orElseThrow(() -> new RuntimeException("Asignación no encontrada"));

        asignacion.setEstado(AsignacionCurso.EstadoAsignacion.CANCELADA);
        asignacionCursoRepository.save(asignacion);

        // Registrar en auditoría
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        if (usuario != null) {
            auditoriaService.registrarAccion(
                    usuario,
                    usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                    Auditoria.TipoAccion.ACTUALIZAR,
                    "AsignacionCurso",
                    asignacionId,
                    null,
                    null,
                    null,
                    true,
                    null
            );
        }
    }

    public List<AsignacionCursoDTO> obtenerAsignaciones(Long periodoId, Long cursoId, Long docenteId) {
        // Optimizado: Filtrar todo en la base de datos en una sola query
        List<AsignacionCurso> asignaciones = asignacionCursoRepository.findWithFilters(periodoId, cursoId, docenteId);

        return asignaciones.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene una asignación por ID de forma optimizada (una sola query con todas las relaciones)
     * @param asignacionId ID de la asignación
     * @return DTO de la asignación
     */
    public AsignacionCursoDTO obtenerAsignacionPorId(Long asignacionId) {
        AsignacionCurso asignacion = asignacionCursoRepository.findByIdWithRelations(asignacionId)
                .orElseThrow(() -> new RuntimeException("Asignación no encontrada"));
        return convertirADTO(asignacion);
    }

    @Transactional
    public void reasignarClase(Long asignacionOrigenId, Long docenteDestinoId) {
        AsignacionCurso asignacionOrigen = asignacionCursoRepository.findById(asignacionOrigenId)
                .orElseThrow(() -> new RuntimeException("Asignación origen no encontrada"));

        Docente docenteDestino = docenteRepository.findById(docenteDestinoId)
                .orElseThrow(() -> new RuntimeException("Docente destino no encontrado"));

        // Crear nueva asignación para el docente destino
        AsignacionCurso asignacionDestino = new AsignacionCurso();
        asignacionDestino.setDocente(docenteDestino);
        asignacionDestino.setCurso(asignacionOrigen.getCurso());
        asignacionDestino.setPeriodo(asignacionOrigen.getPeriodo());
        asignacionDestino.setEstado(AsignacionCurso.EstadoAsignacion.ACTIVA);
        asignacionDestino.setFechaAsignacion(LocalDate.now());
        asignacionDestino.setObservaciones("Reasignación desde docente: " + asignacionOrigen.getDocente().getNombreCompleto());
        asignacionCursoRepository.save(asignacionDestino);

        // Cancelar asignación origen
        asignacionOrigen.setEstado(AsignacionCurso.EstadoAsignacion.CANCELADA);
        asignacionOrigen.setObservaciones(asignacionOrigen.getObservaciones() + 
                " - Reasignado a: " + docenteDestino.getNombreCompleto());
        asignacionCursoRepository.save(asignacionOrigen);

        // Registrar en auditoría
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        if (usuario != null) {
            auditoriaService.registrarAccion(
                    usuario,
                    usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                    Auditoria.TipoAccion.ACTUALIZAR,
                    "AsignacionCurso",
                    asignacionOrigenId,
                    null,
                    null,
                    null,
                    true,
                    null
            );
        }

        // Notificar a ambos docentes
        notificacionService.enviarNotificacionReasignacion(asignacionOrigen.getDocente().getUsuario(), 
                docenteDestino.getUsuario(), asignacionOrigen.getCurso());
    }

    private AsignacionCursoDTO convertirADTO(AsignacionCurso asignacion) {
        AsignacionCursoDTO dto = new AsignacionCursoDTO();
        dto.setId(asignacion.getId());
        dto.setDocenteId(asignacion.getDocente().getId());
        dto.setDocenteNombre(asignacion.getDocente().getNombreCompleto());
        dto.setCursoId(asignacion.getCurso().getId());
        dto.setCursoCodigo(asignacion.getCurso().getCodigo());
        dto.setCursoNombre(asignacion.getCurso().getNombre());
        dto.setPeriodoId(asignacion.getPeriodo().getId());
        dto.setPeriodoCodigo(asignacion.getPeriodo().getCodigo());
        if (asignacion.getAula() != null) {
            dto.setAulaId(asignacion.getAula().getId());
            dto.setAulaNombre(asignacion.getAula().getNombre());
            dto.setAulaCodigo(asignacion.getAula().getCodigo());
        }
        dto.setEstado(asignacion.getEstado().name());
        dto.setFechaAsignacion(asignacion.getFechaAsignacion());
        dto.setObservaciones(asignacion.getObservaciones());
        
        // Obtener horarios del curso y periodo - simplificado para evitar problemas de estado Hibernate
        try {
            List<Horario> horarios = horarioRepository.findByCursoIdAndPeriodoId(
                    asignacion.getCurso().getId(), 
                    asignacion.getPeriodo().getId()
            );
            
            // Filtrar horarios que tengan el aula de la asignación y crear DTOs directamente
            List<edu.pontificia.gestacademica.dto.HorarioDTO> horariosDTO = horarios.stream()
                    .filter(h -> asignacion.getAula() == null || (h.getAula() != null && h.getAula().getId().equals(asignacion.getAula().getId())))
                    .map(h -> {
                        edu.pontificia.gestacademica.dto.HorarioDTO horarioDTO = new edu.pontificia.gestacademica.dto.HorarioDTO();
                        horarioDTO.setId(h.getId());
                        horarioDTO.setDiaSemana(h.getDiaSemana().name());
                        horarioDTO.setHoraInicio(h.getHoraInicio());
                        horarioDTO.setHoraFin(h.getHoraFin());
                        if (h.getAula() != null) {
                            horarioDTO.setAulaNombre(h.getAula().getNombre());
                        }
                        if (h.getCurso() != null) {
                            horarioDTO.setCursoNombre(h.getCurso().getNombre());
                            horarioDTO.setCursoCodigo(h.getCurso().getCodigo());
                        }
                        // Mapeo de día de semana a nombre
                        String[] diasNombres = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
                        try {
                            int diaIndex = h.getDiaSemana().getValue() - 1;
                            if (diaIndex >= 0 && diaIndex < diasNombres.length) {
                                horarioDTO.setDiaSemanaNombre(diasNombres[diaIndex]);
                            }
                        } catch (Exception e) {
                            // Ignorar si falla
                        }
                        return horarioDTO;
                    })
                    .collect(Collectors.toList());
            
            dto.setHorarios(horariosDTO);
        } catch (Exception e) {
            // Si falla la consulta de horarios, simplemente devolver lista vacía
            dto.setHorarios(java.util.Collections.emptyList());
        }
        
        return dto;
    }

    /**
     * Valida que los horarios a asignar no conflictuen con otros horarios del docente
     */
    private void validarConflictosHorarioDocente(Docente docente, List<Horario> horariosNuevos, Long periodoId, Long asignacionIdActual) {
        // Obtener todas las asignaciones activas del docente en este periodo (excepto la actual)
        List<AsignacionCurso> otrasAsignaciones = asignacionCursoRepository
                .findByDocenteAndPeriodoId(docente, periodoId)
                .stream()
                .filter(asig -> asig.getEstado() == AsignacionCurso.EstadoAsignacion.ACTIVA
                        && (asignacionIdActual == null || !asig.getId().equals(asignacionIdActual)))
                .collect(Collectors.toList());

        // Obtener todos los horarios de las otras asignaciones del docente
        for (AsignacionCurso otraAsignacion : otrasAsignaciones) {
            List<Horario> horariosExistentes = horarioRepository.findByCursoIdAndPeriodoId(
                    otraAsignacion.getCurso().getId(),
                    periodoId
            );

            // Verificar conflictos entre los horarios nuevos y los existentes
            for (Horario horarioNuevo : horariosNuevos) {
                for (Horario horarioExistente : horariosExistentes) {
                    // Verificar si son el mismo día y los horarios se solapan
                    if (horarioNuevo.getDiaSemana() == horarioExistente.getDiaSemana() &&
                        horariosSolapan(horarioNuevo.getHoraInicio(), horarioNuevo.getHoraFin(),
                                       horarioExistente.getHoraInicio(), horarioExistente.getHoraFin())) {
                        throw new RuntimeException(
                                "El docente " + docente.getNombreCompleto() + 
                                " ya tiene una clase en " + diaSemanaToString(horarioNuevo.getDiaSemana()) +
                                " de " + formatoHora(horarioExistente.getHoraInicio()) + 
                                " a " + formatoHora(horarioExistente.getHoraFin()) +
                                " para el curso " + otraAsignacion.getCurso().getNombre() +
                                ". No se puede asignar en el mismo horario el curso " + 
                                horarioNuevo.getCurso().getNombre() + "."
                        );
                    }
                }
            }
        }

        // También validar conflictos entre los mismos horarios nuevos (por si hay duplicados en la lista)
        for (int i = 0; i < horariosNuevos.size(); i++) {
            for (int j = i + 1; j < horariosNuevos.size(); j++) {
                Horario horario1 = horariosNuevos.get(i);
                Horario horario2 = horariosNuevos.get(j);
                
                // Verificar si son el mismo horario (mismo ID) o si se solapan (mismo día y hora)
                if (horario1.getId().equals(horario2.getId())) {
                    throw new RuntimeException(
                            "No se puede asignar el mismo horario dos veces. El horario " +
                            diaSemanaToString(horario1.getDiaSemana()) + " de " +
                            formatoHora(horario1.getHoraInicio()) + " a " +
                            formatoHora(horario1.getHoraFin()) + " está duplicado en la lista."
                    );
                }
                
                // Verificar si hay dos horarios diferentes pero en el mismo día y hora
                if (horario1.getDiaSemana() == horario2.getDiaSemana() &&
                    horariosSolapan(horario1.getHoraInicio(), horario1.getHoraFin(),
                                   horario2.getHoraInicio(), horario2.getHoraFin())) {
                    throw new RuntimeException(
                            "No se puede asignar dos horarios que se solapan. El horario " +
                            diaSemanaToString(horario1.getDiaSemana()) + " de " +
                            formatoHora(horario1.getHoraInicio()) + " a " +
                            formatoHora(horario1.getHoraFin()) + " del curso " + horario1.getCurso().getNombre() +
                            " conflictúa con el horario de " +
                            formatoHora(horario2.getHoraInicio()) + " a " +
                            formatoHora(horario2.getHoraFin()) + " del curso " + horario2.getCurso().getNombre() +
                            " en el mismo día."
                    );
                }
            }
        }
    }

    /**
     * Verifica si dos rangos de tiempo se solapan
     */
    private boolean horariosSolapan(LocalTime inicio1, LocalTime fin1, LocalTime inicio2, LocalTime fin2) {
        // Dos horarios se solapan si:
        // - El inicio de uno está entre el inicio y fin del otro, O
        // - El fin de uno está entre el inicio y fin del otro, O
        // - Uno contiene completamente al otro
        return (inicio1.isBefore(fin2) && fin1.isAfter(inicio2)) ||
               (inicio1.equals(inicio2) || fin1.equals(fin2));
    }

    /**
     * Convierte DayOfWeek a String en español
     */
    private String diaSemanaToString(DayOfWeek diaSemana) {
        String[] nombres = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
        return nombres[diaSemana.getValue() - 1];
    }

    /**
     * Formatea LocalTime a String HH:mm
     */
    private String formatoHora(LocalTime hora) {
        return String.format("%02d:%02d", hora.getHour(), hora.getMinute());
    }
}

