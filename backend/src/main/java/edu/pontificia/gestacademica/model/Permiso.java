package edu.pontificia.gestacademica.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "permisos", indexes = {
    @Index(name = "idx_permiso_docente", columnList = "docente_id"),
    @Index(name = "idx_permiso_estado", columnList = "estado"),
    @Index(name = "idx_permiso_docente_estado", columnList = "docente_id,estado"), // Para búsquedas de permisos por docente y estado
    @Index(name = "idx_permiso_fechas", columnList = "fechaInicio,fechaFin") // Para consultas de permisos activos en un rango de fechas
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Permiso {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id", nullable = false)
    private Docente docente;
    
    @Column(nullable = false)
    private LocalDate fechaInicio;
    
    @Column(nullable = false)
    private LocalDate fechaFin;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String motivo;
    
    @Column(columnDefinition = "TEXT")
    private String detalles;
    
    @Column(length = 500)
    private String archivoAdjunto;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPermiso estado = EstadoPermiso.PENDIENTE;
    
    @Column(nullable = false)
    private LocalDateTime fechaSolicitud;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "revisado_por_id")
    private Usuario revisadoPor;
    
    private LocalDateTime fechaRevision;
    
    @Column(columnDefinition = "TEXT")
    private String observaciones;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    public enum EstadoPermiso {
        PENDIENTE,
        APROBADO,
        RECHAZADO
    }
}










