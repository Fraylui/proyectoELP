package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.model.TokenRevocado;
import edu.pontificia.gestacademica.repository.TokenRevocadoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Date;

@Service
public class TokenRevocadoService {

    private static final Logger logger = LoggerFactory.getLogger(TokenRevocadoService.class);

    @Autowired
    private TokenRevocadoRepository tokenRevocadoRepository;

    /**
     * Calcula el hash SHA-256 de un token para almacenarlo de forma segura
     */
    private String calcularHashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            logger.error("Error al calcular hash del token", e);
            throw new RuntimeException("Error al calcular hash del token", e);
        }
    }

    /**
     * Verifica si un token está revocado
     */
    @Transactional(readOnly = true)
    public boolean estaRevocado(String token) {
        String tokenHash = calcularHashToken(token);
        return tokenRevocadoRepository.existsByTokenHash(tokenHash);
    }

    /**
     * Revoca un token almacenando su hash en la base de datos
     */
    @Transactional
    public void revocarToken(String token, Long usuarioId, Date fechaExpiracion) {
        try {
            String tokenHash = calcularHashToken(token);
            
            // Verificar si ya está revocado
            if (tokenRevocadoRepository.existsByTokenHash(tokenHash)) {
                logger.debug("Token ya estaba revocado: {}", tokenHash.substring(0, 8) + "...");
                return;
            }

            // Convertir Date a LocalDateTime
            LocalDateTime expiraEn = fechaExpiracion != null 
                ? fechaExpiracion.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDateTime()
                : LocalDateTime.now().plusHours(1); // Por defecto, expira en 1 hora

            TokenRevocado tokenRevocado = new TokenRevocado();
            tokenRevocado.setTokenHash(tokenHash);
            tokenRevocado.setUsuarioId(usuarioId);
            tokenRevocado.setExpiraEn(expiraEn);

            tokenRevocadoRepository.save(tokenRevocado);
            logger.info("Token revocado exitosamente para usuario: {}", usuarioId);
        } catch (Exception e) {
            logger.error("Error al revocar token para usuario: {}", usuarioId, e);
            throw new RuntimeException("Error al revocar token", e);
        }
    }

    /**
     * Limpia tokens revocados que ya expiraron (llamado por tarea programada)
     */
    @Transactional
    public void limpiarTokensExpirados() {
        try {
            LocalDateTime ahora = LocalDateTime.now();
            // Contar tokens antes de eliminar para logging
            long tokensAntes = tokenRevocadoRepository.count();
            tokenRevocadoRepository.eliminarTokensExpirados(ahora);
            long tokensDespues = tokenRevocadoRepository.count();
            long eliminados = tokensAntes - tokensDespues;
            
            if (eliminados > 0) {
                logger.info("Se eliminaron {} tokens revocados expirados", eliminados);
            } else {
                logger.debug("No se encontraron tokens revocados expirados para limpiar");
            }
        } catch (Exception e) {
            logger.error("Error al limpiar tokens expirados", e);
        }
    }

    /**
     * Revoca todos los tokens activos de un usuario (útil cuando se cambia contraseña o se desactiva cuenta)
     */
    @Transactional
    public void revocarTodosLosTokensUsuario(Long usuarioId) {
        try {
            LocalDateTime ahora = LocalDateTime.now();
            tokenRevocadoRepository.revocarTodosLosTokensUsuario(usuarioId, ahora);
            logger.info("Todos los tokens del usuario {} han sido revocados", usuarioId);
        } catch (Exception e) {
            logger.error("Error al revocar todos los tokens del usuario: {}", usuarioId, e);
            throw new RuntimeException("Error al revocar tokens del usuario", e);
        }
    }
}

