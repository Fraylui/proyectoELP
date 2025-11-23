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
@Table(name = "aulas", indexes = {
    @Index(name = "idx_aula_codigo", columnList = "codigo")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Aula {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 20)
    private String codigo; // Ejemplo: A-101, LAB-205
    
    @Column(nullable = false, length = 100)
    private String nombre;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoAula tipo;
    
    @Column(nullable = false)
    private Integer capacidad;
    
    @Column(columnDefinition = "TEXT")
    private String equipamiento; // JSON
    
    @Column(length = 100)
    private String edificio;
    
    private Integer piso;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoAula estado = EstadoAula.DISPONIBLE;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    public enum TipoAula {
        TEORIA,
        LABORATORIO,
        AUDITORIO
    }
    
    public enum EstadoAula {
        DISPONIBLE,
        OCUPADA,
        MANTENIMIENTO
    }
}












