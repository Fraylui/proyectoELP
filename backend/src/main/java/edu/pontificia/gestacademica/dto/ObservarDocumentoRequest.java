package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ObservarDocumentoRequest {
    @NotBlank(message = "Las observaciones son requeridas")
    @Size(min = 30, message = "Las observaciones deben tener al menos 30 caracteres")
    private String observaciones;
}












