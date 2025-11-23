package edu.pontificia.gestacademica.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.stream.Collectors;

@Component
public class JwtTokenProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);
    private static final String DEFAULT_SECRET = "escuela_pontificia_secret_key_2025_super_segura_para_jwt_tokens";

    @Value("${jwt.secret}")
    private String jwtSecret;

    private final Environment environment;
    
    @Autowired(required = false)
    private edu.pontificia.gestacademica.service.TokenRevocadoService tokenRevocadoService;

    public JwtTokenProvider(Environment environment) {
        this.environment = environment;
    }

    @PostConstruct
    private void validateJwtSecret() {
        // Verificar que en producción se use variable de entorno
        String[] activeProfiles = environment.getActiveProfiles();
        boolean isProduction = activeProfiles.length > 0 && 
                              (activeProfiles[0].equals("prod") || activeProfiles[0].equals("production"));
        
        if (isProduction && (jwtSecret == null || jwtSecret.equals(DEFAULT_SECRET))) {
            String errorMsg = "ERROR CRÍTICO: JWT_SECRET debe estar configurado como variable de entorno en producción. " +
                            "No se puede usar el valor por defecto en producción.";
            logger.error("========================================");
            logger.error(errorMsg);
            logger.error("========================================");
            throw new IllegalStateException(errorMsg);
        }
        
        if (jwtSecret == null || jwtSecret.length() < 32) {
            String warningMsg = "ADVERTENCIA: JWT secret debe tener al menos 32 caracteres para mayor seguridad.";
            logger.warn(warningMsg);
        }
    }

    @Value("${jwt.expiration}")
    private long jwtExpirationInMs;

    @Value("${jwt.refresh-expiration}")
    private long jwtRefreshExpirationInMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Authentication authentication) {
        String username = authentication.getName();
        String authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

        return Jwts.builder()
                .subject(username)
                .claim("authorities", authorities)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    public String generateRefreshToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtRefreshExpirationInMs);

        return Jwts.builder()
                .subject(username)
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }

    /**
     * Obtiene la fecha de expiración del token
     */
    public Date getExpirationDateFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getExpiration();
    }

    public boolean validateToken(String authToken) {
        try {
            // Primero validar que el token sea válido estructuralmente
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(authToken);
            
            // Luego verificar si está revocado (solo si el servicio está disponible)
            if (tokenRevocadoService != null && tokenRevocadoService.estaRevocado(authToken)) {
                logger.debug("Token revocado detectado");
                return false;
            }
            
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}










