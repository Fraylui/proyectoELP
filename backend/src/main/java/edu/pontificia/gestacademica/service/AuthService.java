package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.dto.AuthResponse;
import edu.pontificia.gestacademica.dto.LoginRequest;
import edu.pontificia.gestacademica.model.Auditoria;
import edu.pontificia.gestacademica.model.Usuario;
import edu.pontificia.gestacademica.repository.UsuarioRepository;
import edu.pontificia.gestacademica.security.JwtTokenProvider;
import edu.pontificia.gestacademica.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired(required = false)
    private TokenRevocadoService tokenRevocadoService;

    @Transactional
    public AuthResponse authenticateUser(LoginRequest loginRequest, HttpServletRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        String accessToken = tokenProvider.generateToken(authentication);
        String refreshToken = tokenProvider.generateRefreshToken(loginRequest.getEmail());

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Actualizar último acceso
        usuario.setUltimoAcceso(LocalDateTime.now());
        usuario.setIpUltimoAcceso(getClientIpAddress(request));
        usuarioRepository.save(usuario);

        // Registrar en auditoría
        Long usuarioId = usuario.getId();
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.LOGIN,
                "Usuario",
                usuarioId,
                null,
                getClientIpAddress(request),
                request.getHeader("User-Agent"),
                true,
                null
        );

        // Asegurar que los roles se retornen sin prefijo ROLE_
        Set<String> roles = usuario.getRoles().stream()
                .map(rol -> {
                    String nombreRol = rol.getNombre().name();
                    // Asegurar que no tenga prefijo ROLE_
                    return nombreRol.startsWith("ROLE_") 
                        ? nombreRol.substring(5) 
                        : nombreRol;
                })
                .collect(Collectors.toSet());

        String nombre = usuario.getDocente() != null 
                ? usuario.getDocente().getNombreCompleto() 
                : usuario.getEmail();

        return new AuthResponse(accessToken, refreshToken, usuario.getId(), usuario.getEmail(), nombre, roles);
    }

    @Transactional
    public AuthResponse refreshToken(String refreshTokenString) {
        if (!tokenProvider.validateToken(refreshTokenString)) {
            throw new RuntimeException("Refresh token inválido o expirado");
        }

        String email = tokenProvider.getUsernameFromToken(refreshTokenString);
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!usuario.getActivo()) {
            throw new RuntimeException("Usuario inactivo");
        }

        // Crear nueva autenticación para generar nuevo access token
        UserPrincipal userPrincipal = UserPrincipal.create(usuario);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userPrincipal, null, userPrincipal.getAuthorities());

        String newAccessToken = tokenProvider.generateToken(authentication);
        String newRefreshToken = tokenProvider.generateRefreshToken(email);

        // Asegurar que los roles se retornen sin prefijo ROLE_
        Set<String> roles = usuario.getRoles().stream()
                .map(rol -> {
                    String nombreRol = rol.getNombre().name();
                    // Asegurar que no tenga prefijo ROLE_
                    return nombreRol.startsWith("ROLE_") 
                        ? nombreRol.substring(5) 
                        : nombreRol;
                })
                .collect(Collectors.toSet());

        String nombre = usuario.getDocente() != null 
                ? usuario.getDocente().getNombreCompleto() 
                : usuario.getEmail();

        return new AuthResponse(newAccessToken, newRefreshToken, usuario.getId(), usuario.getEmail(), nombre, roles);
    }

    @Transactional
    public void logout(Long usuarioId, String token) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        // Revocar el token si el servicio está disponible y se proporcionó un token
        if (tokenRevocadoService != null && token != null && !token.isEmpty()) {
            try {
                // Obtener la fecha de expiración del token
                Date fechaExpiracion = tokenProvider.getExpirationDateFromToken(token);
                tokenRevocadoService.revocarToken(token, usuarioId, fechaExpiracion);
            } catch (Exception e) {
                // Si hay error al revocar el token, loguear pero continuar con el logout
                org.slf4j.LoggerFactory.getLogger(AuthService.class)
                    .warn("No se pudo revocar el token durante logout para usuario: {}", usuarioId, e);
            }
        }
        
        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.LOGOUT,
                "Usuario",
                usuarioId,
                null,
                null,
                null,
                true,
                null
        );
    }
    
    /**
     * Sobrecarga para compatibilidad con código existente que no pasa el token
     */
    @Transactional
    public void logout(Long usuarioId) {
        logout(usuarioId, null);
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

