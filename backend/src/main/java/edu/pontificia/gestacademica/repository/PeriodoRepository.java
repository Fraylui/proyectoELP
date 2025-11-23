package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Periodo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PeriodoRepository extends JpaRepository<Periodo, Long> {
    Optional<Periodo> findByCodigo(String codigo);
    List<Periodo> findByEstado(Periodo.EstadoPeriodo estado);
    Optional<Periodo> findFirstByEstado(Periodo.EstadoPeriodo estado);
}

