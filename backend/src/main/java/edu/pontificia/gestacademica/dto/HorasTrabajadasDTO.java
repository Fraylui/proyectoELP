package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HorasTrabajadasDTO {
    private Long docenteId;
    private String docenteNombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private BigDecimal totalHoras;
    private Map<LocalDate, BigDecimal> horasPorDia;
    private Map<Integer, BigDecimal> horasPorSemana;
    private Map<Integer, BigDecimal> horasPorMes;
}






