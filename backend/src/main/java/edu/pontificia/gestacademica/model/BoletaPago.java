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
@Table(name = "boletas_pago", indexes = {
    @Index(name = "idx_boleta_docente", columnList = "docente_id"),
    @Index(name = "idx_boleta_corte", columnList = "corte_pago_id"),
    @Index(name = "idx_boleta_pago", columnList = "pago_id"),
    @Index(name = "idx_boleta_estado", columnList = "estado")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BoletaPago {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 50)
    private String numeroBoleta; // Ej: "BOL-2025-11-001"
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id", nullable = false)
    private Docente docente;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pago_id", nullable = false)
    private Pago pago;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "corte_pago_id", nullable = false)
    private CortePago cortePago;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoBoleta estado = EstadoBoleta.GENERADA;
    
    @Column(nullable = true, length = 500)
    private String archivoPdfUrl; // Ruta al PDF de la boleta (nullable porque se genera después)
    
    @Column(nullable = false)
    private LocalDate fechaGeneracion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generado_por_id", nullable = false)
    private Usuario generadoPor; // Usuario de RRHH
    
    private LocalDateTime fechaEnvioDocente;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enviado_por_id")
    private Usuario enviadoPor; // Usuario de RRHH que envió al docente
    
    private LocalDateTime fechaRecepcionDocente;
    
    @Column(nullable = false)
    private Boolean requiereFirma = true;
    
    @Column(nullable = false)
    private Boolean firmado = false;
    
    private LocalDateTime fechaFirma;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "firmado_por_id")
    private Usuario firmadoPor; // El docente que firmó
    
    @Column(columnDefinition = "TEXT")
    private String observacionDocente; // Observación del docente si no está conforme
    
    @Column(columnDefinition = "TEXT")
    private String respuestaRRHH; // Respuesta de RRHH a la observación
    
    @Column(columnDefinition = "TEXT")
    private String ajusteContabilidad; // Descripción del ajuste realizado por contabilidad
    
    @Column(nullable = false)
    private Integer version = 1; // Versión de la boleta (se incrementa en correcciones)
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "boleta_anterior_id")
    private BoletaPago boletaAnterior; // Referencia a la boleta anterior si hubo corrección
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    public enum EstadoBoleta {
        GENERADA,               // Boleta generada por RRHH
        ENVIADA_DOCENTE,        // Enviada al docente para revisión
        RECIBIDA_DOCENTE,       // Docente recibió la boleta
        FIRMADA,                // Docente firmó la boleta
        OBSERVACION,            // Docente registró observación
        EN_REVISION_RRHH,       // RRHH revisando observación
        EN_REVISION_CONTABILIDAD, // Enviada a contabilidad para ajuste
        CORREGIDA,              // Corregida por contabilidad
        RECHAZADA,              // Docente rechazó la boleta
        CANCELADA               // Boleta cancelada
    }
}

