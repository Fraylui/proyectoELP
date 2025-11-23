package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HorarioDTO {
    private Long id;
    private Long cursoId;
    private String cursoNombre;
    private String cursoCodigo;
    private String diaSemana;
    private String diaSemanaNombre; // Lunes, Martes, etc.
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Long aulaId;
    private String aulaNombre;
    private String aulaCodigo;
    private String tipoAula;
    private Long periodoId;
    private String periodoCodigo;
    private String carreraNombre;
    private Integer ciclo;
}










