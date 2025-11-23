package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificacionService {

    private static final Logger logger = LoggerFactory.getLogger(NotificacionService.class);

    @Autowired
    private NotificacionRepository notificacionRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Async
    @Transactional
    public void enviarNotificacionDocumento(Usuario destinatario, Documento documento) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(destinatario);
        notificacion.setTipo(Notificacion.TipoNotificacion.DOCUMENTO);
        notificacion.setTitulo("Nuevo documento recibido");
        notificacion.setMensaje("Has recibido un nuevo documento: " + documento.getTitulo());
        notificacion.setLeido(false);
        notificacion.setFechaEnvio(LocalDateTime.now());
        notificacion = notificacionRepository.save(notificacion);

        // Enviar vía WebSocket
        if (destinatario != null && destinatario.getId() != null) {
            messagingTemplate.convertAndSendToUser(
                    destinatario.getId().toString(),
                    "/queue/documents",
                    notificacion
            );
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionObservacion(Usuario destinatarioRRHH, Documento documento, Docente docente) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(destinatarioRRHH);
        notificacion.setTipo(Notificacion.TipoNotificacion.DOCUMENTO);
        notificacion.setTitulo("Documento observado");
        notificacion.setMensaje("El docente " + docente.getNombreCompleto() + " ha observado el documento: " + documento.getTitulo());
        notificacion.setLeido(false);
        notificacion.setFechaEnvio(LocalDateTime.now());
        notificacion = notificacionRepository.save(notificacion);

        if (destinatarioRRHH != null && destinatarioRRHH.getId() != null) {
            messagingTemplate.convertAndSendToUser(
                    destinatarioRRHH.getId().toString(),
                    "/queue/observations",
                    notificacion
            );
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionTramiteNuevo(Tramite tramite) {
        // Notificar a todos los usuarios de RRHH
        List<Usuario> usuariosRRHH = usuarioRepository.findAll()
                .stream()
                .filter(u -> u.getRoles() != null && u.getRoles().stream()
                        .anyMatch(r -> r.getNombre() != null && r.getNombre().equals(Rol.TipoRol.RRHH)))
                .toList();

        for (Usuario usuario : usuariosRRHH) {
            Notificacion notificacion = new Notificacion();
            notificacion.setDestinatario(usuario);
            notificacion.setTipo(Notificacion.TipoNotificacion.TRAMITE);
            notificacion.setTitulo("Nuevo trámite recibido");
            notificacion.setMensaje("El docente " + tramite.getDocente().getNombreCompleto() + 
                    " ha solicitado un trámite: " + tramite.getTipoTramite().name());
            notificacion.setLeido(false);
            notificacion.setFechaEnvio(LocalDateTime.now());
            notificacion = notificacionRepository.save(notificacion);

            if (usuario != null && usuario.getId() != null) {
                messagingTemplate.convertAndSendToUser(
                        usuario.getId().toString(),
                        "/queue/tramites",
                        notificacion
                );
            }
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionTramiteResuelto(Tramite tramite) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(tramite.getDocente().getUsuario());
        notificacion.setTipo(Notificacion.TipoNotificacion.TRAMITE);
        notificacion.setTitulo("Trámite " + tramite.getEstado().name().toLowerCase());
        
        String mensaje = "Tu trámite de " + tramite.getTipoTramite().name().replace("_", " ").toLowerCase() + 
                " ha sido " + tramite.getEstado().name().toLowerCase().replace("_", " ");
        if (tramite.getRespuesta() != null && !tramite.getRespuesta().isEmpty()) {
            mensaje += ". Respuesta: " + tramite.getRespuesta();
        }
        notificacion.setMensaje(mensaje);
        notificacion.setLeido(false);
        notificacion.setFechaEnvio(LocalDateTime.now());
        notificacion = notificacionRepository.save(notificacion);

        if (tramite != null && tramite.getDocente() != null && 
            tramite.getDocente().getUsuario() != null && 
            tramite.getDocente().getUsuario().getId() != null) {
            messagingTemplate.convertAndSendToUser(
                    tramite.getDocente().getUsuario().getId().toString(),
                    "/queue/tramites",
                    notificacion
            );
        }
    }

    // Método sobrecargado para evitar problemas con lazy loading
    public void enviarNotificacionTramiteResuelto(Long tramiteId, Long docenteUsuarioId, 
                                                   String docenteNombre, String tipoTramite, 
                                                   String estadoTramite, String respuesta) {
        try {
            Usuario docenteUsuario = usuarioRepository.findById(docenteUsuarioId)
                    .orElseThrow(() -> new RuntimeException("Usuario docente no encontrado"));

            Notificacion notificacion = new Notificacion();
            notificacion.setDestinatario(docenteUsuario);
            notificacion.setTipo(Notificacion.TipoNotificacion.TRAMITE);
            
            // Capitalizar el título
            String tituloEstado = estadoTramite.toLowerCase().replace("_", " ");
            tituloEstado = tituloEstado.substring(0, 1).toUpperCase() + tituloEstado.substring(1);
            notificacion.setTitulo("Trámite " + tituloEstado);
            
            // Crear mensaje con la respuesta
            String tipoFormateado = tipoTramite.replace("_", " ").toLowerCase();
            String estadoFormateado = estadoTramite.toLowerCase().replace("_", " ");
            
            String mensaje = "Hola " + docenteNombre + ",\n\n";
            mensaje += "Tu trámite de " + tipoFormateado + " ha sido " + estadoFormateado + ".\n\n";
            if (respuesta != null && !respuesta.trim().isEmpty()) {
                mensaje += "Respuesta:\n" + respuesta;
            }
            
            notificacion.setMensaje(mensaje);
            notificacion.setLeido(false);
            notificacion.setFechaEnvio(LocalDateTime.now());
            notificacion = notificacionRepository.save(notificacion);

            if (docenteUsuarioId != null) {
                messagingTemplate.convertAndSendToUser(
                        docenteUsuarioId.toString(),
                        "/queue/tramites",
                        notificacion
                );
            }
        } catch (Exception e) {
            logger.error("Error al enviar notificación de trámite resuelto: {}", e.getMessage(), e);
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionPermisoNuevo(Permiso permiso) {
        List<Usuario> usuariosAcademica = usuarioRepository.findAll()
                .stream()
                .filter(u -> u.getRoles() != null && u.getRoles().stream()
                        .anyMatch(r -> r.getNombre() != null && r.getNombre().equals(Rol.TipoRol.ACADEMICA)))
                .toList();

        for (Usuario usuario : usuariosAcademica) {
            Notificacion notificacion = new Notificacion();
            notificacion.setDestinatario(usuario);
            notificacion.setTipo(Notificacion.TipoNotificacion.HORARIO);
            notificacion.setTitulo("Nueva solicitud de permiso");
            notificacion.setMensaje("El docente " + permiso.getDocente().getNombreCompleto() + 
                    " ha solicitado un permiso del " + permiso.getFechaInicio() + " al " + permiso.getFechaFin());
            notificacion.setLeido(false);
            notificacion.setFechaEnvio(LocalDateTime.now());
            notificacion = notificacionRepository.save(notificacion);

            messagingTemplate.convertAndSend("/topic/academica/permisos", notificacion);
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionPermisoAprobado(Permiso permiso) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(permiso.getDocente().getUsuario());
        notificacion.setTipo(Notificacion.TipoNotificacion.HORARIO);
        notificacion.setTitulo("Permiso aprobado");
        notificacion.setMensaje("Tu solicitud de permiso del " + permiso.getFechaInicio() + 
                " al " + permiso.getFechaFin() + " ha sido aprobada");
        notificacion.setLeido(false);
        notificacion.setFechaEnvio(LocalDateTime.now());
        notificacion = notificacionRepository.save(notificacion);

        messagingTemplate.convertAndSendToUser(
                permiso.getDocente().getUsuario().getId().toString(),
                "/queue/schedule",
                notificacion
        );
    }

    @Async
    @Transactional
    public void enviarNotificacionPermisoRechazado(Permiso permiso) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(permiso.getDocente().getUsuario());
        notificacion.setTipo(Notificacion.TipoNotificacion.HORARIO);
        notificacion.setTitulo("Permiso rechazado");
        notificacion.setMensaje("Tu solicitud de permiso del " + permiso.getFechaInicio() + 
                " al " + permiso.getFechaFin() + " ha sido rechazada");
        notificacion.setLeido(false);
        notificacion.setFechaEnvio(LocalDateTime.now());
        notificacion = notificacionRepository.save(notificacion);

        messagingTemplate.convertAndSendToUser(
                permiso.getDocente().getUsuario().getId().toString(),
                "/queue/schedule",
                notificacion
        );
    }

    @Async
    @Transactional
    public void enviarNotificacionAsignacionCurso(Usuario destinatario, Curso curso) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(destinatario);
        notificacion.setTipo(Notificacion.TipoNotificacion.HORARIO);
        notificacion.setTitulo("Nueva asignación de curso");
        notificacion.setMensaje("Has sido asignado al curso: " + curso.getNombre() + " (" + curso.getCodigo() + ")");
        notificacion.setLeido(false);
        notificacion.setFechaEnvio(LocalDateTime.now());
        notificacion = notificacionRepository.save(notificacion);

        if (destinatario != null && destinatario.getId() != null) {
            messagingTemplate.convertAndSendToUser(
                    destinatario.getId().toString(),
                    "/queue/schedule",
                    notificacion
            );
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionReasignacion(Usuario docenteOrigen, Usuario docenteDestino, Curso curso) {
        // Notificar al docente origen
        Notificacion notificacionOrigen = new Notificacion();
        notificacionOrigen.setDestinatario(docenteOrigen);
        notificacionOrigen.setTipo(Notificacion.TipoNotificacion.HORARIO);
        notificacionOrigen.setTitulo("Clase reasignada");
        notificacionOrigen.setMensaje("Tu clase del curso " + curso.getNombre() + " ha sido reasignada");
        notificacionOrigen.setLeido(false);
        notificacionOrigen.setFechaEnvio(LocalDateTime.now());
        notificacionRepository.save(notificacionOrigen);

        if (docenteOrigen != null && docenteOrigen.getId() != null) {
            messagingTemplate.convertAndSendToUser(
                    docenteOrigen.getId().toString(),
                    "/queue/schedule",
                    notificacionOrigen
            );
        }

        // Notificar al docente destino
        Notificacion notificacionDestino = new Notificacion();
        notificacionDestino.setDestinatario(docenteDestino);
        notificacionDestino.setTipo(Notificacion.TipoNotificacion.HORARIO);
        notificacionDestino.setTitulo("Nueva asignación de curso");
        notificacionDestino.setMensaje("Has sido reasignado al curso: " + curso.getNombre() + " (" + curso.getCodigo() + ")");
        notificacionDestino.setLeido(false);
        notificacionDestino.setFechaEnvio(LocalDateTime.now());
        notificacionRepository.save(notificacionDestino);

        if (docenteDestino != null && docenteDestino.getId() != null) {
            messagingTemplate.convertAndSendToUser(
                    docenteDestino.getId().toString(),
                    "/queue/schedule",
                    notificacionDestino
            );
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionDocumentoPorVencer(Usuario destinatario, Documento documento) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(destinatario);
        notificacion.setTipo(Notificacion.TipoNotificacion.DOCUMENTO);
        notificacion.setTitulo("Documento próximo a vencer");
        notificacion.setMensaje("El documento '" + documento.getTitulo() + 
                "' vence el " + documento.getFechaLimite() + ". Por favor, revíselo pronto.");
        notificacion.setLeido(false);
        notificacion.setFechaEnvio(LocalDateTime.now());
        notificacion = notificacionRepository.save(notificacion);

        if (destinatario != null && destinatario.getId() != null) {
            messagingTemplate.convertAndSendToUser(
                    destinatario.getId().toString(),
                    "/queue/documents",
                    notificacion
            );
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionTramiteSLA(Usuario destinatarioRRHH, Tramite tramite, int diasTranscurridos) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(destinatarioRRHH);
        notificacion.setTipo(Notificacion.TipoNotificacion.TRAMITE);
        notificacion.setTitulo("Trámite próximo a vencer SLA");
        notificacion.setMensaje("El trámite " + tramite.getTipoTramite().name() + 
                " del docente " + tramite.getDocente().getNombreCompleto() + 
                " lleva " + diasTranscurridos + " días sin resolver.");
        notificacion.setLeido(false);
        notificacion.setFechaEnvio(LocalDateTime.now());
        notificacion = notificacionRepository.save(notificacion);

        if (destinatarioRRHH != null && destinatarioRRHH.getId() != null) {
            messagingTemplate.convertAndSendToUser(
                    destinatarioRRHH.getId().toString(),
                    "/queue/tramites",
                    notificacion
            );
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionRespuestaObservacion(Usuario docente, Documento documento, Usuario rrhhUsuario) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(docente);
        notificacion.setTipo(Notificacion.TipoNotificacion.DOCUMENTO);
        notificacion.setTitulo("Respuesta a tu observación");
        notificacion.setMensaje("RRHH ha respondido a tu observación del documento: " + documento.getTitulo());
        notificacion.setLeido(false);
        notificacion.setFechaEnvio(LocalDateTime.now());
        notificacion = notificacionRepository.save(notificacion);

        if (docente != null && docente.getId() != null) {
            messagingTemplate.convertAndSendToUser(
                    docente.getId().toString(),
                    "/queue/documents",
                    notificacion
            );
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionBoletaGenerada(Usuario docente, BoletaPago boleta) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(docente);
        notificacion.setTipo(Notificacion.TipoNotificacion.DOCUMENTO);
        notificacion.setTitulo("Nueva boleta de pago generada");
        notificacion.setMensaje("Se ha generado tu boleta de pago N° " + boleta.getNumeroBoleta() + 
                " para el periodo correspondiente. Por favor, revisa y firma.");
        notificacion.setLeido(false);
        notificacion.setFechaEnvio(LocalDateTime.now());
        notificacion = notificacionRepository.save(notificacion);

        if (docente != null && docente.getId() != null) {
            messagingTemplate.convertAndSendToUser(
                    docente.getId().toString(),
                    "/queue/payments",
                    notificacion
            );
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionObservacionBoleta(Usuario docente, BoletaPago boleta) {
        List<Usuario> usuariosRRHH = usuarioRepository.findAll()
                .stream()
                .filter(u -> u.getRoles() != null && u.getRoles().stream()
                        .anyMatch(r -> r.getNombre() != null && r.getNombre().equals(Rol.TipoRol.RRHH)))
                .toList();

        for (Usuario usuario : usuariosRRHH) {
            Notificacion notificacion = new Notificacion();
            notificacion.setDestinatario(usuario);
            notificacion.setTipo(Notificacion.TipoNotificacion.DOCUMENTO);
            notificacion.setTitulo("Observación en boleta de pago");
            notificacion.setMensaje("El docente " + boleta.getDocente().getNombreCompleto() + 
                    " ha registrado una observación en la boleta N° " + boleta.getNumeroBoleta());
            notificacion.setLeido(false);
            notificacion.setFechaEnvio(LocalDateTime.now());
            notificacion = notificacionRepository.save(notificacion);

            messagingTemplate.convertAndSendToUser(
                    usuario.getId().toString(),
                    "/queue/payments",
                    notificacion
            );
        }
    }

    @Async
    @Transactional
    public void enviarNotificacionAjusteNecesario(BoletaPago boleta) {
        List<Usuario> usuariosContabilidad = usuarioRepository.findAll()
                .stream()
                .filter(u -> u.getRoles() != null && u.getRoles().stream()
                        .anyMatch(r -> r.getNombre() != null && r.getNombre().equals(Rol.TipoRol.CONTABILIDAD)))
                .toList();

        for (Usuario usuario : usuariosContabilidad) {
            Notificacion notificacion = new Notificacion();
            notificacion.setDestinatario(usuario);
            notificacion.setTipo(Notificacion.TipoNotificacion.DOCUMENTO);
            notificacion.setTitulo("Ajuste necesario en boleta de pago");
            notificacion.setMensaje("Se requiere un ajuste en la boleta N° " + boleta.getNumeroBoleta() + 
                    " del docente " + boleta.getDocente().getNombreCompleto() + 
                    ". Observación: " + (boleta.getObservacionDocente() != null ? 
                    boleta.getObservacionDocente().substring(0, Math.min(100, boleta.getObservacionDocente().length())) : "N/A"));
            notificacion.setLeido(false);
            notificacion.setFechaEnvio(LocalDateTime.now());
            notificacion = notificacionRepository.save(notificacion);

            messagingTemplate.convertAndSendToUser(
                    usuario.getId().toString(),
                    "/queue/payments",
                    notificacion
            );
        }
    }
}

