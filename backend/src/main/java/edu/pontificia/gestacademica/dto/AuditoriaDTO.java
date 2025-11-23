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
public class AuditoriaDTO {
    private Long id;
    private Long usuarioId;
    private String usuarioEmail;
    private String rol;
    private String accion;
    private String entidadAfectada;
    private Long idEntidad;
    private String detalles;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime timestamp;
    private Boolean exitoso;
    private String mensajeError;
}












