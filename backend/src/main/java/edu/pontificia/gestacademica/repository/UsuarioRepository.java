package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    Boolean existsByEmail(String email);
    
    /**
     * Obtiene solo usuarios activos (optimizado - filtra en BD)
     */
    @Query("SELECT u FROM Usuario u WHERE u.activo = true")
    List<Usuario> findActivos();
    
    /**
     * Cuenta solo usuarios activos (optimizado - cuenta en BD)
     */
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.activo = true")
    long countActivos();
    
    /**
     * Obtiene las últimas N auditorías ordenadas por timestamp (optimizado)
     */
    @Query(value = "SELECT * FROM auditoria ORDER BY timestamp DESC LIMIT :limit", nativeQuery = true)
    List<Object[]> findUltimasAuditorias(@Param("limit") int limit);
}










