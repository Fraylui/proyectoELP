package edu.pontificia.gestacademica.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tramites", indexes = {
    @Index(name = "idx_tramite_docente", columnList = "docente_id"),
    @Index(name = "idx_tramite_estado", columnList = "estado"),
    @Index(name = "idx_tramite_prioridad", columnList = "prioridad")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Tramite {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id", nullable = false)
    private Docente docente;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoTramite tipoTramite;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Prioridad prioridad = Prioridad.MEDIA;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoTramite estado = EstadoTramite.NUEVO;
    
    @Column(nullable = false)
    private LocalDateTime fechaSolicitud;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atendido_por_id")
    private Usuario atendidoPor;
    
    private LocalDateTime fechaRespuesta;
    
    @Column(columnDefinition = "TEXT")
    private String respuesta;
    
    @Column(columnDefinition = "TEXT")
    private String documentosAdjuntos; // JSON array de URLs
    
    private Long tiempoRespuesta; // En minutos
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    public enum TipoTramite {
        CONSTANCIA_TRABAJO,
        CERTIFICADO_PAGOS,
        SOLICITUD_VACACIONES,
        CAMBIO_HORARIO,
        PERMISO_ESPECIAL,
        RECLAMO_PAGO,
        OTRO
    }
    
    public enum Prioridad {
        BAJA,
        MEDIA,
        ALTA,
        URGENTE
    }
    
    public enum EstadoTramite {
        NUEVO,
        EN_REVISION,
        REQUIERE_INFO,
        RESUELTO,
        RECHAZADO
    }
}












