package edu.pontificia.gestacademica.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class ActualizarHorarioRequest {
    private String diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Long aulaId;
}










