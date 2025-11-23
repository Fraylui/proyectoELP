package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentoDetalleDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String tipoDocumento;
    private LocalDate fechaEnvio;
    private LocalDate fechaLimite;
    private String estado;
    private Boolean requiereFirma;
    private String archivoUrl;
    private List<DocumentoDestinatarioDTO> destinatarios; // Lista de destinatarios con información detallada
}







