package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CortePagoDTO {
    private Long id;
    private Long periodoId;
    private String periodoCodigo;
    private String tipoCorte;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Integer mes;
    private Integer anio;
    private String estado;
    private String nombreCorte;
    private String archivoPdfUrl;
    private Long generadoPorId;
    private String generadoPorNombre;
    private LocalDateTime fechaGeneracion;
    private Long enviadoPorId;
    private String enviadoPorNombre;
    private LocalDateTime fechaEnvioRRHH;
    private Long recibidoPorId;
    private String recibidoPorNombre;
    private LocalDateTime fechaRecepcionRRHH;
    private Integer numPagos;
    private java.math.BigDecimal montoTotal;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}






