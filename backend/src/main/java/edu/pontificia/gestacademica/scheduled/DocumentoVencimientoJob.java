package edu.pontificia.gestacademica.scheduled;

import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.service.NotificacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class DocumentoVencimientoJob {

    private static final Logger logger = LoggerFactory.getLogger(DocumentoVencimientoJob.class);

    @Autowired
    private DocumentoRepository documentoRepository;

    @Autowired
    private DocumentoDestinatarioRepository documentoDestinatarioRepository;

    @Autowired
    private NotificacionService notificacionService;

    /**
     * Job que se ejecuta diariamente a las 9:00 AM
     * Envía alertas de documentos próximos a vencer (3 días antes)
     */
    @Scheduled(cron = "0 0 9 * * ?")
    @Transactional
    public void verificarDocumentosPorVencer() {
        LocalDate hoy = LocalDate.now();
        LocalDate fechaLimite = hoy.plusDays(3); // 3 días en el futuro

        // Obtener documentos que vencen en los próximos 3 días
        List<Documento> documentos = documentoRepository.findAll()
                .stream()
                .filter(d -> d.getFechaLimite() != null)
                .filter(d -> !d.getFechaLimite().isBefore(hoy))
                .filter(d -> !d.getFechaLimite().isAfter(fechaLimite))
                .filter(d -> d.getEstado() != Documento.EstadoDocumento.FIRMADO)
                .filter(d -> d.getEstado() != Documento.EstadoDocumento.VENCIDO)
                .toList();

        int notificacionesEnviadas = 0;
        for (Documento documento : documentos) {
            // Obtener destinatarios que aún no han firmado
            List<DocumentoDestinatario> destinatarios = documentoDestinatarioRepository
                    .findByDocumento(documento);

            for (DocumentoDestinatario destinatario : destinatarios) {
                if (!destinatario.getFirmado()) {
                    // Enviar notificación al docente
                    notificacionService.enviarNotificacionDocumentoPorVencer(
                            destinatario.getDocente().getUsuario(), documento);
                    notificacionesEnviadas++;
                }
            }

            // Si está cerca de vencer (mañana), cambiar estado a VENCIDO
            if (documento.getFechaLimite().isBefore(hoy.plusDays(2)) && 
                documento.getFechaLimite().isAfter(hoy)) {
                documento.setEstado(Documento.EstadoDocumento.VENCIDO);
                documentoRepository.save(documento);
            }
        }

        logger.info("Job de documentos por vencer ejecutado: {} notificaciones enviadas", notificacionesEnviadas);
    }
}










