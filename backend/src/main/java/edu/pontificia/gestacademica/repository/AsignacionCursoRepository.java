package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.AsignacionCurso;
import edu.pontificia.gestacademica.model.Docente;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AsignacionCursoRepository extends JpaRepository<AsignacionCurso, Long> {
    List<AsignacionCurso> findByDocente(Docente docente);
    List<AsignacionCurso> findByDocenteAndPeriodoId(Docente docente, Long periodoId);
    Optional<AsignacionCurso> findByDocenteAndCursoIdAndPeriodoId(Docente docente, Long cursoId, Long periodoId);
    List<AsignacionCurso> findByDocenteAndEstado(Docente docente, AsignacionCurso.EstadoAsignacion estado);
    List<AsignacionCurso> findByCursoId(Long cursoId);
    List<AsignacionCurso> findByCursoIdAndPeriodoId(Long cursoId, Long periodoId);
    List<AsignacionCurso> findByPeriodoId(Long periodoId);
    
    /**
     * Obtiene una asignación por ID con todas sus relaciones cargadas (evita N+1 queries)
     */
    @EntityGraph(attributePaths = {"docente", "curso", "periodo", "aula", "curso.carrera", "curso.ciclo"})
    @Query("SELECT a FROM AsignacionCurso a WHERE a.id = :id")
    Optional<AsignacionCurso> findByIdWithRelations(@Param("id") Long id);
    
    /**
     * Obtiene asignaciones con filtros combinados (optimizado - filtra en BD)
     */
    @Query("SELECT a FROM AsignacionCurso a WHERE " +
           "(:periodoId IS NULL OR a.periodo.id = :periodoId) AND " +
           "(:cursoId IS NULL OR a.curso.id = :cursoId) AND " +
           "(:docenteId IS NULL OR a.docente.id = :docenteId) " +
           "ORDER BY a.fechaAsignacion DESC")
    List<AsignacionCurso> findWithFilters(@Param("periodoId") Long periodoId,
                                          @Param("cursoId") Long cursoId,
                                          @Param("docenteId") Long docenteId);
}

