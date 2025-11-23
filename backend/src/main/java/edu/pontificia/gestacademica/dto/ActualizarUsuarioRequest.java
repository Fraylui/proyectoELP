package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ActualizarUsuarioRequest {
    @Email(message = "El email debe ser válido")
    private String email;
    
    private Boolean activo;
    
    private List<String> roles;
}

