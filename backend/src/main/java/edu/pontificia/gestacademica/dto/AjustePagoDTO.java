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
public class AjustePagoDTO {
    private Long id;
    private Long pagoId;
    private String tipoAjuste;
    private BigDecimal monto;
    private String motivo;
    private String evidenciaUrl;
    private String realizadoPor;
    private LocalDateTime fechaAjuste;
    private String aprobadoPor;
}












