package edu.pontificia.gestacademica.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria", indexes = {
    @Index(name = "idx_auditoria_usuario", columnList = "usuario_id"),
    @Index(name = "idx_auditoria_fecha", columnList = "timestamp"),
    @Index(name = "idx_auditoria_entidad", columnList = "entidadAfectada,idEntidad")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Auditoria {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    
    @Column(length = 50)
    private String rol; // Rol al momento de la acción
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoAccion accion;
    
    @Column(length = 100)
    private String entidadAfectada; // Ejemplo: "Usuario", "Docente", "Curso"
    
    private Long idEntidad;
    
    @Column(columnDefinition = "TEXT")
    private String detalles; // JSON con valores antes/después
    
    @Column(length = 45)
    private String ipAddress;
    
    @Column(length = 500)
    private String userAgent;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;
    
    @Column(nullable = false)
    private Boolean exitoso = true;
    
    @Column(length = 500)
    private String mensajeError;
    
    public enum TipoAccion {
        CREAR,
        LEER,
        ACTUALIZAR,
        ELIMINAR,
        LOGIN,
        LOGOUT,
        MARCAR_ASISTENCIA,
        FIRMAR_DOCUMENTO,
        APROBAR_PAGO,
        RECHAZAR_PAGO,
        MARCAR_PAGADO,
        AJUSTE_PAGO,
        OTRO
    }
}

