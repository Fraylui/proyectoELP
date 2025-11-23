package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PagoDTO {
    private Long id;
    private Long docenteId;
    private String docenteNombre;
    private Long periodoId;
    private String periodoCodigo;
    private Integer mes;
    private Integer anio;
    private BigDecimal totalHorasDictadas;
    private BigDecimal pagoBase;
    private BigDecimal totalDescuentos;
    private BigDecimal totalBonificaciones;
    private BigDecimal montoFinal;
    private String moneda;
    private String estado;
    private LocalDate fechaCalculo;
    private LocalDate fechaPago;
    private String referenciaBancaria;
    private String detalleJson;
    private List<DescuentoDTO> descuentos;
    private List<AjustePagoDTO> ajustes;
}












