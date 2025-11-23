package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.HistorialConfiguracion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HistorialConfiguracionRepository extends JpaRepository<HistorialConfiguracion, Long> {
    List<HistorialConfiguracion> findByConfiguracionIdOrderByFechaModificacionDesc(Long configuracionId);
    
    @Query("SELECT h FROM HistorialConfiguracion h WHERE " +
           "(:configuracionId IS NULL OR h.configuracion.id = :configuracionId) AND " +
           "(:fechaInicio IS NULL OR h.fechaModificacion >= :fechaInicio) AND " +
           "(:fechaFin IS NULL OR h.fechaModificacion <= :fechaFin) AND " +
           "(:usuarioId IS NULL OR h.modificadoPor.id = :usuarioId) AND " +
           "(:clave IS NULL OR h.clave LIKE CONCAT('%', :clave, '%')) " +
           "ORDER BY h.fechaModificacion DESC")
    List<HistorialConfiguracion> findWithFilters(
            @Param("configuracionId") Long configuracionId,
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin,
            @Param("usuarioId") Long usuarioId,
            @Param("clave") String clave
    );
}





