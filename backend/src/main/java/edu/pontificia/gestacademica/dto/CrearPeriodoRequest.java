package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CrearPeriodoRequest {
    private String codigo; // Opcional, se genera automáticamente si no se proporciona
    
    @NotBlank(message = "El nombre es requerido")
    private String nombre;
    
    @NotNull(message = "La fecha de inicio es requerida")
    private LocalDate fechaInicio;
    
    @NotNull(message = "La fecha de fin es requerida")
    private LocalDate fechaFin;
    
    // Validación de fechas: fechaFin debe ser posterior a fechaInicio
    // Esta validación se puede hacer con @AssertTrue o en el servicio
    
    private LocalDate fechaInicioMatricula;
    private LocalDate fechaFinMatricula;
    private LocalDate fechaExamenes;
}

