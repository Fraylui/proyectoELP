package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetPasswordRequest {
    @NotBlank(message = "El código de recuperación es requerido")
    private String codigo;
    
    @NotBlank(message = "La nueva contraseña es requerida")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    private String nuevaPassword;
    
    @NotBlank(message = "La confirmación de contraseña es requerida")
    private String confirmarPassword;
}












