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
public class HistorialConfiguracionDTO {
    private Long id;
    private Long configuracionId;
    private String clave;
    private String valorAnterior;
    private String valorNuevo;
    private Long modificadoPorId;
    private String modificadoPorNombre;
    private LocalDateTime fechaModificacion;
    private String motivo;
}





