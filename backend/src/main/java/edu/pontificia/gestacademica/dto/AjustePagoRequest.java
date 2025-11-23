package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AjustePagoRequest {
    @NotNull(message = "El tipo de ajuste es requerido")
    private String tipoAjuste; // AUMENTO, DESCUENTO, CORRECCION
    
    @NotNull(message = "El monto es requerido")
    private BigDecimal monto;
    
    @NotBlank(message = "El motivo es requerido")
    @Size(min = 50, message = "El motivo debe tener al menos 50 caracteres")
    private String motivo;
    
    private String evidenciaUrl; // URL del PDF de evidencia
}












