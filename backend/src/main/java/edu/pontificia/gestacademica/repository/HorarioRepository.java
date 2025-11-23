package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Horario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {
    List<Horario> findByCursoId(Long cursoId);
    List<Horario> findByPeriodoId(Long periodoId);
    List<Horario> findByCursoIdAndPeriodoId(Long cursoId, Long periodoId);
    List<Horario> findByDiaSemana(java.time.DayOfWeek diaSemana);
    
    /**
     * Obtiene horarios de un periodo con todas las relaciones cargadas (evita N+1 queries)
     */
    @EntityGraph(attributePaths = {"curso", "aula", "periodo"})
    @Query("SELECT h FROM Horario h WHERE h.periodo.id = :periodoId")
    List<Horario> findByPeriodoIdWithRelations(@Param("periodoId") Long periodoId);
    
    /**
     * Obtiene todos los horarios con relaciones cargadas (evita N+1 queries)
     */
    @EntityGraph(attributePaths = {"curso", "aula", "periodo"})
    @Query("SELECT h FROM Horario h")
    List<Horario> findAllWithRelations();
    
    /**
     * Obtiene horarios de un periodo con paginación (optimizado - pagina en BD)
     */
    @EntityGraph(attributePaths = {"curso", "aula", "periodo"})
    @Query("SELECT h FROM Horario h WHERE (:periodoId IS NULL OR h.periodo.id = :periodoId) " +
           "ORDER BY h.diaSemana, h.horaInicio")
    Page<Horario> findByPeriodoIdWithRelations(@Param("periodoId") Long periodoId, Pageable pageable);
    
    /**
     * Obtiene todos los horarios con paginación (optimizado - pagina en BD)
     */
    @EntityGraph(attributePaths = {"curso", "aula", "periodo"})
    @Query("SELECT h FROM Horario h ORDER BY h.diaSemana, h.horaInicio")
    Page<Horario> findAllWithRelations(Pageable pageable);
}

