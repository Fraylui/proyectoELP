package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Auditoria;
import edu.pontificia.gestacademica.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
    List<Auditoria> findByUsuario(Usuario usuario);
    List<Auditoria> findByEntidadAfectada(String entidadAfectada);
    List<Auditoria> findByAccion(Auditoria.TipoAccion accion);
    List<Auditoria> findByTimestampBetween(LocalDateTime inicio, LocalDateTime fin);
    List<Auditoria> findByUsuarioAndTimestampBetween(Usuario usuario, LocalDateTime inicio, LocalDateTime fin);
    
    /**
     * Query optimizada para buscar auditorías con múltiples filtros
     */
    @Query("SELECT a FROM Auditoria a WHERE " +
           "(:fechaInicio IS NULL OR a.timestamp >= :fechaInicio) AND " +
           "(:fechaFin IS NULL OR a.timestamp <= :fechaFin) AND " +
           "(:usuarioId IS NULL OR a.usuario.id = :usuarioId) AND " +
           "(:accion IS NULL OR a.accion = :accion) AND " +
           "(:entidadAfectada IS NULL OR a.entidadAfectada = :entidadAfectada) " +
           "ORDER BY a.timestamp DESC")
    List<Auditoria> findWithFilters(
        @Param("fechaInicio") LocalDateTime fechaInicio,
        @Param("fechaFin") LocalDateTime fechaFin,
        @Param("usuarioId") Long usuarioId,
        @Param("accion") Auditoria.TipoAccion accion,
        @Param("entidadAfectada") String entidadAfectada
    );
    
    /**
     * Contar auditorías con filtros (para paginación)
     */
    @Query("SELECT COUNT(a) FROM Auditoria a WHERE " +
           "(:fechaInicio IS NULL OR a.timestamp >= :fechaInicio) AND " +
           "(:fechaFin IS NULL OR a.timestamp <= :fechaFin) AND " +
           "(:usuarioId IS NULL OR a.usuario.id = :usuarioId) AND " +
           "(:accion IS NULL OR a.accion = :accion) AND " +
           "(:entidadAfectada IS NULL OR a.entidadAfectada = :entidadAfectada)")
    long countWithFilters(
        @Param("fechaInicio") LocalDateTime fechaInicio,
        @Param("fechaFin") LocalDateTime fechaFin,
        @Param("usuarioId") Long usuarioId,
        @Param("accion") Auditoria.TipoAccion accion,
        @Param("entidadAfectada") String entidadAfectada
    );
    
    /**
     * Obtiene las últimas N auditorías ordenadas por timestamp (optimizado)
     * Usar findFirst5ByOrderByTimestampDesc() para obtener las últimas 5
     */
    List<Auditoria> findFirst5ByOrderByTimestampDesc();
}
