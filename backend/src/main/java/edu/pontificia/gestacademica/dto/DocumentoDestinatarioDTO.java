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
public class DocumentoDestinatarioDTO {
    private Long id;
    private Long docenteId;
    private String docenteNombre;
    private String docenteDni;
    private String docenteEmail;
    private LocalDateTime fechaVisto;
    private LocalDateTime fechaDescarga;
    private LocalDateTime fechaFirmado;
    private Boolean firmado = false;
    private String observaciones; // Observaciones del docente
    private String respuestaRRHH; // Respuesta de RRHH a las observaciones
    private String estado; // ENVIADO, VISTO, FIRMADO, OBSERVADO, VENCIDO
}







