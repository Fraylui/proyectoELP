package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Carrera;
import edu.pontificia.gestacademica.model.Ciclo;
import edu.pontificia.gestacademica.model.Curso;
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
public interface CursoRepository extends JpaRepository<Curso, Long> {
    Optional<Curso> findByCodigo(String codigo);
    List<Curso> findByCarrera(Carrera carrera);
    List<Curso> findByCiclo(Ciclo ciclo);
    List<Curso> findByCicloId(Long cicloId);
    List<Curso> findByActivoTrue();
    List<Curso> findByPeriodoId(Long periodoId);
    
    /**
     * Cuenta cursos activos (optimizado - cuenta en BD)
     */
    long countByActivoTrue();
    
    /**
     * Obtiene un curso por ID con todas sus relaciones cargadas (evita N+1 queries)
     */
    @EntityGraph(attributePaths = {"carrera", "ciclo", "periodo"})
    @Query("SELECT c FROM Curso c WHERE c.id = :id")
    Optional<Curso> findByIdWithRelations(@Param("id") Long id);
    
    /**
     * Obtiene cursos con filtros combinados (optimizado - filtra en BD)
     */
    @Query("SELECT c FROM Curso c WHERE " +
           "(:periodoId IS NULL OR c.periodo.id = :periodoId) AND " +
           "(:carreraId IS NULL OR c.carrera.id = :carreraId) AND " +
           "(:activo IS NULL OR c.activo = :activo) " +
           "ORDER BY c.codigo ASC")
    List<Curso> findWithFilters(@Param("periodoId") Long periodoId,
                                @Param("carreraId") Long carreraId,
                                @Param("activo") Boolean activo);
    
    /**
     * Obtiene cursos con filtros combinados y paginación (optimizado - filtra y pagina en BD)
     */
    @EntityGraph(attributePaths = {"carrera", "ciclo", "periodo"})
    @Query("SELECT c FROM Curso c WHERE " +
           "(:periodoId IS NULL OR c.periodo.id = :periodoId) AND " +
           "(:carreraId IS NULL OR c.carrera.id = :carreraId) AND " +
           "(:activo IS NULL OR c.activo = :activo) " +
           "ORDER BY c.codigo ASC")
    Page<Curso> findWithFilters(@Param("periodoId") Long periodoId,
                                @Param("carreraId") Long carreraId,
                                @Param("activo") Boolean activo,
                                Pageable pageable);
}
