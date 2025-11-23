package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TramiteDTO {
    private Long id;
    private Long docenteId;
    private String docenteNombre;
    private String tipoTramite;
    private String descripcion;
    private String prioridad;
    private String estado;
    private LocalDateTime fechaSolicitud;
    private Long atendidoPorId;
    private String atendidoPorNombre;
    private LocalDateTime fechaRespuesta;
    private String respuesta;
    private List<String> documentosAdjuntos;
    private Long tiempoRespuesta; // En minutos
}












