package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CrearAulaRequest {
    private String codigo; // Opcional, se genera automáticamente si no se proporciona
    
    @NotBlank(message = "El nombre es requerido")
    private String nombre;
    
    @NotBlank(message = "El tipo es requerido")
    private String tipo; // TEORIA, LABORATORIO, AUDITORIO
    
    @NotNull(message = "La capacidad es requerida")
    private Integer capacidad;
    
    private String equipamiento;
    private String edificio;
    private Integer piso;
}

