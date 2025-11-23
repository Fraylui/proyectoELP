package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarreraDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private Integer duracionCiclos;
    private String descripcion;
    private Boolean activo;
    private Long coordinadorId;
    private String coordinadorNombre;
}












