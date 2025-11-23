package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CrearPermisoRequest {
    @NotNull(message = "La fecha de inicio es requerida")
    private LocalDate fechaInicio;
    
    @NotNull(message = "La fecha de fin es requerida")
    private LocalDate fechaFin;
    
    @NotBlank(message = "El motivo es requerido")
    @Size(min = 30, message = "El motivo debe tener al menos 30 caracteres")
    private String motivo;
    
    @Size(max = 1000)
    private String detalles;
    
    private String archivoAdjunto; // URL del archivo adjunto
}












