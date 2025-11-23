package edu.pontificia.gestacademica.scheduled;

import edu.pontificia.gestacademica.service.TokenRevocadoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Tarea programada para limpiar tokens revocados que ya expiraron
 * Se ejecuta diariamente a las 2:00 AM
 */
@Component
public class TokenRevocadoCleanupJob {

    private static final Logger logger = LoggerFactory.getLogger(TokenRevocadoCleanupJob.class);

    @Autowired(required = false)
    private TokenRevocadoService tokenRevocadoService;

    /**
     * Limpia tokens revocados que ya expiraron
     * Se ejecuta diariamente a las 2:00 AM
     */
    @Scheduled(cron = "0 0 2 * * ?") // Diariamente a las 2:00 AM
    public void limpiarTokensExpirados() {
        if (tokenRevocadoService == null) {
            logger.debug("TokenRevocadoService no está disponible, saltando limpieza de tokens");
            return;
        }

        try {
            logger.info("Iniciando limpieza de tokens revocados expirados...");
            tokenRevocadoService.limpiarTokensExpirados();
            logger.info("Limpieza de tokens revocados expirados completada");
        } catch (Exception e) {
            logger.error("Error al limpiar tokens revocados expirados", e);
        }
    }
}



