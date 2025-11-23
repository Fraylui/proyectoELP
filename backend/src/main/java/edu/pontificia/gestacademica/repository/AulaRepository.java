package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Aula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AulaRepository extends JpaRepository<Aula, Long> {
    Optional<Aula> findByCodigo(String codigo);
    List<Aula> findByTipo(Aula.TipoAula tipo);
    List<Aula> findByEstado(Aula.EstadoAula estado);
    List<Aula> findByEdificio(String edificio);
}












