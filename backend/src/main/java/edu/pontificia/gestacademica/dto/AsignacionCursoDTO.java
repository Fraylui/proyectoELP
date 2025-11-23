package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AsignacionCursoDTO {
    private Long id;
    private Long docenteId;
    private String docenteNombre;
    private Long cursoId;
    private String cursoCodigo;
    private String cursoNombre;
    private Long periodoId;
    private String periodoCodigo;
    private Long aulaId;
    private String aulaNombre;
    private String aulaCodigo;
    private String estado;
    private LocalDate fechaAsignacion;
    private String observaciones;
    private List<HorarioDTO> horarios; // Horarios asignados
}

