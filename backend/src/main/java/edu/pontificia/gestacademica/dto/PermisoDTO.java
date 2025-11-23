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
public class PermisoDTO {
    private Long id;
    private Long docenteId;
    private String docenteNombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String motivo;
    private String detalles;
    private String archivoAdjunto;
    private String estado;
    private LocalDateTime fechaSolicitud;
    private Long revisadoPorId;
    private String revisadoPorNombre;
    private LocalDateTime fechaRevision;
    private String observaciones;
}












