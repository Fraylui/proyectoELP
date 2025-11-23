package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO que incluye información del documento y sus destinatarios
 * Útil para la vista de RRHH que necesita ver observaciones de los docentes
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentoConDestinatariosDTO extends DocumentoDTO {
    private List<DestinatarioInfoDTO> destinatarios = new ArrayList<>();
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DestinatarioInfoDTO {
        private Long docenteId;
        private String nombreCompleto;
        private String dni;
        private String estado; // ENVIADO, VISTO, FIRMADO, OBSERVADO, VENCIDO
        private Boolean firmado;
        private LocalDateTime fechaVisto;
        private LocalDateTime fechaFirmado;
        private String observaciones; // Observaciones del docente
    }
}

