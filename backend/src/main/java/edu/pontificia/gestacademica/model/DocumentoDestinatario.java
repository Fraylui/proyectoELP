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
@Table(name = "documento_destinatarios", indexes = {
    @Index(name = "idx_doc_dest_documento", columnList = "documento_id"),
    @Index(name = "idx_doc_dest_docente", columnList = "docente_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentoDestinatario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "documento_id", nullable = false)
    private Documento documento;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id", nullable = false)
    private Docente docente;
    
    private LocalDateTime fechaVisto;
    
    @Column(name = "fecha_descarga")
    private LocalDateTime fechaDescarga; // Fecha en que el docente descargó el documento
    
    private LocalDateTime fechaFirmado;
    
    @Column(nullable = false)
    private Boolean firmado = false;
    
    @Column(columnDefinition = "TEXT")
    private String observaciones; // Observaciones del docente
    
    @Column(name = "respuesta_rrhh", columnDefinition = "TEXT")
    private String respuestaRRHH; // Respuesta de RRHH a las observaciones del docente
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoDocumento estado = EstadoDocumento.ENVIADO;
    
    @Column(columnDefinition = "TEXT")
    private String historialVersiones; // JSON
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    public enum EstadoDocumento {
        ENVIADO,
        VISTO,
        FIRMADO,
        OBSERVADO,
        VENCIDO
    }
}






