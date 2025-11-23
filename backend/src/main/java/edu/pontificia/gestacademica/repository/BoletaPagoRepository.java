package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.BoletaPago;
import edu.pontificia.gestacademica.model.Docente;
import edu.pontificia.gestacademica.model.CortePago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoletaPagoRepository extends JpaRepository<BoletaPago, Long> {
    List<BoletaPago> findByDocente(Docente docente);
    List<BoletaPago> findByCortePago(CortePago cortePago);
    List<BoletaPago> findByEstado(BoletaPago.EstadoBoleta estado);
    List<BoletaPago> findByDocenteAndEstado(Docente docente, BoletaPago.EstadoBoleta estado);
    Optional<BoletaPago> findByNumeroBoleta(String numeroBoleta);
    List<BoletaPago> findByCortePagoAndEstado(CortePago cortePago, BoletaPago.EstadoBoleta estado);
    List<BoletaPago> findByFirmado(Boolean firmado);
    List<BoletaPago> findByDocenteOrderByFechaCreacionDesc(Docente docente);
}






