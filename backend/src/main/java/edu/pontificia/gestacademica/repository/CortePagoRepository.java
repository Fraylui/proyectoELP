package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.CortePago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CortePagoRepository extends JpaRepository<CortePago, Long> {
    List<CortePago> findByEstado(CortePago.EstadoCorte estado);
    List<CortePago> findByTipoCorte(CortePago.TipoCorte tipoCorte);
    List<CortePago> findByFechaInicioBetween(LocalDate fechaInicio, LocalDate fechaFin);
    Optional<CortePago> findByFechaInicioAndFechaFin(LocalDate fechaInicio, LocalDate fechaFin);
    List<CortePago> findByEstadoOrderByFechaCreacionDesc(CortePago.EstadoCorte estado);
}






