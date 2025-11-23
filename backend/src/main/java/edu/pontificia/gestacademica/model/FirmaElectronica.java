package edu.pontificia.gestacademica.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Modelo para almacenar firmas electrónicas según Ley Nº 27269, Ley de Firmas y Certificados Digitales
 * y Artículo 141-A del Código Civil (firma digital)
 */
@Entity
@Table(name = "firmas_electronicas", indexes = {
    @Index(name = "idx_firma_documento", columnList = "documento_id"),
    @Index(name = "idx_firma_docente", columnList = "docente_id"),
    @Index(name = "idx_firma_timestamp", columnList = "fechaFirma")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FirmaElectronica {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "documento_id", nullable = false)
    private Documento documento;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id", nullable = false)
    private Docente docente;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "documento_destinatario_id", nullable = false)
    private DocumentoDestinatario documentoDestinatario;
    
    /**
     * Tipo de firma: ELECTRONICA (según Ley 27269) o DIGITAL (según Art. 141-A Código Civil)
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoFirma tipoFirma;
    
    /**
     * Hash SHA-256 del documento en el momento de la firma (para validación de integridad)
     */
    @Column(nullable = false, length = 64)
    private String hashDocumento;
    
    /**
     * Certificado digital del firmante (base64) - según Ley 27269
     * Para firma electrónica simple, puede contener datos identificadores
     */
    @Column(columnDefinition = "TEXT")
    private String certificadoDigital;
    
    /**
     * Hash de la firma (para validación posterior)
     */
    @Column(nullable = false, length = 64)
    private String hashFirma;
    
    /**
     * IP desde donde se realizó la firma
     */
    @Column(length = 45)
    private String ipAddress;
    
    /**
     * User Agent del navegador
     */
    @Column(length = 500)
    private String userAgent;
    
    /**
     * Timestamp de la firma (valor legal según Ley 27269)
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaFirma;
    
    /**
     * Datos del firmante: DNI/Número de identificación
     */
    @Column(nullable = false, length = 20)
    private String identificadorFirmante;
    
    /**
     * Nombre completo del firmante
     */
    @Column(nullable = false, length = 200)
    private String nombreFirmante;
    
    /**
     * Validación de integridad: si el documento ha sido modificado después de la firma
     */
    @Column(nullable = false)
    private Boolean integridadVerificada = true;
    
    /**
     * Comentarios adicionales del firmante
     */
    @Column(columnDefinition = "TEXT")
    private String comentarios;
    
    /**
     * Estado de la firma
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoFirma estado = EstadoFirma.VALIDA;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    public enum TipoFirma {
        ELECTRONICA,  // Firma electrónica según Ley Nº 27269
        DIGITAL       // Firma digital según Art. 141-A Código Civil
    }
    
    public enum EstadoFirma {
        VALIDA,
        REVOCADA,
        COMPROMETIDA  // Documento modificado después de la firma
    }
}







