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
@Table(name = "documentos", indexes = {
    @Index(name = "idx_documento_estado", columnList = "estado"),
    @Index(name = "idx_documento_tipo", columnList = "tipoDocumento")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Documento {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String titulo;
    
    @Column(columnDefinition = "TEXT")
    private String descripcion;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDocumento tipoDocumento;
    
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT true")
    private Boolean requiereFirma = true; // Según base legal: algunos documentos requieren firma, otros no
    
    @Column(nullable = false, length = 500)
    private String archivoUrl;
    
    @Column(nullable = false, length = 64)
    private String hashSHA256; // Para validación de integridad
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enviado_por_id", nullable = false)
    private Usuario enviadoPor;
    
    @Column(nullable = false)
    private LocalDateTime fechaEnvio;
    
    private LocalDate fechaLimite;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoDocumento estado = EstadoDocumento.ENVIADO;
    
    private Integer version = 1;
    
    @Column(columnDefinition = "TEXT")
    private String comentariosVersion; // Para cambios entre versiones
    
    @OneToMany(mappedBy = "documento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentoDestinatario> destinatarios = new ArrayList<>();
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    public enum TipoDocumento {
        CONTRATO,
        MEMORANDUM,
        CITACION,
        RESOLUCION,
        BOLETA_PAGO,
        OTRO
    }
    
    public enum EstadoDocumento {
        ENVIADO,
        VISTO,
        FIRMADO,
        OBSERVADO,
        VENCIDO,
        COMPROMETIDO
    }
}






