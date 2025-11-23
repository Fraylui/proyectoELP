package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AsistenciaDTO {
    private Long id;
    private Long docenteId;
    private String docenteNombre;
    private Long cursoId;
    private String cursoNombre;
    private Long horarioId;
    private LocalDate fecha;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private String estado; // PRESENTE, TARDE, AUSENTE, JUSTIFICADO
    private Integer minutosRetraso;
    private String observaciones;
    private String horaInicioProgramada; // Formato HH:mm
    private String horaFinProgramada; // Formato HH:mm
}








