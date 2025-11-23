package edu.pontificia.gestacademica.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "descuentos", indexes = {
    @Index(name = "idx_descuento_pago", columnList = "pago_id"),
    @Index(name = "idx_descuento_tipo", columnList = "tipoDescuento")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Descuento {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pago_id", nullable = false)
    private Pago pago;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDescuento tipoDescuento;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asistencia_id")
    private Asistencia asistencia;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;
    
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentaje;
    
    @Column(length = 500)
    private String descripcion;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;
    
    public enum TipoDescuento {
        TARDANZA_5_15MIN,
        TARDANZA_15_30MIN,
        TARDANZA_MAS_30MIN,
        INASISTENCIA,
        DOCUMENTO_NO_FIRMADO,
        OTRO
    }
}












