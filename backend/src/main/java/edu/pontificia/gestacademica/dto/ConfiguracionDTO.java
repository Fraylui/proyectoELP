package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConfiguracionDTO {
    private Long id;
    private String clave;
    private String valor;
    private String tipo;
    private String descripcion;
    private String modificadoPor;
    private LocalDateTime fechaModificacion;
}












