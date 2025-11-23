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
@Table(name = "ajustes_pago", indexes = {
    @Index(name = "idx_ajuste_pago", columnList = "pago_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AjustePago {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pago_id", nullable = false)
    private Pago pago;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoAjuste tipoAjuste;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String motivo;
    
    @Column(nullable = false, length = 500)
    private String evidenciaUrl;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "realizado_por_id", nullable = false)
    private Usuario realizadoPor;
    
    @Column(nullable = false)
    private LocalDateTime fechaAjuste;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aprobado_por_id")
    private Usuario aprobadoPor;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    public enum TipoAjuste {
        AUMENTO,
        DESCUENTO,
        CORRECCION
    }
}












