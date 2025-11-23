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
@Table(name = "periodos", indexes = {
    @Index(name = "idx_periodo_codigo", columnList = "codigo"),
    @Index(name = "idx_periodo_estado", columnList = "estado")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Periodo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 20)
    private String codigo; // Ejemplo: 2025-I, 2025-II
    
    @Column(nullable = false, length = 100)
    private String nombre;
    
    @Column(nullable = false)
    private LocalDate fechaInicio;
    
    @Column(nullable = false)
    private LocalDate fechaFin;
    
    private LocalDate fechaInicioMatricula;
    
    private LocalDate fechaFinMatricula;
    
    private LocalDate fechaExamenes;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPeriodo estado = EstadoPeriodo.PROXIMO;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    public enum EstadoPeriodo {
        PROXIMO,
        ACTIVO,
        CERRADO
    }
}












