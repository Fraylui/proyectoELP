package edu.pontificia.gestacademica.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entidad para almacenar tokens JWT revocados
 * Permite invalidar tokens antes de su expiración natural
 */
@Entity
@Table(name = "tokens_revocados", indexes = {
    @Index(name = "idx_token_revocado_hash", columnList = "tokenHash", unique = true),
    @Index(name = "idx_token_revocado_usuario", columnList = "usuarioId"),
    @Index(name = "idx_token_revocado_expiracion", columnList = "expiraEn")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TokenRevocado {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash; // SHA-256 del token completo para evitar almacenar el token
    
    @Column(nullable = false)
    private Long usuarioId;
    
    @Column(nullable = false)
    private LocalDateTime expiraEn; // Fecha de expiración del token
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaRevocacion;
    
    /**
     * Verifica si el token revocado aún está dentro de su periodo de validez original
     */
    public boolean estaExpirado() {
        return LocalDateTime.now().isAfter(expiraEn);
    }
}



