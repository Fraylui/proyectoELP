package edu.pontificia.gestacademica.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActualizarCursoRequest {
    private String nombre;
    private Integer creditos;
    private Integer horas;
    private Boolean activo;
}









