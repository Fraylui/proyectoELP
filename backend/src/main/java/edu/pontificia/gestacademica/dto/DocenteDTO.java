package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocenteDTO {
    private Long id;
    private String dni;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String direccion;
    private LocalDate fechaNacimiento;
    private String fotoPerfil;
    private String especialidad;
    private String gradoAcademico;
    private String disponibilidadHoraria;
    private String email;
    private String nombreCompleto;
    private Boolean activo;
}












