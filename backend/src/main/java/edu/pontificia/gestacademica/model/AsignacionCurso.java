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
@Table(name = "asignaciones_curso", indexes = {
    @Index(name = "idx_asignacion_docente", columnList = "docente_id"),
    @Index(name = "idx_asignacion_curso", columnList = "curso_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AsignacionCurso {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id", nullable = false)
    private Docente docente;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "periodo_id", nullable = false)
    private Periodo periodo;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aula_id")
    private Aula aula;
    
    @Column(nullable = false)
    private LocalDate fechaAsignacion;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoAsignacion estado = EstadoAsignacion.ACTIVA;
    
    @Enumerated(EnumType.STRING)
    private TipoAsignacion tipo = TipoAsignacion.NORMAL;
    
    @Column(columnDefinition = "TEXT")
    private String observaciones;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    public enum EstadoAsignacion {
        ACTIVA,
        REASIGNADA,
        CANCELADA,
        COMPLETADA
    }
    
    public enum TipoAsignacion {
        NORMAL,
        TEMPORAL,
        SUSTITUCION
    }
}

