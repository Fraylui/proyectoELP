package edu.pontificia.gestacademica.config;

import edu.pontificia.gestacademica.model.Auditoria;
import edu.pontificia.gestacademica.model.Usuario;
import edu.pontificia.gestacademica.repository.UsuarioRepository;
import edu.pontificia.gestacademica.security.UserPrincipal;
import edu.pontificia.gestacademica.service.AuditoriaService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.List;

@Component
public class AuditMiddleware extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(AuditMiddleware.class);

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Endpoints públicos que no deben ser auditados
    private static final List<String> PUBLIC_ENDPOINTS = Arrays.asList(
            "/api/auth/login",
            "/api/auth/refresh",
            "/api/auth/logout",
            "/api/auth/forgot-password",
            "/api/actuator"
    );

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        
        String requestPath = request.getRequestURI();
        
        // Verificar si el endpoint debe ser auditado
        if (shouldSkipAudit(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Wrappers para leer el cuerpo de la petición y respuesta
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = null;
        String rol = "ANONIMO";
        boolean exitoso = false;
        String mensajeError = null;

        try {
            // Ejecutar el filtro chain
            filterChain.doFilter(wrappedRequest, wrappedResponse);
            
            exitoso = wrappedResponse.getStatus() >= 200 && wrappedResponse.getStatus() < 400;

            // Obtener usuario autenticado
            if (authentication != null && authentication.isAuthenticated() 
                    && authentication.getPrincipal() instanceof UserPrincipal) {
                UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
                usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
                rol = authentication.getAuthorities().stream()
                        .findFirst()
                        .map(a -> a.getAuthority().replace("ROLE_", ""))
                        .orElse("SIN_ROL");
            }

        } catch (Exception e) {
            exitoso = false;
            mensajeError = e.getMessage();
            throw e;
        } finally {
            // Registrar auditoría de forma asíncrona
            if (usuario != null || !"ANONIMO".equals(rol)) {
                registrarAuditoria(
                        usuario,
                        rol,
                        request,
                        wrappedRequest,
                        wrappedResponse,
                        exitoso,
                        mensajeError
                );
            }

            // Copiar respuesta al response original
            wrappedResponse.copyBodyToResponse();
        }
    }

    private boolean shouldSkipAudit(String path) {
        return PUBLIC_ENDPOINTS.stream().anyMatch(path::startsWith) ||
               path.contains("/actuator") ||
               path.contains("/swagger") ||
               path.contains("/h2-console");
    }

    private void registrarAuditoria(Usuario usuario, String rol, HttpServletRequest request,
                                    ContentCachingRequestWrapper wrappedRequest,
                                    ContentCachingResponseWrapper wrappedResponse,
                                    boolean exitoso, String mensajeError) {
        try {
            String metodo = request.getMethod();
            String entidadAfectada = extraerEntidad(request.getRequestURI());
            Long idEntidad = extraerIdEntidad(request.getRequestURI());
            
            Auditoria.TipoAccion accion = determinarAccion(metodo);
            
            // Construir detalles JSON
            String detalles = construirDetalles(request, wrappedRequest, wrappedResponse);
            
            String ipAddress = obtenerIpCliente(request);
            String userAgent = request.getHeader("User-Agent");

            auditoriaService.registrarAccion(
                    usuario,
                    rol,
                    accion,
                    entidadAfectada,
                    idEntidad,
                    detalles,
                    ipAddress,
                    userAgent,
                    exitoso,
                    mensajeError
            );
        } catch (Exception e) {
            // No lanzar excepción para no interrumpir el flujo
            logger.error("Error al registrar auditoría en middleware: {}", e.getMessage(), e);
        }
    }

    private Auditoria.TipoAccion determinarAccion(String metodo) {
        return switch (metodo) {
            case "GET" -> Auditoria.TipoAccion.LEER;
            case "POST" -> Auditoria.TipoAccion.CREAR;
            case "PUT", "PATCH" -> Auditoria.TipoAccion.ACTUALIZAR;
            case "DELETE" -> Auditoria.TipoAccion.ELIMINAR;
            default -> Auditoria.TipoAccion.OTRO;
        };
    }

    private String extraerEntidad(String uri) {
        // Extraer el nombre de la entidad de la URI
        // Ejemplo: /api/docente/123 -> "Docente"
        String[] partes = uri.split("/");
        if (partes.length >= 3) {
            String entidad = partes[2];
            return capitalizar(entidad);
        }
        return "Desconocida";
    }

    private Long extraerIdEntidad(String uri) {
        // Extraer el ID de la entidad si existe en la URI
        // Ejemplo: /api/docente/123 -> 123
        String[] partes = uri.split("/");
        if (partes.length >= 4) {
            try {
                return Long.parseLong(partes[3]);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private String capitalizar(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    private String construirDetalles(HttpServletRequest request,
                                     ContentCachingRequestWrapper wrappedRequest,
                                     ContentCachingResponseWrapper wrappedResponse) {
        try {
            StringBuilder detalles = new StringBuilder();
            detalles.append("{");
            detalles.append("\"metodo\":\"").append(request.getMethod()).append("\",");
            detalles.append("\"uri\":\"").append(request.getRequestURI()).append("\",");
            
            if (wrappedRequest.getContentLength() > 0) {
                detalles.append("\"requestBody\":\"").append(getContentAsString(wrappedRequest.getContentAsByteArray())).append("\",");
            }
            
            detalles.append("\"status\":").append(wrappedResponse.getStatus());
            detalles.append("}");
            
            return detalles.toString();
        } catch (Exception e) {
            return "{\"error\":\"Error al construir detalles\"}";
        }
    }

    private String getContentAsString(byte[] content) {
        try {
            String contentEncoding = "UTF-8";
            return new String(content, contentEncoding);
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    private String obtenerIpCliente(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}

