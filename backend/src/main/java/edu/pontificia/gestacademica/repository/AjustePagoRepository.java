package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.AjustePago;
import edu.pontificia.gestacademica.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AjustePagoRepository extends JpaRepository<AjustePago, Long> {
    List<AjustePago> findByPago(Pago pago);
}












