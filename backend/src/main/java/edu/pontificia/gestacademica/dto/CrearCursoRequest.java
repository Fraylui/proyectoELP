package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CrearCursoRequest {
    private String codigo; // Opcional, se genera automáticamente si no se proporciona
    
    @NotBlank(message = "El nombre es requerido")
    private String nombre;
    
    @NotNull(message = "La carrera es requerida")
    private Long carreraId;
    
    @NotNull(message = "El ciclo es requerido")
    private Long cicloId;
    
    @NotNull(message = "Los créditos son requeridos")
    @Min(value = 1, message = "Los créditos deben ser mayor a 0")
    private Integer creditos;
    
    @NotNull(message = "Las horas son requeridas")
    @Min(value = 0, message = "Las horas no pueden ser negativas")
    private Integer horas;
    
    @NotNull(message = "El periodo es requerido")
    private Long periodoId;
}

