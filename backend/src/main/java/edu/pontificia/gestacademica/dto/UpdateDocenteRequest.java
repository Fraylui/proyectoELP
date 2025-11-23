package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDocenteRequest {
    @Size(max = 20)
    private String telefono;
    
    @Size(max = 200)
    private String direccion;
    
    @Size(max = 500)
    private String fotoPerfil;
    
    private String disponibilidadHoraria; // JSON
}












