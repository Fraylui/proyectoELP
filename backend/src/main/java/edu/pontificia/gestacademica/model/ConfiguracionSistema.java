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
@Table(name = "configuraciones_sistema", indexes = {
    @Index(name = "idx_config_clave", columnList = "clave", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConfiguracionSistema {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 100)
    private String clave;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String valor;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoConfiguracion tipo;
    
    @Column(columnDefinition = "TEXT")
    private String descripcion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modificado_por_id")
    private Usuario modificadoPor;
    
    @UpdateTimestamp
    private LocalDateTime fechaModificacion;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    public enum TipoConfiguracion {
        INTEGER,
        DECIMAL,
        STRING,
        BOOLEAN,
        JSON
    }
}












