package edu.pontificia.gestacademica.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pagos", indexes = {
    @Index(name = "idx_pago_docente", columnList = "docente_id"),
    @Index(name = "idx_pago_periodo", columnList = "periodo_id"),
    @Index(name = "idx_pago_mes_anio", columnList = "mes,anio"),
    @Index(name = "idx_pago_estado", columnList = "estado"), // Para búsquedas por estado (pendientes, aprobados, etc.)
    @Index(name = "idx_pago_docente_periodo", columnList = "docente_id,periodo_id"), // Consulta frecuente: pagos por docente y periodo
    @Index(name = "idx_pago_docente_estado", columnList = "docente_id,estado") // Para filtrar pagos por docente y estado
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pago {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id", nullable = false)
    private Docente docente;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "periodo_id", nullable = false)
    private Periodo periodo;
    
    @Column(nullable = false)
    private Integer mes; // 1-12
    
    @Column(nullable = false)
    private Integer anio;
    
    // Campos opcionales para pagos por rango personalizado
    private LocalDate fechaInicioPersonalizada; // Fecha inicio del rango personalizado
    private LocalDate fechaFinPersonalizada; // Fecha fin del rango personalizado
    private String descripcionPersonalizada; // Descripción del pago personalizado
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalHorasDictadas;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pagoBase;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalDescuentos = BigDecimal.ZERO;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalBonificaciones = BigDecimal.ZERO;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montoFinal;
    
    @Column(nullable = false, length = 10)
    private String moneda = "SOLES";
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPago estado = EstadoPago.CALCULADO;
    
    @Column(nullable = false)
    private LocalDateTime fechaCalculo;
    
    private LocalDate fechaPago;
    
    private LocalDateTime fechaAprobacion;
    
    @Column(length = 100)
    private String referenciaBancaria;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "calculado_por_id")
    private Usuario calculadoPor;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aprobado_por_id")
    private Usuario aprobadoPor;
    
    @Column(columnDefinition = "TEXT")
    private String detalleJson; // JSON con desglose completo
    
    @OneToMany(mappedBy = "pago", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Descuento> descuentos = new ArrayList<>();
    
    @OneToMany(mappedBy = "pago", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AjustePago> ajustes = new ArrayList<>();
    
    @OneToMany(mappedBy = "pago", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BoletaPago> boletas = new ArrayList<>();
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "corte_pago_id")
    private CortePago cortePago; // Corte al que pertenece este pago
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    public enum EstadoPago {
        CALCULADO,
        PENDIENTE_REVISION,
        APROBADO,
        PAGADO,
        RECHAZADO
    }
}




