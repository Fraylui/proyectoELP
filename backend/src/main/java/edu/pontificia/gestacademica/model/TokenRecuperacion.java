package edu.pontificia.gestacademica.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Entidad para almacenar tokens de recuperación de contraseña
 */
@Entity
@Table(name = "tokens_recuperacion", indexes = {
    @Index(name = "idx_token_codigo", columnList = "codigo"),
    @Index(name = "idx_token_usuario", columnList = "usuario_id"),
    @Index(name = "idx_token_expiracion", columnList = "expiracion")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TokenRecuperacion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    
    @Column(nullable = false, unique = true, length = 10)
    private String codigo; // Código de 6 dígitos
    
    @Column(nullable = false)
    private LocalDateTime expiracion; // Fecha de expiración del token
    
    @Column(nullable = false)
    private Boolean usado = false; // Indica si el token ya fue usado
    
    @Column(nullable = false)
    private LocalDateTime fechaCreacion;
    
    @PrePersist
    protected void onCreate() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }
    
    public boolean estaExpirado() {
        return LocalDateTime.now().isAfter(expiracion);
    }
    
    public boolean esValido() {
        return !usado && !estaExpirado();
    }
}
