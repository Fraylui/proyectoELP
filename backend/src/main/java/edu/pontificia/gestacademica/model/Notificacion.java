package edu.pontificia.gestacademica.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones", indexes = {
    @Index(name = "idx_notificacion_destinatario", columnList = "destinatario_id"),
    @Index(name = "idx_notificacion_leido", columnList = "leido"),
    @Index(name = "idx_notificacion_tipo", columnList = "tipo"),
    @Index(name = "idx_notificacion_destinatario_leido", columnList = "destinatario_id,leido"), // Para consultas de no leídas por usuario
    @Index(name = "idx_notificacion_fecha", columnList = "fechaEnvio") // Para ordenar por fecha
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Notificacion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinatario_id", nullable = false)
    private Usuario destinatario;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoNotificacion tipo;
    
    @Column(nullable = false, length = 200)
    private String titulo;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensaje;
    
    @Column(nullable = false)
    private Boolean leido = false;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaEnvio;
    
    private LocalDateTime fechaLeido;
    
    @Column(columnDefinition = "TEXT")
    private String dataAdicional; // JSON con contexto
    
    public enum TipoNotificacion {
        DOCUMENTO,
        TRAMITE,
        PAGO,
        HORARIO,
        SISTEMA
    }
}










