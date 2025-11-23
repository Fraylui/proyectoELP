package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.TokenRevocado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TokenRevocadoRepository extends JpaRepository<TokenRevocado, Long> {
    
    /**
     * Busca un token revocado por su hash
     */
    Optional<TokenRevocado> findByTokenHash(String tokenHash);
    
    /**
     * Verifica si un token está revocado
     */
    boolean existsByTokenHash(String tokenHash);
    
    /**
     * Limpia tokens revocados que ya expiraron (tarea de mantenimiento)
     */
    @Modifying
    @Query("DELETE FROM TokenRevocado t WHERE t.expiraEn < :ahora")
    void eliminarTokensExpirados(@Param("ahora") LocalDateTime ahora);
    
    /**
     * Revoca todos los tokens de un usuario (útil cuando se cambia contraseña o se desactiva cuenta)
     */
    @Modifying
    @Query("UPDATE TokenRevocado t SET t.expiraEn = :ahora WHERE t.usuarioId = :usuarioId AND t.expiraEn > :ahora")
    void revocarTodosLosTokensUsuario(@Param("usuarioId") Long usuarioId, @Param("ahora") LocalDateTime ahora);
}



