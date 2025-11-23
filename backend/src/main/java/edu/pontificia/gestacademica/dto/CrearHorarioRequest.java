package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class CrearHorarioRequest {
    @NotNull(message = "El curso es requerido")
    private Long cursoId;
    
    @NotNull(message = "El día de la semana es requerido")
    private String diaSemana; // MONDAY, TUESDAY, etc.
    
    @NotNull(message = "La hora de inicio es requerida")
    private LocalTime horaInicio;
    
    @NotNull(message = "La hora de fin es requerida")
    private LocalTime horaFin;
    
    private Long aulaId; // Opcional, el aula se asigna en Asignaciones
    
    @NotNull(message = "El periodo es requerido")
    private Long periodoId;
}

