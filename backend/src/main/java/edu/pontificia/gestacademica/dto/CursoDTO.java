package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CursoDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private Long carreraId;
    private String carreraNombre;
    private Long cicloId;
    private Integer numeroCiclo;
    private Integer creditos;
    private Integer horas;
    private Long periodoId;
    private String periodoCodigo;
    private Boolean activo;
}









