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
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cortes_pago", indexes = {
    @Index(name = "idx_corte_fecha_inicio", columnList = "fechaInicio"),
    @Index(name = "idx_corte_fecha_fin", columnList = "fechaFin"),
    @Index(name = "idx_corte_tipo", columnList = "tipoCorte")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CortePago {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private LocalDate fechaInicio;
    
    @Column(nullable = false)
    private LocalDate fechaFin;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCorte tipoCorte; // QUINCENAL (15 días) o MENSUAL (30 días)
    
    @Column(nullable = false, length = 100)
    private String nombreCorte; // Ej: "Corte Quincenal 01-15 Nov 2025"
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCorte estado = EstadoCorte.PENDIENTE;
    
    @Column(nullable = true, length = 500)
    private String archivoPdfUrl; // Ruta al PDF generado por contabilidad (nullable porque se genera después)
    
    @Column(columnDefinition = "TEXT")
    private String observacionesContabilidad;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generado_por_id", nullable = false)
    private Usuario generadoPor; // Usuario de contabilidad
    
    @Column(nullable = false)
    private LocalDateTime fechaGeneracion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enviado_por_id")
    private Usuario enviadoPor; // Usuario de contabilidad que envió a RRHH
    
    private LocalDateTime fechaEnvioRRHH;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recibido_por_id")
    private Usuario recibidoPor; // Usuario de RRHH que recibió
    
    private LocalDateTime fechaRecepcionRRHH;
    
    @OneToMany(mappedBy = "cortePago", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BoletaPago> boletas = new ArrayList<>();
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    public enum TipoCorte {
        QUINCENAL, // 15 días
        MENSUAL    // 30 días
    }
    
    public enum EstadoCorte {
        PENDIENTE,              // Creado pero no enviado a RRHH
        ENVIADO_RRHH,           // Enviado a RRHH
        RECIBIDO_RRHH,          // RRHH confirmó recepción
        BOLETAS_GENERADAS,      // RRHH generó todas las boletas
        EN_PROCESO_FIRMA,       // Boletas enviadas a docentes para firma
        COMPLETADO,             // Todas las boletas firmadas
        OBSERVACIONES,          // Hay observaciones de docentes
        CORREGIDO,              // Contabilidad corrigió y reenvió
        CANCELADO               // Corte cancelado
    }
}

