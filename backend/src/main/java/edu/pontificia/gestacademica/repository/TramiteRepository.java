package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Docente;
import edu.pontificia.gestacademica.model.Tramite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TramiteRepository extends JpaRepository<Tramite, Long> {
    List<Tramite> findByDocente(Docente docente);
    List<Tramite> findByEstado(Tramite.EstadoTramite estado);
    List<Tramite> findByAtendidoPorId(Long atendidoPorId);
    List<Tramite> findByDocenteAndEstado(Docente docente, Tramite.EstadoTramite estado);
    
    /**
     * Obtiene trámites con filtros combinados (optimizado - filtra en BD)
     */
    @Query("SELECT t FROM Tramite t WHERE " +
           "(:estado IS NULL OR t.estado = :estado) AND " +
           "(:atendidoPorId IS NULL OR t.atendidoPor.id = :atendidoPorId) " +
           "ORDER BY COALESCE(t.fechaSolicitud, t.fechaCreacion) DESC")
    List<Tramite> findWithFilters(@Param("estado") Tramite.EstadoTramite estado,
                                  @Param("atendidoPorId") Long atendidoPorId);
}
