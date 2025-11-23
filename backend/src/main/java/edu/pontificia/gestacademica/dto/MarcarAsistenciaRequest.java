package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MarcarAsistenciaRequest {
    @NotNull(message = "El ID del curso es requerido")
    private Long cursoId;
    
    @NotNull(message = "El ID del horario es requerido")
    private Long horarioId;
    
    private String tipo; // "ENTRADA" o "SALIDA"
}












