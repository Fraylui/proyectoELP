package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RechazarPermisoRequest {
    @NotBlank(message = "El motivo de rechazo es requerido")
    @Size(min = 50, message = "El motivo debe tener al menos 50 caracteres")
    private String motivo;
}












