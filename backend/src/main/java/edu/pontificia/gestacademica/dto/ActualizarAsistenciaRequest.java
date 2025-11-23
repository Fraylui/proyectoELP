package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActualizarAsistenciaRequest {
    @NotNull(message = "El estado es requerido")
    private String estado; // PRESENTE, TARDE, AUSENTE, JUSTIFICADO
    
    private Integer minutosRetraso;
    
    private String justificacion;
}












