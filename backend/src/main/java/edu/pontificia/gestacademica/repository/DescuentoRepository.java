package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Descuento;
import edu.pontificia.gestacademica.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DescuentoRepository extends JpaRepository<Descuento, Long> {
    List<Descuento> findByPago(Pago pago);
    List<Descuento> findByTipoDescuento(Descuento.TipoDescuento tipo);
}












