package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Carrera;
import edu.pontificia.gestacademica.model.Ciclo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CicloRepository extends JpaRepository<Ciclo, Long> {
    List<Ciclo> findByCarrera(Carrera carrera);
    List<Ciclo> findByCarreraId(Long carreraId);
    Optional<Ciclo> findByCarreraAndNumero(Carrera carrera, Integer numero);
}












