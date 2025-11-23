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
public class BoletaPagoDTO {
    private Long id;
    private String numeroBoleta;
    private Long pagoId;
    private Long docenteId;
    private String docenteNombre;
    private Long cortePagoId;
    private String estado;
    private String archivoPdfUrl;
    private LocalDate fechaGeneracion;
    private LocalDateTime fechaEnvioDocente;
    private LocalDateTime fechaRecepcionDocente;
    private LocalDateTime fechaFirma;
    private Boolean requiereFirma;
    private Boolean firmado;
    private String observacionDocente;
    private String respuestaRRHH;
    private String ajusteContabilidad;
    private Integer version;
    private Long generadoPorId;
    private String generadoPorNombre;
    private Long enviadoPorId;
    private String enviadoPorNombre;
    private Long firmadoPorId;
    private String firmadoPorNombre;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}






