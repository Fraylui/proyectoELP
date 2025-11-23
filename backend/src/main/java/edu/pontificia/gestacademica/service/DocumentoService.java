package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.dto.DocumentoDTO;
import edu.pontificia.gestacademica.dto.DocumentoDetalleDTO;
import edu.pontificia.gestacademica.dto.DocumentoDestinatarioDTO;
import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentoService {

    @Autowired
    private DocumentoRepository documentoRepository;

    @Autowired
    private DocumentoDestinatarioRepository documentoDestinatarioRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private NotificacionService notificacionService;

    @Transactional
    public DocumentoDTO crearDocumento(String titulo, String descripcion, Documento.TipoDocumento tipoDocumento,
                                       MultipartFile archivo, LocalDate fechaLimite,
                                       List<Long> destinatarioIds) throws IOException {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Guardar archivo
        String rutaArchivo = fileStorageService.guardarDocumento(archivo, tipoDocumento.name());

        // Calcular hash SHA-256
        byte[] archivoBytes = fileStorageService.leerArchivo(rutaArchivo);
        String hashSHA256 = calcularSHA256(archivoBytes);

        // Crear documento
        Documento documento = new Documento();
        documento.setTitulo(titulo);
        documento.setDescripcion(descripcion);
        documento.setTipoDocumento(tipoDocumento);
        // Determinar si requiere firma según la base legal
        documento.setRequiereFirma(FirmaElectronicaService.requiereFirma(tipoDocumento));
        documento.setArchivoUrl(rutaArchivo);
        documento.setHashSHA256(hashSHA256);
        documento.setEnviadoPor(usuario);
        documento.setFechaEnvio(LocalDateTime.now());
        documento.setFechaLimite(fechaLimite);
        documento.setEstado(Documento.EstadoDocumento.ENVIADO);
        documento.setVersion(1);

        documento = documentoRepository.save(documento);

        // Crear destinatarios
        if (destinatarioIds != null && !destinatarioIds.isEmpty()) {
            for (Long docenteId : destinatarioIds) {
                Docente docente = docenteRepository.findById(docenteId)
                        .orElseThrow(() -> new RuntimeException("Docente no encontrado: " + docenteId));

                DocumentoDestinatario destinatario = new DocumentoDestinatario();
                destinatario.setDocumento(documento);
                destinatario.setDocente(docente);
                destinatario.setEstado(DocumentoDestinatario.EstadoDocumento.ENVIADO);
                documentoDestinatarioRepository.save(destinatario);

                // Enviar notificación
                notificacionService.enviarNotificacionDocumento(docente.getUsuario(), documento);
            }
        }

        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.CREAR,
                "Documento",
                documento.getId(),
                null,
                null,
                null,
                true,
                null
        );

        return convertirADTO(documento);
    }

    @Transactional
    public void firmarDocumento(Long documentoId, String comentarios) throws IOException {
        // Este método se mantiene para retrocompatibilidad
        // La firma ahora se maneja a través de FirmaElectronicaService
        // que cumple con la Ley Nº 27269
        throw new RuntimeException("Este método está deprecado. Use el servicio de firma electrónica que cumple con la Ley 27269.");
    }

    @Transactional
    public void observarDocumento(Long documentoId, String observaciones) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }

        Docente docente = usuario.getDocente();

        Documento documento = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

        DocumentoDestinatario destinatario = documentoDestinatarioRepository
                .findByDocumentoAndDocente(documento, docente)
                .orElseThrow(() -> new RuntimeException("No eres destinatario de este documento"));

        destinatario.setObservaciones(observaciones);
        destinatario.setEstado(DocumentoDestinatario.EstadoDocumento.OBSERVADO);
        documentoDestinatarioRepository.save(destinatario);

        documento.setEstado(Documento.EstadoDocumento.OBSERVADO);
        documentoRepository.save(documento);

        // Notificar a RRHH
        notificacionService.enviarNotificacionObservacion(documento.getEnviadoPor(), documento, docente);

        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.ACTUALIZAR,
                "Documento",
                documentoId,
                null,
                null,
                null,
                true,
                null
        );
    }

    public List<DocumentoDTO> obtenerDocumentosDocenteAutenticado() {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }

        Docente docente = usuario.getDocente();
        List<Documento> documentos = documentoRepository.findByDestinatario(docente);

        return documentos.stream()
                .map(doc -> convertirADTO(doc, docente))
                .collect(Collectors.toList());
    }

    public byte[] descargarDocumento(Long documentoId) throws IOException {
        Documento documento = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

        return fileStorageService.leerArchivo(documento.getArchivoUrl());
    }

    /**
     * Marca un documento como visto por el docente autenticado
     */
    @Transactional
    public void marcarDocumentoComoVisto(Long documentoId) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }

        Docente docente = usuario.getDocente();
        Documento documento = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

        DocumentoDestinatario destinatario = documentoDestinatarioRepository
                .findByDocumentoAndDocente(documento, docente)
                .orElseThrow(() -> new RuntimeException("No eres destinatario de este documento"));

        // Marcar como visto solo si no está visto
        if (destinatario.getFechaVisto() == null) {
            destinatario.setFechaVisto(LocalDateTime.now());
            destinatario.setEstado(DocumentoDestinatario.EstadoDocumento.VISTO);
            documentoDestinatarioRepository.save(destinatario);

            // Si todos vieron, actualizar estado del documento
            boolean todosVieron = documento.getDestinatarios().stream()
                    .allMatch(d -> d.getFechaVisto() != null);
            
            if (todosVieron && documento.getEstado() == Documento.EstadoDocumento.ENVIADO) {
                documento.setEstado(Documento.EstadoDocumento.VISTO);
                documentoRepository.save(documento);
            }
        }
    }

    /**
     * Registra la descarga de un documento por el docente autenticado
     */
    @Transactional
    public void registrarDescargaDocumento(Long documentoId) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }

        Docente docente = usuario.getDocente();
        Documento documento = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

        DocumentoDestinatario destinatario = documentoDestinatarioRepository
                .findByDocumentoAndDocente(documento, docente)
                .orElseThrow(() -> new RuntimeException("No eres destinatario de este documento"));

        // Registrar descarga
        destinatario.setFechaDescarga(LocalDateTime.now());
        documentoDestinatarioRepository.save(destinatario);
    }

    /**
     * Responde a las observaciones de un docente desde RRHH
     */
    @Transactional
    public void responderObservacion(Long documentoId, Long docenteId, String respuesta) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Documento documento = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

        DocumentoDestinatario destinatario = documentoDestinatarioRepository
                .findByDocumentoAndDocente(documento, docente)
                .orElseThrow(() -> new RuntimeException("El docente no es destinatario de este documento"));

        destinatario.setRespuestaRRHH(respuesta);
        documentoDestinatarioRepository.save(destinatario);

        // Notificar al docente
        notificacionService.enviarNotificacionRespuestaObservacion(docente.getUsuario(), documento, usuario);

        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.ACTUALIZAR,
                "Documento",
                documentoId,
                null,
                null,
                null,
                true,
                null
        );
    }

    /**
     * Obtiene un documento con información detallada de destinatarios (para RRHH)
     */
    public DocumentoDetalleDTO obtenerDocumentoDetalle(Long documentoId) {
        Documento documento = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

        // Cargar destinatarios
        documento.getDestinatarios().size(); // Forzar carga lazy
        documento.getDestinatarios().forEach(dest -> {
            dest.getDocente().getNombreCompleto(); // Forzar carga lazy
        });

        DocumentoDetalleDTO dto = new DocumentoDetalleDTO();
        dto.setId(documento.getId());
        dto.setTitulo(documento.getTitulo());
        dto.setDescripcion(documento.getDescripcion());
        dto.setTipoDocumento(documento.getTipoDocumento().name());
        dto.setFechaEnvio(documento.getFechaEnvio().toLocalDate());
        dto.setFechaLimite(documento.getFechaLimite());
        dto.setEstado(documento.getEstado().name());
        dto.setRequiereFirma(documento.getRequiereFirma() != null ? documento.getRequiereFirma() : true);
        dto.setArchivoUrl(documento.getArchivoUrl());

        // Convertir destinatarios
        List<DocumentoDestinatarioDTO> destinatariosDTO = documento.getDestinatarios().stream()
                .map(this::convertirDestinatarioADTO)
                .collect(Collectors.toList());

        dto.setDestinatarios(destinatariosDTO);
        return dto;
    }

    /**
     * Convierte DocumentoDestinatario a DTO
     */
    private DocumentoDestinatarioDTO convertirDestinatarioADTO(DocumentoDestinatario destinatario) {
        DocumentoDestinatarioDTO dto = new DocumentoDestinatarioDTO();
        dto.setId(destinatario.getId());
        dto.setDocenteId(destinatario.getDocente().getId());
        dto.setDocenteNombre(destinatario.getDocente().getNombreCompleto());
        dto.setDocenteDni(destinatario.getDocente().getDni());
        dto.setDocenteEmail(destinatario.getDocente().getUsuario().getEmail());
        dto.setFechaVisto(destinatario.getFechaVisto());
        dto.setFechaDescarga(destinatario.getFechaDescarga());
        dto.setFechaFirmado(destinatario.getFechaFirmado());
        dto.setFirmado(destinatario.getFirmado() != null ? destinatario.getFirmado() : false);
        dto.setObservaciones(destinatario.getObservaciones());
        dto.setRespuestaRRHH(destinatario.getRespuestaRRHH());
        dto.setEstado(destinatario.getEstado().name());
        return dto;
    }

    private String calcularSHA256(byte[] archivo) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(archivo);
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al calcular hash SHA-256", e);
        }
    }

    private DocumentoDTO convertirADTO(Documento documento) {
        DocumentoDTO dto = new DocumentoDTO();
        dto.setId(documento.getId());
        dto.setTitulo(documento.getTitulo());
        dto.setDescripcion(documento.getDescripcion());
        dto.setTipoDocumento(documento.getTipoDocumento().name());
        dto.setFechaEnvio(documento.getFechaEnvio().toLocalDate());
        dto.setFechaLimite(documento.getFechaLimite());
        dto.setEstado(documento.getEstado().name());
        dto.setHashSHA256(documento.getHashSHA256());
        dto.setVersion(documento.getVersion());
        dto.setArchivoUrl(documento.getArchivoUrl());
        dto.setRequiereFirma(documento.getRequiereFirma() != null ? documento.getRequiereFirma() : true);
        
        // Incluir observaciones de destinatarios (para RRHH)
        // Si hay múltiples destinatarios con observaciones, concatenar las más recientes
        List<DocumentoDestinatario> destinatariosConObservaciones = documento.getDestinatarios().stream()
                .filter(d -> d.getObservaciones() != null && !d.getObservaciones().isEmpty())
                .sorted((d1, d2) -> {
                    if (d1.getFechaActualizacion() != null && d2.getFechaActualizacion() != null) {
                        return d2.getFechaActualizacion().compareTo(d1.getFechaActualizacion());
                    }
                    return 0;
                })
                .collect(Collectors.toList());
        
        if (!destinatariosConObservaciones.isEmpty()) {
            // Concatenar observaciones de todos los destinatarios
            StringBuilder observacionesCompletas = new StringBuilder();
            for (DocumentoDestinatario dest : destinatariosConObservaciones) {
                String nombreDocente = dest.getDocente().getNombreCompleto();
                observacionesCompletas.append("[").append(nombreDocente).append("]: ")
                        .append(dest.getObservaciones());
                if (dest != destinatariosConObservaciones.get(destinatariosConObservaciones.size() - 1)) {
                    observacionesCompletas.append("\n\n");
                }
            }
            dto.setObservaciones(observacionesCompletas.toString());
        }
        
        return dto;
    }

    private DocumentoDTO convertirADTO(Documento documento, Docente docente) {
        DocumentoDTO dto = convertirADTO(documento);
        
        DocumentoDestinatario destinatario = documentoDestinatarioRepository
                .findByDocumentoAndDocente(documento, docente)
                .orElse(null);
        
        if (destinatario != null) {
            dto.setEstadoDestinatario(destinatario.getEstado().name());
            dto.setFirmado(destinatario.getFirmado() != null ? destinatario.getFirmado() : false);
            dto.setFechaFirmado(destinatario.getFechaFirmado());
            dto.setFechaVisto(destinatario.getFechaVisto());
            dto.setObservaciones(destinatario.getObservaciones());
        } else {
            dto.setEstadoDestinatario("NO_ASIGNADO");
            dto.setFirmado(false);
        }
        
        return dto;
    }

    public List<DocumentoDTO> obtenerDocumentosPorRemitente(Long remitenteId) {
        Usuario remitente = usuarioRepository.findById(remitenteId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<Documento> documentos = documentoRepository.findAll()
                .stream()
                .filter(d -> d.getEnviadoPor().getId().equals(remitenteId))
                .collect(Collectors.toList());

        // Cargar destinatarios para incluir observaciones
        documentos.forEach(doc -> {
            doc.getDestinatarios().size(); // Forzar carga lazy
            doc.getDestinatarios().forEach(dest -> {
                dest.getDocente().getNombreCompleto(); // Forzar carga lazy del docente
            });
        });

        return documentos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<DocumentoDTO> obtenerDocumentosObservados() {
        List<Documento> documentos = documentoRepository.findAll()
                .stream()
                .filter(d -> d.getEstado() == Documento.EstadoDocumento.OBSERVADO)
                .collect(Collectors.toList());

        // Cargar destinatarios para incluir observaciones
        documentos.forEach(doc -> {
            doc.getDestinatarios().size(); // Forzar carga lazy
            doc.getDestinatarios().forEach(dest -> {
                dest.getDocente().getNombreCompleto(); // Forzar carga lazy del docente
            });
        });

        return documentos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
}

