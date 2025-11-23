package edu.pontificia.gestacademica.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Servicio para el envío de emails
 */
@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.from:no-reply@escuelapontificia.edu}")
    private String fromEmail;

    @Value("${app.email.enabled:true}")
    private boolean emailEnabled;

    /**
     * Envía un email simple
     */
    public void enviarEmail(String to, String subject, String body) {
        if (!emailEnabled || mailSender == null) {
            logger.info("========================================");
            logger.info("EMAIL DESHABILITADO - Email que se enviaría:");
            logger.info("========================================");
            logger.info("To: {}", to);
            logger.info("Subject: {}", subject);
            logger.info("Body: {}", body);
            logger.info("========================================");
            logger.info("NOTA: Para habilitar el envío de emails, configure las propiedades de email en application.properties");
            logger.info("========================================");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            logger.info("Email enviado exitosamente a: {}", to);
        } catch (Exception e) {
            logger.error("========================================");
            logger.error("ERROR AL ENVIAR EMAIL:");
            logger.error("To: {}", to);
            logger.error("Error: {}", e.getMessage(), e);
            logger.error("========================================");
            // No lanzar excepción para que el flujo continúe
        }
    }

    /**
     * Envía email de recuperación de contraseña
     */
    public void enviarEmailRecuperacionContraseña(String to, String codigo) {
        String subject = "Recuperación de Contraseña - Escuela Pontificia";
        String body = "Estimado usuario,\n\n" +
                "Has solicitado recuperar tu contraseña. Tu código de recuperación es:\n\n" +
                "CÓDIGO: " + codigo + "\n\n" +
                "Este código expirará en 15 minutos.\n\n" +
                "Si no solicitaste este cambio, ignora este email.\n\n" +
                "Saludos,\n" +
                "Equipo de Escuela Pontificia";

        enviarEmail(to, subject, body);
    }

    /**
     * Envía email de confirmación de cambio de contraseña
     */
    public void enviarEmailConfirmacionCambioContraseña(String to) {
        String subject = "Contraseña Actualizada - Escuela Pontificia";
        String body = "Estimado usuario,\n\n" +
                "Tu contraseña ha sido actualizada exitosamente.\n\n" +
                "Si no realizaste este cambio, por favor contacta al administrador inmediatamente.\n\n" +
                "Saludos,\n" +
                "Equipo de Escuela Pontificia";

        enviarEmail(to, subject, body);
    }
}
