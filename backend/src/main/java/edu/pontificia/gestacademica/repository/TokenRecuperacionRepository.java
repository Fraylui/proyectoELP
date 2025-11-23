package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.TokenRecuperacion;
import edu.pontificia.gestacademica.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRecuperacionRepository extends JpaRepository<TokenRecuperacion, Long> {
    
    /**
     * Busca un token válido por código
     */
    Optional<TokenRecuperacion> findByCodigoAndUsadoFalse(String codigo);
    
    /**
     * Busca todos los tokens válidos por código ordenados por fecha de creación (más reciente primero)
     */
    List<TokenRecuperacion> findByCodigoAndUsadoFalseOrderByFechaCreacionDesc(String codigo);
    
    /**
     * Busca un token válido por código y usuario
     */
    Optional<TokenRecuperacion> findByCodigoAndUsuarioAndUsadoFalse(String codigo, Usuario usuario);
    
    /**
     * Busca el token más reciente y válido para un usuario
     */
    Optional<TokenRecuperacion> findFirstByUsuarioAndUsadoFalseOrderByFechaCreacionDesc(Usuario usuario);
    
    /**
     * Elimina tokens expirados
     */
    @Modifying
    @Query("DELETE FROM TokenRecuperacion t WHERE t.expiracion < :ahora")
    void eliminarTokensExpirados(@Param("ahora") LocalDateTime ahora);
    
    /**
     * Marca todos los tokens de un usuario como usados (excepto el actual)
     */
    @Modifying
    @Query("UPDATE TokenRecuperacion t SET t.usado = true WHERE t.usuario = :usuario AND t.id != :tokenId")
    void marcarOtrosTokensComoUsados(@Param("usuario") Usuario usuario, @Param("tokenId") Long tokenId);
}
