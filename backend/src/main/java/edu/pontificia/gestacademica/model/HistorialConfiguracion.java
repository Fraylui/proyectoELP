package edu.pontificia.gestacademica.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "historial_configuraciones", indexes = {
    @Index(name = "idx_historial_config_id", columnList = "configuracion_id"),
    @Index(name = "idx_historial_fecha", columnList = "fechaModificacion"),
    @Index(name = "idx_historial_usuario", columnList = "modificado_por_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HistorialConfiguracion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "configuracion_id", nullable = false)
    private ConfiguracionSistema configuracion;
    
    @Column(nullable = false, length = 100)
    private String clave;
    
    @Column(columnDefinition = "TEXT")
    private String valorAnterior;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String valorNuevo;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modificado_por_id", nullable = false)
    private Usuario modificadoPor;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaModificacion;
    
    @Column(columnDefinition = "TEXT")
    private String motivo;
}





