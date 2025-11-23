package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Docente;
import edu.pontificia.gestacademica.model.Pago;
import edu.pontificia.gestacademica.model.Periodo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByDocente(Docente docente);
    List<Pago> findByDocenteAndPeriodo(Docente docente, Periodo periodo);
    Optional<Pago> findByDocenteAndPeriodoAndMesAndAnio(Docente docente, Periodo periodo, Integer mes, Integer anio);
    List<Pago> findByEstado(Pago.EstadoPago estado);
    List<Pago> findByPeriodoAndMesAndAnio(Periodo periodo, Integer mes, Integer anio);
    List<Pago> findByCortePago(edu.pontificia.gestacademica.model.CortePago cortePago);
    
    /**
     * Obtiene pagos con filtros combinados (optimizado - filtra en BD)
     */
    @Query("SELECT p FROM Pago p WHERE " +
           "(:periodoId IS NULL OR p.periodo.id = :periodoId) AND " +
           "(:docenteId IS NULL OR p.docente.id = :docenteId) AND " +
           "(:estado IS NULL OR p.estado = :estado) AND " +
           "(:mes IS NULL OR p.mes = :mes) AND " +
           "(:anio IS NULL OR p.anio = :anio) " +
           "ORDER BY p.anio DESC, p.mes DESC, p.fechaCalculo DESC")
    List<Pago> findWithFilters(@Param("periodoId") Long periodoId,
                               @Param("docenteId") Long docenteId,
                               @Param("estado") Pago.EstadoPago estado,
                               @Param("mes") Integer mes,
                               @Param("anio") Integer anio);
    
    /**
     * Obtiene estadísticas de pagos usando agregaciones SQL (optimizado)
     */
    @Query("SELECT " +
           "COUNT(p) as total, " +
           "SUM(CASE WHEN p.estado = 'PENDIENTE_REVISION' THEN 1 ELSE 0 END) as pendientes, " +
           "SUM(CASE WHEN p.estado = 'APROBADO' THEN 1 ELSE 0 END) as aprobados, " +
           "SUM(CASE WHEN p.estado = 'PAGADO' THEN 1 ELSE 0 END) as pagados, " +
           "SUM(CASE WHEN p.estado = 'RECHAZADO' THEN 1 ELSE 0 END) as rechazados, " +
           "COALESCE(SUM(p.montoFinal), 0) as totalMonto, " +
           "COALESCE(SUM(p.totalDescuentos), 0) as totalDescuentos, " +
           "COALESCE(SUM(p.totalBonificaciones), 0) as totalBonificaciones " +
           "FROM Pago p WHERE (:periodoId IS NULL OR p.periodo.id = :periodoId)")
    Object[] obtenerEstadisticas(@Param("periodoId") Long periodoId);
    
    /**
     * Obtiene un pago por ID con todas sus relaciones cargadas (evita N+1 queries)
     */
    @EntityGraph(attributePaths = {"docente", "periodo", "descuentos", "ajustes"})
    @Query("SELECT p FROM Pago p WHERE p.id = :id")
    Optional<Pago> findByIdWithRelations(@Param("id") Long id);
}







