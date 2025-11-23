package edu.pontificia.gestacademica.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.pontificia.gestacademica.model.Auditoria;
import edu.pontificia.gestacademica.model.Usuario;
import edu.pontificia.gestacademica.repository.AuditoriaRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuditoriaService {

    private static final Logger logger = LoggerFactory.getLogger(AuditoriaService.class);

    @Autowired
    private AuditoriaRepository auditoriaRepository;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Método principal para registrar acciones de auditoría
     */
    @Async
    @Transactional
    public void registrarAccion(Usuario usuario, String rol, Auditoria.TipoAccion accion,
                               String entidadAfectada, Long idEntidad, String detalles,
                               String ipAddress, String userAgent, Boolean exitoso, String mensajeError) {
        try {
            // Obtener IP y UserAgent del request actual si no se proporcionan
            if (ipAddress == null || userAgent == null) {
                HttpServletRequest request = obtenerRequestActual();
                if (request != null) {
                    if (ipAddress == null) {
                        ipAddress = obtenerIpCliente(request);
                    }
                    if (userAgent == null) {
                        userAgent = request.getHeader("User-Agent");
                    }
                }
            }

            Auditoria auditoria = new Auditoria();
            auditoria.setUsuario(usuario);
            auditoria.setRol(rol != null ? rol : "SIN_ROL");
            auditoria.setAccion(accion);
            auditoria.setEntidadAfectada(entidadAfectada != null ? entidadAfectada : "Desconocida");
            auditoria.setIdEntidad(idEntidad);
            auditoria.setDetalles(detalles);
            auditoria.setIpAddress(ipAddress);
            auditoria.setUserAgent(userAgent != null && userAgent.length() > 500 ? 
                                   userAgent.substring(0, 500) : userAgent);
            auditoria.setExitoso(exitoso != null ? exitoso : true);
            auditoria.setMensajeError(mensajeError != null && mensajeError.length() > 500 ? 
                                     mensajeError.substring(0, 500) : mensajeError);
            
            auditoriaRepository.save(auditoria);
            logger.debug("Auditoría registrada: {} - {} - {}", accion, entidadAfectada, idEntidad);
        } catch (Exception e) {
            // Log error pero no lanzar excepción para no afectar el flujo principal
            logger.error("Error al registrar auditoría: {} - {} - {}", accion, entidadAfectada, idEntidad, e);
        }
    }

    /**
     * Método simplificado para registrar acciones con menos parámetros
     */
    @Async
    public void registrarAccionSimple(Auditoria.TipoAccion accion, String entidadAfectada, 
                                     Long idEntidad, Map<String, Object> detallesMap) {
        try {
            Usuario usuario = obtenerUsuarioActual();
            String rol = obtenerRolActual();
            String detalles = detallesMap != null ? construirDetallesJSON(detallesMap) : null;
            
            registrarAccion(usuario, rol, accion, entidadAfectada, idEntidad, 
                          detalles, null, null, true, null);
        } catch (Exception e) {
            logger.error("Error al registrar auditoría simple", e);
        }
    }

    /**
     * Registrar acción con cambios antes/después
     */
    @Async
    public void registrarAccionConCambios(Auditoria.TipoAccion accion, String entidadAfectada, 
                                          Long idEntidad, Map<String, Object> valoresAntes, 
                                          Map<String, Object> valoresDespues) {
        try {
            Usuario usuario = obtenerUsuarioActual();
            String rol = obtenerRolActual();
            
            Map<String, Object> detallesMap = new HashMap<>();
            if (valoresAntes != null) {
                detallesMap.put("antes", valoresAntes);
            }
            if (valoresDespues != null) {
                detallesMap.put("despues", valoresDespues);
            }
            detallesMap.put("fecha", LocalDateTime.now().toString());
            
            String detalles = construirDetallesJSON(detallesMap);
            
            registrarAccion(usuario, rol, accion, entidadAfectada, idEntidad, 
                          detalles, null, null, true, null);
        } catch (Exception e) {
            logger.error("Error al registrar auditoría con cambios", e);
        }
    }

    /**
     * Registrar acción fallida
     */
    @Async
    public void registrarAccionFallida(Auditoria.TipoAccion accion, String entidadAfectada, 
                                       Long idEntidad, String mensajeError) {
        try {
            Usuario usuario = obtenerUsuarioActual();
            String rol = obtenerRolActual();
            
            Map<String, Object> detallesMap = new HashMap<>();
            detallesMap.put("error", mensajeError);
            detallesMap.put("fecha", LocalDateTime.now().toString());
            String detalles = construirDetallesJSON(detallesMap);
            
            registrarAccion(usuario, rol, accion, entidadAfectada, idEntidad, 
                          detalles, null, null, false, mensajeError);
        } catch (Exception e) {
            logger.error("Error al registrar auditoría fallida", e);
        }
    }

    /**
     * Construir JSON de detalles desde un Map
     */
    private String construirDetallesJSON(Map<String, Object> detallesMap) {
        try {
            if (detallesMap == null || detallesMap.isEmpty()) {
                return null;
            }
            return objectMapper.writeValueAsString(detallesMap);
        } catch (Exception e) {
            logger.warn("Error al construir JSON de detalles", e);
            return "{\"error\":\"Error al construir detalles\"}";
        }
    }

    /**
     * Obtener usuario actual del contexto de seguridad
     */
    private Usuario obtenerUsuarioActual() {
        try {
            if (SecurityContextHolder.getContext().getAuthentication() != null &&
                SecurityContextHolder.getContext().getAuthentication().getPrincipal() 
                    instanceof edu.pontificia.gestacademica.security.UserPrincipal) {
                edu.pontificia.gestacademica.security.UserPrincipal userPrincipal = 
                    (edu.pontificia.gestacademica.security.UserPrincipal) 
                        SecurityContextHolder.getContext().getAuthentication().getPrincipal();
                return userPrincipal.getId() != null ? 
                    new Usuario() {{ setId(userPrincipal.getId()); }} : null;
            }
        } catch (Exception e) {
            logger.debug("No se pudo obtener usuario actual", e);
        }
        return null;
    }

    /**
     * Obtener rol actual del contexto de seguridad
     */
    private String obtenerRolActual() {
        try {
            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                    .findFirst()
                    .map(a -> a.getAuthority().replace("ROLE_", ""))
                    .orElse("SIN_ROL");
            }
        } catch (Exception e) {
            logger.debug("No se pudo obtener rol actual", e);
        }
        return "ANONIMO";
    }

    /**
     * Obtener request HTTP actual
     */
    private HttpServletRequest obtenerRequestActual() {
        try {
            ServletRequestAttributes attributes = 
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Obtener IP del cliente del request
     */
    private String obtenerIpCliente(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !xForwardedFor.equalsIgnoreCase("unknown")) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !xRealIp.equalsIgnoreCase("unknown")) {
            return xRealIp;
        }
        String xForwarded = request.getHeader("X-Forwarded");
        if (xForwarded != null && !xForwarded.isEmpty() && !xForwarded.equalsIgnoreCase("unknown")) {
            return xForwarded;
        }
        return request.getRemoteAddr();
    }
}




