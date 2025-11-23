package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Docente;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocenteRepository extends JpaRepository<Docente, Long> {
    Optional<Docente> findByDni(String dni);
    
    @EntityGraph(attributePaths = {"usuario"})
    Optional<Docente> findByUsuarioEmail(String email);
    
    /**
     * Busca docentes activos por nombre, apellido o DNI (optimizado - filtra en BD)
     * Incluye búsqueda por email del usuario relacionado
     */
    @EntityGraph(attributePaths = {"usuario"})
    @Query("SELECT d FROM Docente d LEFT JOIN d.usuario u WHERE d.activo = true AND " +
           "(LOWER(d.nombres) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(d.apellidos) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(d.dni) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(d.especialidad) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "(u IS NOT NULL AND LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%'))))")
    List<Docente> buscarPorNombreODni(@Param("query") String query);
    
    /**
     * Obtiene docentes activos con usuario cargado (optimizado - evita N+1)
     */
    @EntityGraph(attributePaths = {"usuario"})
    @Query("SELECT d FROM Docente d WHERE d.activo = true")
    List<Docente> findByActivoTrue();
}










