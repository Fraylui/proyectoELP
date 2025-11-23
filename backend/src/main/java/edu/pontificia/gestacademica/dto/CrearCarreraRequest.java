package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CrearCarreraRequest {
    private String codigo; // Opcional, se genera automáticamente si no se proporciona
    
    @NotBlank(message = "El nombre es requerido")
    private String nombre;
    
    @NotNull(message = "La duración en ciclos es requerida")
    private Integer duracionCiclos;
    
    private String descripcion;
    private Long coordinadorId;
}

