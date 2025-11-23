package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Docente;
import edu.pontificia.gestacademica.model.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PermisoRepository extends JpaRepository<Permiso, Long> {
    List<Permiso> findByDocente(Docente docente);
    List<Permiso> findByEstado(Permiso.EstadoPermiso estado);
    List<Permiso> findByDocenteAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
            Docente docente, LocalDate fecha1, LocalDate fecha2);
    List<Permiso> findByFechaInicioBetween(LocalDate inicio, LocalDate fin);
}
