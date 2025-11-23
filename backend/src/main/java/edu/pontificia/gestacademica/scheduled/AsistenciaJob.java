package edu.pontificia.gestacademica.scheduled;

import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
public class AsistenciaJob {

    private static final Logger logger = LoggerFactory.getLogger(AsistenciaJob.class);

    @Autowired
    private AsistenciaRepository asistenciaRepository;

    @Autowired
    private HorarioRepository horarioRepository;

    @Autowired
    private AsignacionCursoRepository asignacionCursoRepository;

    @Autowired
    private PermisoRepository permisoRepository;

    /**
     * Job que se ejecuta diariamente a las 23:59
     * Procesa las asistencias del día y crea asistencias AUSENTE para horarios sin marcado
     */
    @Scheduled(cron = "0 59 23 * * ?")
    @Transactional
    public void procesarAsistenciasDiarias() {
        LocalDate hoy = LocalDate.now();

        // Obtener todas las asistencias del día que no han sido procesadas
        List<Asistencia> asistenciasPendientes = asistenciaRepository.findByFecha(hoy)
                .stream()
                .filter(a -> !a.getProcesado())
                .toList();

        // Procesar asistencias pendientes
        for (Asistencia asistencia : asistenciasPendientes) {
            asistencia.setProcesado(true);
            asistenciaRepository.save(asistencia);
        }

        // Obtener todos los horarios del día
        java.time.DayOfWeek diaSemana = hoy.getDayOfWeek();
        List<Horario> horariosHoy = horarioRepository.findAll()
                .stream()
                .filter(h -> h.getDiaSemana() == diaSemana)
                .toList();

        // Para cada horario, verificar si existe asistencia registrada
        for (Horario horario : horariosHoy) {
            // Obtener asignaciones activas para este curso
            List<AsignacionCurso> asignaciones = asignacionCursoRepository
                    .findByCursoIdAndPeriodoId(
                            horario.getCurso().getId(),
                            horario.getPeriodo().getId()
                    );

            for (AsignacionCurso asignacion : asignaciones) {
                if (asignacion.getEstado() == AsignacionCurso.EstadoAsignacion.ACTIVA) {
                    Docente docente = asignacion.getDocente();

                    // Verificar si existe asistencia
                    Optional<Asistencia> asistenciaExistente = asistenciaRepository
                            .findByDocenteAndCursoAndFechaAndHorario(
                                    docente,
                                    horario.getCurso(),
                                    hoy,
                                    horario
                            );

                    // Si no existe asistencia, verificar si hay permiso aprobado
                    if (asistenciaExistente.isEmpty()) {
                        boolean tienePermiso = permisoRepository.findByDocente(docente)
                                .stream()
                                .anyMatch(p -> p.getEstado() == Permiso.EstadoPermiso.APROBADO &&
                                        !hoy.isBefore(p.getFechaInicio()) &&
                                        !hoy.isAfter(p.getFechaFin()));

                        if (!tienePermiso) {
                            // Crear asistencia AUSENTE
                            Asistencia asistenciaAusente = new Asistencia();
                            asistenciaAusente.setDocente(docente);
                            asistenciaAusente.setCurso(horario.getCurso());
                            asistenciaAusente.setHorario(horario);
                            asistenciaAusente.setFecha(hoy);
                            asistenciaAusente.setEstado(Asistencia.EstadoAsistencia.AUSENTE);
                            asistenciaAusente.setMinutosRetraso(null);
                            asistenciaAusente.setProcesado(true);
                            asistenciaRepository.save(asistenciaAusente);
                        } else {
                            // Crear asistencia JUSTIFICADA
                            Asistencia asistenciaJustificada = new Asistencia();
                            asistenciaJustificada.setDocente(docente);
                            asistenciaJustificada.setCurso(horario.getCurso());
                            asistenciaJustificada.setHorario(horario);
                            asistenciaJustificada.setFecha(hoy);
                            asistenciaJustificada.setEstado(Asistencia.EstadoAsistencia.JUSTIFICADO);
                            asistenciaJustificada.setProcesado(true);
                            asistenciaRepository.save(asistenciaJustificada);
                        }
                    }
                }
            }
        }

        logger.info("Job de procesamiento de asistencias ejecutado para {}", hoy);
    }
}

