package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ResponderTramiteRequest {
    @NotBlank(message = "La respuesta es requerida")
    private String respuesta;
    
    @NotNull(message = "El estado final es requerido")
    private String estadoFinal; // RESUELTO, RECHAZADO, EN_REVISION, REQUIERE_INFO
    
    private List<String> documentosAdjuntos; // URLs de documentos de respuesta
}

