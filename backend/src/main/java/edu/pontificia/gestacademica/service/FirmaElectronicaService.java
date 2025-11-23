package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Servicio para manejar firmas electrónicas según Ley Nº 27269
 * y Artículo 141-A del Código Civil (firma digital)
 */
@Service
public class FirmaElectronicaService {

    @Autowired
    private FirmaElectronicaRepository firmaElectronicaRepository;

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
    private PasswordEncoder passwordEncoder;

    /**
     * Determina si un tipo de documento requiere firma según la base legal
     * BASE LEGAL: Ley de Simplificación para la Emisión, Remisión y Conservación de Documentos en Materia Laboral
     * 
     * Reglas:
     * - CONTRATO: Requiere firma (documento laboral obligatorio)
     * - RESOLUCION: Requiere firma (documento oficial)
     * - CITACION: Requiere firma (documento formal)
     * - MEMORANDUM: Requiere firma (documento formal)
     * - BOLETA_PAGO: NO requiere firma de recepción del trabajador (según la ley)
     * - OTRO: Requiere firma por defecto (configurable)
     */
    public static boolean requiereFirma(Documento.TipoDocumento tipoDocumento) {
        return switch (tipoDocumento) {
            case CONTRATO, RESOLUCION, CITACION, MEMORANDUM, OTRO -> true;
            case BOLETA_PAGO -> false; // Según la ley, no se requiere firma de recepción del trabajador
        };
    }

    /**
     * Crea una firma electrónica para un documento
     * Cumple con Ley Nº 27269 - Ley de Firmas y Certificados Digitales
     * REQUIERE validación de identidad mediante contraseña
     */
    @Transactional
    public FirmaElectronica crearFirmaElectronica(Long documentoId, String comentarios, 
                                                  String contraseña, String certificadoDigital, 
                                                  HttpServletRequest request) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }

        // VALIDAR CONTRASEÑA para verificar identidad del docente según Ley Nº 27269
        // La firma electrónica debe identificar específicamente al firmante
        if (contraseña == null || contraseña.trim().isEmpty()) {
            throw new RuntimeException("La contraseña es requerida para verificar su identidad al firmar electrónicamente");
        }

        // Verificar que la contraseña sea correcta
        if (!passwordEncoder.matches(contraseña, usuario.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta. No se puede verificar su identidad para la firma electrónica");
        }

        Docente docente = usuario.getDocente();
        Documento documento = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

        // Validar que el documento requiera firma
        if (!documento.getRequiereFirma()) {
            throw new RuntimeException("Este documento no requiere firma electrónica según la base legal");
        }

        DocumentoDestinatario destinatario = documentoDestinatarioRepository
                .findByDocumentoAndDocente(documento, docente)
                .orElseThrow(() -> new RuntimeException("No eres destinatario de este documento"));

        // Validar que no haya una firma previa
        Optional<FirmaElectronica> firmaExistente = firmaElectronicaRepository
                .findByDocumentoDestinatario(destinatario);
        if (firmaExistente.isPresent()) {
            throw new RuntimeException("Ya existe una firma electrónica para este documento");
        }

        // Validar integridad del documento
        byte[] archivoBytes;
        try {
            archivoBytes = fileStorageService.leerArchivo(documento.getArchivoUrl());
        } catch (Exception e) {
            throw new RuntimeException("Error al leer el documento: " + e.getMessage());
        }

        String hashDocumento = calcularSHA256(archivoBytes);
        if (!hashDocumento.equals(documento.getHashSHA256())) {
            // Marcar documento como comprometido
            documento.setEstado(Documento.EstadoDocumento.COMPROMETIDO);
            documentoRepository.save(documento);
            throw new RuntimeException("El documento ha sido modificado. No se puede firmar por seguridad.");
        }

        // Crear firma electrónica
        FirmaElectronica firma = new FirmaElectronica();
        firma.setDocumento(documento);
        firma.setDocente(docente);
        firma.setDocumentoDestinatario(destinatario);
        
        // Tipo de firma: ELECTRONICA según Ley 27269
        firma.setTipoFirma(FirmaElectronica.TipoFirma.ELECTRONICA);
        firma.setHashDocumento(hashDocumento);
        
        // Certificado digital (si se proporciona)
        if (certificadoDigital != null && !certificadoDigital.isEmpty()) {
            firma.setCertificadoDigital(certificadoDigital);
        }
        
        // Calcular hash de la firma
        String datosFirma = documento.getId() + "|" + docente.getId() + "|" + hashDocumento + "|" + LocalDateTime.now();
        String hashFirma = calcularSHA256(datosFirma.getBytes());
        firma.setHashFirma(hashFirma);
        
        // Información del firmante
        firma.setIdentificadorFirmante(docente.getDni());
        firma.setNombreFirmante(docente.getNombreCompleto());
        
        // Información de contexto
        if (request != null) {
            firma.setIpAddress(obtenerIpCliente(request));
            firma.setUserAgent(request.getHeader("User-Agent"));
        }
        
        firma.setIntegridadVerificada(true);
        firma.setComentarios(comentarios);
        firma.setEstado(FirmaElectronica.EstadoFirma.VALIDA);
        firma.setFechaFirma(LocalDateTime.now());

        firma = firmaElectronicaRepository.save(firma);

        // Actualizar DocumentoDestinatario
        destinatario.setFirmado(true);
        destinatario.setFechaFirmado(LocalDateTime.now());
        destinatario.setEstado(DocumentoDestinatario.EstadoDocumento.FIRMADO);
        if (comentarios != null && !comentarios.isEmpty()) {
            destinatario.setObservaciones(comentarios);
        }
        documentoDestinatarioRepository.save(destinatario);

        // Actualizar estado del documento si todos firmaron
        long totalDestinatarios = documento.getDestinatarios().size();
        long firmados = documento.getDestinatarios().stream()
                .filter(DocumentoDestinatario::getFirmado)
                .count();

        if (firmados == totalDestinatarios) {
            documento.setEstado(Documento.EstadoDocumento.FIRMADO);
            documentoRepository.save(documento);
        }

        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.FIRMAR_DOCUMENTO,
                "FirmaElectronica",
                firma.getId(),
                null,
                firma.getIpAddress(),
                firma.getUserAgent(),
                true,
                null
        );

        return firma;
    }

    /**
     * Valida la integridad de una firma electrónica
     */
    public boolean validarIntegridadFirma(Long firmaId) {
        FirmaElectronica firma = firmaElectronicaRepository.findById(firmaId)
                .orElseThrow(() -> new RuntimeException("Firma no encontrada"));

        Documento documento = firma.getDocumento();

        try {
            byte[] archivoBytes = fileStorageService.leerArchivo(documento.getArchivoUrl());
            String hashActual = calcularSHA256(archivoBytes);

            boolean integridadOk = hashActual.equals(firma.getHashDocumento()) && 
                                  hashActual.equals(documento.getHashSHA256());

            if (!integridadOk) {
                firma.setIntegridadVerificada(false);
                firma.setEstado(FirmaElectronica.EstadoFirma.COMPROMETIDA);
                firmaElectronicaRepository.save(firma);
                
                documento.setEstado(Documento.EstadoDocumento.COMPROMETIDO);
                documentoRepository.save(documento);
            }

            return integridadOk;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Obtiene la firma electrónica de un documento para un docente
     */
    public Optional<FirmaElectronica> obtenerFirmaPorDocumentoYDocente(Long documentoId, Long docenteId) {
        Documento documento = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new RuntimeException("Documento no encontrado"));
        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));
        return firmaElectronicaRepository.findByDocumentoAndDocente(documento, docente);
    }

    private String calcularSHA256(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            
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

    private String obtenerIpCliente(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}

