package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AulaDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private String tipo;
    private Integer capacidad;
    private String equipamiento;
    private String edificio;
    private Integer piso;
    private String estado;
}












