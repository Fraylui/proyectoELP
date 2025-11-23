package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentoDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String tipoDocumento;
    private LocalDate fechaEnvio;
    private LocalDate fechaLimite;
    private String estado;
    private String hashSHA256;
    private Integer version;
    private String estadoDestinatario; // Estado específico para el docente
    private Boolean firmado = false;
    private LocalDateTime fechaFirmado;
    private LocalDateTime fechaVisto;
    private String observaciones;
    private String archivoUrl;
    private Boolean requiereFirma = true; // Indica si el documento requiere firma según la base legal
}

