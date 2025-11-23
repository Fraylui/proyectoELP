package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConflictoHorarioDTO {
    private Long docenteId;
    private String docenteNombre;
    private List<HorarioDTO> horariosEnConflicto;
    private String tipoConflicto; // DOCENTE, AULA, PERIODO_SOLAPADO
    private String descripcion;
}












