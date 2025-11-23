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
import java.time.LocalTime;

@Entity
@Table(name = "asistencias", indexes = {
    @Index(name = "idx_asistencia_docente", columnList = "docente_id"),
    @Index(name = "idx_asistencia_fecha", columnList = "fecha"),
    @Index(name = "idx_asistencia_estado", columnList = "estado"),
    @Index(name = "idx_asistencia_docente_fecha", columnList = "docente_id,fecha"), // Consulta frecuente: asistencias por docente y fecha
    @Index(name = "idx_asistencia_procesado", columnList = "procesado"), // Para búsqueda de asistencias no procesadas
    @Index(name = "idx_asistencia_curso_fecha", columnList = "curso_id,fecha") // Para consultas por curso y fecha
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Asistencia {
    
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
    @JoinColumn(name = "horario_id", nullable = false)
    private Horario horario;
    
    @Column(nullable = false)
    private LocalDate fecha;
    
    private LocalTime horaEntrada;
    
    private LocalTime horaSalida;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoAsistencia estado = EstadoAsistencia.PRESENTE;
    
    private Integer minutosRetraso;
    
    @Column(columnDefinition = "TEXT")
    private String observaciones;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por_id")
    private Usuario registradoPor;
    
    @Column(nullable = false)
    private Boolean procesado = false;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    public enum EstadoAsistencia {
        PRESENTE,
        TARDE,
        AUSENTE,
        JUSTIFICADO
    }
}










