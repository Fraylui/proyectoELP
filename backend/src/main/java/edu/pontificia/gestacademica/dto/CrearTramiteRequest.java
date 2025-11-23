package edu.pontificia.gestacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CrearTramiteRequest {
    @NotNull(message = "El tipo de trámite es requerido")
    private String tipoTramite;
    
    @NotBlank(message = "La descripción es requerida")
    @Size(min = 50, message = "La descripción debe tener al menos 50 caracteres")
    private String descripcion;
    
    private String prioridad = "MEDIA"; // BAJA, MEDIA, ALTA, URGENTE
    
    private List<String> documentosAdjuntos; // URLs de archivos
}












