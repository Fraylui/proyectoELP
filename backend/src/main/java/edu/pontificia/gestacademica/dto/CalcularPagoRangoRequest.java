package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class CalcularPagoRangoRequest {
    @NotNull(message = "El ID del docente es requerido")
    private Long docenteId;
    
    @NotNull(message = "El ID del periodo es requerido")
    private Long periodoId;
    
    @NotNull(message = "La fecha de inicio es requerida")
    private LocalDate fechaInicio;
    
    @NotNull(message = "La fecha de fin es requerida")
    private LocalDate fechaFin;
    
    // Opcional: si se proporciona, solo calcula pagos para esos días específicos
    private List<LocalDate> diasEspecificos;
    
    // Descripción opcional del pago
    private String descripcion;
}




