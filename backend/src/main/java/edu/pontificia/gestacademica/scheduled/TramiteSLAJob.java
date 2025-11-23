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

import java.time.LocalDateTime;
import java.util.List;

@Component
public class TramiteSLAJob {

    private static final Logger logger = LoggerFactory.getLogger(TramiteSLAJob.class);

    @Autowired
    private TramiteRepository tramiteRepository;

    @Autowired
    private ConfiguracionSistemaRepository configuracionSistemaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private NotificacionService notificacionService;

    /**
     * Job que se ejecuta diariamente a las 8:00 AM
     * Monitorea trámites cercanos a vencer SLA y envía alertas
     */
    @Scheduled(cron = "0 0 8 * * ?")
    @Transactional
    public void monitorearSLATramites() {
        // Obtener días de SLA (por defecto 5 días)
        int diasSLA = configuracionSistemaRepository
                .findByClave("DIAS_SLA_TRAMITES")
                .map(config -> Integer.parseInt(config.getValor()))
                .orElse(5);

        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime fechaLimiteSLA = ahora.minusDays(diasSLA);

        // Obtener trámites que están cerca de vencer el SLA
        List<Tramite> tramitesPendientes = tramiteRepository.findAll()
                .stream()
                .filter(t -> t.getEstado() == Tramite.EstadoTramite.NUEVO || 
                            t.getEstado() == Tramite.EstadoTramite.EN_REVISION)
                .filter(t -> t.getFechaSolicitud().isBefore(fechaLimiteSLA))
                .toList();

        // Obtener usuarios de RRHH para notificar
        List<Usuario> usuariosRRHH = usuarioRepository.findAll()
                .stream()
                .filter(u -> u.getRoles().stream()
                        .anyMatch(r -> r.getNombre() == Rol.TipoRol.RRHH))
                .toList();

        int alertasEnviadas = 0;
        for (Tramite tramite : tramitesPendientes) {
            long diasTranscurridos = java.time.Duration.between(
                    tramite.getFechaSolicitud(), ahora).toDays();

            // Alertar si falta 1 día o menos para vencer SLA
            if (diasTranscurridos >= (diasSLA - 1)) {
                for (Usuario usuarioRRHH : usuariosRRHH) {
                    notificacionService.enviarNotificacionTramiteSLA(
                            usuarioRRHH, tramite, (int) diasTranscurridos);
                    alertasEnviadas++;
                }
            }
        }

        logger.info("Job de monitoreo de SLA ejecutado: {} alertas enviadas para {} trámites", 
                alertasEnviadas, tramitesPendientes.size());
    }
}










