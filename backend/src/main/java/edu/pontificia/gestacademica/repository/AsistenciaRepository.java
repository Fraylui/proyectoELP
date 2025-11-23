package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Asistencia;
import edu.pontificia.gestacademica.model.Curso;
import edu.pontificia.gestacademica.model.Docente;
import edu.pontificia.gestacademica.model.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {
    List<Asistencia> findByDocente(Docente docente);
    List<Asistencia> findByDocenteAndFechaBetween(Docente docente, LocalDate fechaInicio, LocalDate fechaFin);
    List<Asistencia> findByFecha(LocalDate fecha);
    List<Asistencia> findByEstado(Asistencia.EstadoAsistencia estado);
    Optional<Asistencia> findByDocenteAndCursoAndFechaAndHorario(Docente docente, Curso curso, LocalDate fecha, Horario horario);
    List<Asistencia> findByProcesadoFalse();
    
    @Query("SELECT a FROM Asistencia a WHERE a.docente = :docente AND a.fecha BETWEEN :fechaInicio AND :fechaFin AND a.horaEntrada IS NOT NULL AND a.horaSalida IS NOT NULL")
    List<Asistencia> findAsistenciasCompletasByDocenteAndFechaBetween(
        @Param("docente") Docente docente,
        @Param("fechaInicio") LocalDate fechaInicio,
        @Param("fechaFin") LocalDate fechaFin
    );
    
    @Query("SELECT a FROM Asistencia a WHERE a.docente = :docente AND a.fecha BETWEEN :fechaInicio AND :fechaFin AND a.estado = 'PRESENTE'")
    List<Asistencia> findAsistenciasPresentesByDocenteAndFechaBetween(
        @Param("docente") Docente docente,
        @Param("fechaInicio") LocalDate fechaInicio,
        @Param("fechaFin") LocalDate fechaFin
    );
    
    /**
     * Obtiene asistencias pendientes de validación (optimizado - filtra en BD)
     */
    @Query("SELECT a FROM Asistencia a WHERE " +
           "(a.estado = 'TARDE' OR a.estado = 'AUSENTE') AND " +
           "(a.observaciones IS NULL OR a.observaciones = '') " +
           "ORDER BY a.fecha DESC")
    List<Asistencia> findPendientes();
}

