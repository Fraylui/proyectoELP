package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CrearAsignacionRequest {
    @NotNull(message = "El docente es requerido")
    private Long docenteId;
    
    @NotNull(message = "El curso es requerido")
    private Long cursoId;
    
    @NotNull(message = "El periodo es requerido")
    private Long periodoId;
    
    @NotNull(message = "El aula es requerida")
    private Long aulaId;
    
    private java.util.List<Long> horariosIds; // IDs de los horarios a asignar
    
    private String observaciones;
}

