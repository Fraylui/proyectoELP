package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DescuentoDTO {
    private Long id;
    private Long pagoId;
    private String tipoDescuento;
    private Long asistenciaId;
    private BigDecimal monto;
    private BigDecimal porcentaje;
    private String descripcion;
    private LocalDateTime fecha;
}












