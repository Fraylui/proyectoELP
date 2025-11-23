package edu.pontificia.gestacademica.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.pontificia.gestacademica.dto.CrearTramiteRequest;
import edu.pontificia.gestacademica.dto.ResponderTramiteRequest;
import edu.pontificia.gestacademica.dto.TramiteDTO;
import edu.pontificia.gestacademica.exception.*;
import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TramiteService {

    private static final Logger logger = LoggerFactory.getLogger(TramiteService.class);

    @Autowired
    private TramiteRepository tramiteRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private NotificacionService notificacionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Transactional
    public TramiteDTO crearTramite(CrearTramiteRequest request) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new UsuarioNotFoundException(userPrincipal.getId()));

        if (usuario.getDocente() == null) {
            throw new UsuarioNoEsDocenteException(userPrincipal.getId());
        }

        Docente docente = usuario.getDocente();

        Tramite tramite = new Tramite();
        tramite.setDocente(docente);
        tramite.setTipoTramite(Tramite.TipoTramite.valueOf(request.getTipoTramite()));
        tramite.setDescripcion(request.getDescripcion());
        tramite.setPrioridad(Tramite.Prioridad.valueOf(request.getPrioridad()));
        tramite.setEstado(Tramite.EstadoTramite.NUEVO);
        tramite.setFechaSolicitud(LocalDateTime.now());

        try {
            if (request.getDocumentosAdjuntos() != null && !request.getDocumentosAdjuntos().isEmpty()) {
                tramite.setDocumentosAdjuntos(objectMapper.writeValueAsString(request.getDocumentosAdjuntos()));
            }
        } catch (Exception e) {
            tramite.setDocumentosAdjuntos("[]");
        }

        tramite = tramiteRepository.save(tramite);

        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.CREAR,
                "Tramite",
                tramite.getId(),
                null,
                null,
                null,
                true,
                null
        );

        // Notificar a RRHH
        notificacionService.enviarNotificacionTramiteNuevo(tramite);

        return convertirADTO(tramite);
    }

    @Transactional
    public TramiteDTO responderTramite(Long tramiteId, ResponderTramiteRequest request) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Cargar el trámite con sus relaciones usando una consulta que las incluya
        Tramite tramite = tramiteRepository.findById(tramiteId)
                .orElseThrow(() -> new TramiteNotFoundException(tramiteId));

        // Forzar carga de relaciones lazy dentro de la transacción
        Docente docente = tramite.getDocente();
        Usuario docenteUsuario = docente.getUsuario();
        
        // Acceder a propiedades para forzar carga
        docenteUsuario.getEmail();
        docente.getNombreCompleto();

        tramite.setAtendidoPor(usuario);
        tramite.setFechaRespuesta(LocalDateTime.now());
        tramite.setRespuesta(request.getRespuesta());
        tramite.setEstado(Tramite.EstadoTramite.valueOf(request.getEstadoFinal()));

        // Calcular tiempo de respuesta
        Duration duracion = Duration.between(tramite.getFechaSolicitud(), tramite.getFechaRespuesta());
        tramite.setTiempoRespuesta(duracion.toMinutes());

        try {
            if (request.getDocumentosAdjuntos() != null && !request.getDocumentosAdjuntos().isEmpty()) {
                // Agregar a documentos existentes
                List<String> documentosExistentes = obtenerDocumentosAdjuntos(tramite);
                documentosExistentes.addAll(request.getDocumentosAdjuntos());
                tramite.setDocumentosAdjuntos(objectMapper.writeValueAsString(documentosExistentes));
            }
        } catch (Exception e) {
            // Ignorar error
        }

        tramite = tramiteRepository.save(tramite);

        // Guardar datos para la notificación antes de que termine la transacción
        // (forzar carga dentro de la transacción)
        Long docenteUsuarioId = docenteUsuario.getId();
        String docenteNombre = docente.getNombreCompleto();
        String tipoTramiteStr = tramite.getTipoTramite().name();
        String estadoTramiteStr = tramite.getEstado().name();
        String respuestaStr = tramite.getRespuesta();

        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.ACTUALIZAR,
                "Tramite",
                tramiteId,
                null,
                null,
                null,
                true,
                null
        );

        // Convertir a DTO antes de enviar notificación (evita problemas con lazy loading)
        TramiteDTO tramiteDTO = convertirADTO(tramite);

        // Enviar notificación de forma asíncrona usando el método sobrecargado
        // que no requiere el objeto Tramite (evita problemas con lazy loading)
        try {
            notificacionService.enviarNotificacionTramiteResuelto(
                tramiteId,
                docenteUsuarioId,
                docenteNombre,
                tipoTramiteStr,
                estadoTramiteStr,
                respuestaStr
            );
        } catch (Exception e) {
            logger.warn("Error al enviar notificación (no crítico): {}", e.getMessage(), e);
            // No fallar la operación si la notificación falla
        }

        return tramiteDTO;
    }

    @Transactional
    public TramiteDTO atenderTramite(Long tramiteId) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Tramite tramite = tramiteRepository.findById(tramiteId)
                .orElseThrow(() -> new TramiteNotFoundException(tramiteId));

        tramite.setAtendidoPor(usuario);
        tramite.setEstado(Tramite.EstadoTramite.EN_REVISION);
        tramite = tramiteRepository.save(tramite);

        return convertirADTO(tramite);
    }

    @Transactional(readOnly = true)
    public TramiteDTO obtenerTramitePorId(Long tramiteId) {
        Tramite tramite = tramiteRepository.findById(tramiteId)
                .orElseThrow(() -> new TramiteNotFoundException(tramiteId));
        
        // Verificar que el trámite pertenece al docente autenticado
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }
        
        if (!tramite.getDocente().getId().equals(usuario.getDocente().getId())) {
            throw new OperacionNoPermitidaException("No tienes permiso para ver este trámite");
        }
        
        return convertirADTO(tramite);
    }

    @Transactional(readOnly = true)
    public TramiteDTO obtenerTramitePorIdParaRRHH(Long tramiteId) {
        // Método sin restricciones para RRHH
        Tramite tramite = tramiteRepository.findById(tramiteId)
                .orElseThrow(() -> new TramiteNotFoundException(tramiteId));
        
        return convertirADTO(tramite);
    }

    @Transactional(readOnly = true)
    public List<TramiteDTO> obtenerTramitesDocente(Long docenteId) {
        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new DocenteNotFoundException(docenteId));

        List<Tramite> tramites = tramiteRepository.findByDocente(docente);
        return tramites.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TramiteDTO> obtenerTramitesDocenteAutenticado() {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new UsuarioNotFoundException(userPrincipal.getId()));

        if (usuario.getDocente() == null) {
            throw new UsuarioNoEsDocenteException(userPrincipal.getId());
        }

        return obtenerTramitesDocente(usuario.getDocente().getId());
    }

    @Transactional(readOnly = true)
    public List<TramiteDTO> obtenerTramitesNuevos() {
        List<Tramite> tramites = tramiteRepository.findByEstado(Tramite.EstadoTramite.NUEVO);
        return tramites.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TramiteDTO> obtenerTramitesRRHH() {
        // Optimizado: Usar método con filtros en BD (sin filtros = todos los trámites)
        // El ordenamiento se hace en la query SQL con ORDER BY
        List<Tramite> tramites = tramiteRepository.findWithFilters(null, null);
        
        return tramites.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<TramiteDTO> obtenerTramitesParaRRHH(String estado, Long atendidoPorId) {
        // Optimizado: Filtrar en la base de datos en lugar de cargar todo en memoria
        Tramite.EstadoTramite estadoEnum = null;
        if (estado != null && !estado.isEmpty()) {
            try {
                estadoEnum = Tramite.EstadoTramite.valueOf(estado);
            } catch (IllegalArgumentException e) {
                // Si el estado no es válido, continuar sin filtrar por estado
            }
        }
        
        List<Tramite> tramites = tramiteRepository.findWithFilters(estadoEnum, atendidoPorId);
        
        return tramites.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    private List<String> obtenerDocumentosAdjuntos(Tramite tramite) {
        try {
            if (tramite.getDocumentosAdjuntos() != null && !tramite.getDocumentosAdjuntos().isEmpty()) {
                return objectMapper.readValue(tramite.getDocumentosAdjuntos(), new TypeReference<List<String>>() {});
            }
        } catch (Exception e) {
            // Ignorar error
        }
        return new ArrayList<>();
    }

    private TramiteDTO convertirADTO(Tramite tramite) {
        TramiteDTO dto = new TramiteDTO();
        dto.setId(tramite.getId());
        dto.setDocenteId(tramite.getDocente().getId());
        dto.setDocenteNombre(tramite.getDocente().getNombreCompleto());
        dto.setTipoTramite(tramite.getTipoTramite().name());
        dto.setDescripcion(tramite.getDescripcion());
        dto.setPrioridad(tramite.getPrioridad().name());
        dto.setEstado(tramite.getEstado().name());
        dto.setFechaSolicitud(tramite.getFechaSolicitud());
        
        if (tramite.getAtendidoPor() != null) {
            dto.setAtendidoPorId(tramite.getAtendidoPor().getId());
            dto.setAtendidoPorNombre(tramite.getAtendidoPor().getEmail());
        }
        
        dto.setFechaRespuesta(tramite.getFechaRespuesta());
        dto.setRespuesta(tramite.getRespuesta());
        dto.setDocumentosAdjuntos(obtenerDocumentosAdjuntos(tramite));
        dto.setTiempoRespuesta(tramite.getTiempoRespuesta());
        
        return dto;
    }
}

