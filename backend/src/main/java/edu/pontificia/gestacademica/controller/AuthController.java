package edu.pontificia.gestacademica.controller;

import edu.pontificia.gestacademica.dto.ApiResponse;
import edu.pontificia.gestacademica.dto.AuthResponse;
import edu.pontificia.gestacademica.dto.ForgotPasswordRequest;
import edu.pontificia.gestacademica.dto.LoginRequest;
import edu.pontificia.gestacademica.dto.RefreshTokenRequest;
import edu.pontificia.gestacademica.dto.ResetPasswordRequest;
import edu.pontificia.gestacademica.security.UserPrincipal;
import edu.pontificia.gestacademica.service.AuthService;
import edu.pontificia.gestacademica.service.RecuperacionContraseñaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @Autowired
    private RecuperacionContraseñaService recuperacionContraseñaService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> authenticateUser(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest request) {
        
        try {
            AuthResponse response = authService.authenticateUser(loginRequest, request);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (org.springframework.security.authentication.BadCredentialsException e) {
            logger.warn("Intento de login fallido para email: {}", loginRequest.getEmail());
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Credenciales inválidas", "AUTH_001"));
        } catch (org.springframework.security.authentication.DisabledException e) {
            logger.warn("Intento de login para usuario inactivo: {}", loginRequest.getEmail());
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Usuario inactivo. Contacte al administrador.", "AUTH_002"));
        } catch (org.springframework.security.authentication.LockedException e) {
            logger.warn("Intento de login para usuario bloqueado: {}", loginRequest.getEmail());
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Usuario bloqueado. Contacte al administrador.", "AUTH_003"));
        } catch (Exception e) {
            logger.error("Error inesperado en login para email: {}", loginRequest.getEmail(), e);
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al procesar la solicitud. Intente más tarde.", "AUTH_999"));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest refreshRequest) {
        
        try {
            AuthResponse response = authService.refreshToken(refreshRequest.getRefreshToken());
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (RuntimeException e) {
            logger.warn("Error al refrescar token: {}", e.getMessage());
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Token inválido o expirado", "AUTH_004"));
        } catch (Exception e) {
            logger.error("Error inesperado al refrescar token", e);
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al procesar la solicitud", "AUTH_005"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpServletRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
                UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
                
                // Extraer el token del header Authorization
                String bearerToken = request.getHeader("Authorization");
                String token = null;
                if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
                    token = bearerToken.substring(7);
                }
                
                // Llamar al servicio de logout con el token para invalidarlo
                authService.logout(userPrincipal.getId(), token);
                SecurityContextHolder.clearContext();
            }
            return ResponseEntity.ok(ApiResponse.success("Sesión cerrada exitosamente"));
        } catch (Exception e) {
            logger.error("Error al cerrar sesión", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al cerrar sesión", "AUTH_003"));
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        try {
            recuperacionContraseñaService.solicitarRecuperacionContraseña(request.getEmail());
            // Por seguridad, siempre retornamos éxito aunque el email no exista
            // El código se genera y se muestra en consola si el email no está configurado
            return ResponseEntity.ok(ApiResponse.success("Si el email existe, recibirás instrucciones para recuperar tu contraseña. Revisa la consola del servidor si el email no está configurado."));
        } catch (RuntimeException e) {
            // Si el email no existe, no retornamos error por seguridad
            if (e.getMessage() != null && e.getMessage().contains("No existe un usuario con ese email")) {
                return ResponseEntity.ok(ApiResponse.success("Si el email existe, recibirás instrucciones para recuperar tu contraseña"));
            }
            // Para otros errores, también retornamos éxito pero logueamos
            logger.error("Error en recuperación de contraseña: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResponse.success("Si el email existe, recibirás instrucciones para recuperar tu contraseña"));
        } catch (Exception e) {
            // Por seguridad, siempre retornamos éxito aunque haya un error
            logger.error("Error inesperado en recuperación de contraseña: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResponse.success("Si el email existe, recibirás instrucciones para recuperar tu contraseña"));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        try {
            // Validar que las contraseñas coincidan
            if (!request.getNuevaPassword().equals(request.getConfirmarPassword())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Las contraseñas no coinciden", "AUTH_004"));
            }

            // Validar código y resetear contraseña
            recuperacionContraseñaService.resetearContraseña(request.getCodigo(), request.getNuevaPassword());
            
            return ResponseEntity.ok(ApiResponse.success("Contraseña actualizada exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), "AUTH_005"));
        }
    }
}

