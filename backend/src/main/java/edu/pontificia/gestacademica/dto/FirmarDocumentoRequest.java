package edu.pontificia.gestacademica.dto;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;

@Getter
@Setter
public class FirmarDocumentoRequest {
    private String comentarios;
    
    /**
     * Contraseña del docente para verificar identidad al firmar
     * REQUERIDA para autenticar la firma electrónica según Ley Nº 27269
     * La firma electrónica debe identificar específicamente al firmante
     */
    @NotBlank(message = "La contraseña es requerida para verificar su identidad al firmar electrónicamente")
    private String contraseña;
    
    /**
     * Certificado digital en base64 (opcional)
     * Para firmas digitales según Art. 141-A del Código Civil
     * Si no se proporciona, se usa firma electrónica según Ley 27269
     */
    private String certificadoDigital;
}
