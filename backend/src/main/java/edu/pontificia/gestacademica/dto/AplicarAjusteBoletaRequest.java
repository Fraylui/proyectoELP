package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AplicarAjusteBoletaRequest {
    @NotBlank(message = "El ajuste es requerido")
    private String ajuste;
    
    @NotBlank(message = "La ruta del nuevo PDF es requerida")
    private String nuevoPdfPath;
}






