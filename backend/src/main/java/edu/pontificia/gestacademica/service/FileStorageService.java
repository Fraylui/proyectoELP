package edu.pontificia.gestacademica.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final byte[] PDF_MAGIC_BYTES = {0x25, 0x50, 0x44, 0x46, 0x2D}; // "%PDF-"

    @Value("${file.documentos-dir:uploads/documentos/}")
    private String documentosDir;

    @Value("${file.evidencias-dir:uploads/evidencias/}")
    private String evidenciasDir;

    @Value("${file.temp-dir:uploads/temp/}")
    private String tempDir;

    /**
     * Valida que un archivo sea un PDF real verificando los magic bytes (headers)
     */
    private void validarArchivoPDF(MultipartFile archivo) throws IOException {
        // Validar Content-Type
        String contentType = archivo.getContentType();
        if (contentType == null || !contentType.equals("application/pdf")) {
            throw new IllegalArgumentException("Solo se permiten archivos PDF");
        }

        // Validar magic bytes (headers del archivo) - más seguro que solo Content-Type
        byte[] primerosBytes = new byte[PDF_MAGIC_BYTES.length];
        try (java.io.InputStream inputStream = archivo.getInputStream()) {
            int bytesLeidos = inputStream.read(primerosBytes);
            if (bytesLeidos != PDF_MAGIC_BYTES.length) {
                throw new IllegalArgumentException("El archivo no es un PDF válido");
            }
            
            // Verificar que los primeros bytes sean "%PDF-"
            for (int i = 0; i < PDF_MAGIC_BYTES.length; i++) {
                if (primerosBytes[i] != PDF_MAGIC_BYTES[i]) {
                    throw new IllegalArgumentException("El archivo no es un PDF válido. Los headers no coinciden.");
                }
            }
        }
    }

    public String guardarDocumento(MultipartFile archivo, String tipoDocumento) throws IOException {
        // Validar que sea PDF (Content-Type y magic bytes)
        validarArchivoPDF(archivo);

        // Validar tamaño (10MB máximo)
        long maxSize = 10 * 1024 * 1024; // 10MB
        if (archivo.getSize() > maxSize) {
            throw new IllegalArgumentException("El archivo excede el tamaño máximo de 10MB");
        }

        // Crear directorio si no existe
        Path uploadPath = Paths.get(documentosDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generar nombre único
        String nombreOriginal = archivo.getOriginalFilename();
        String extension = nombreOriginal != null && nombreOriginal.contains(".") 
                ? nombreOriginal.substring(nombreOriginal.lastIndexOf(".")) 
                : ".pdf";
        String nombreArchivo = UUID.randomUUID().toString() + extension;

        // Guardar archivo
        Path targetLocation = uploadPath.resolve(nombreArchivo);
        Files.copy(archivo.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        // Retornar ruta relativa
        return documentosDir + nombreArchivo;
    }

    public String guardarEvidencia(MultipartFile archivo) throws IOException {
        // Validar que sea PDF (Content-Type y magic bytes)
        validarArchivoPDF(archivo);

        Path uploadPath = Paths.get(evidenciasDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String nombreArchivo = UUID.randomUUID().toString() + ".pdf";
        Path targetLocation = uploadPath.resolve(nombreArchivo);
        Files.copy(archivo.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        return evidenciasDir + nombreArchivo;
    }

    public byte[] leerArchivo(String rutaArchivo) throws IOException {
        Path archivoPath = Paths.get(rutaArchivo);
        if (!Files.exists(archivoPath)) {
            throw new IOException("Archivo no encontrado: " + rutaArchivo);
        }
        return Files.readAllBytes(archivoPath);
    }

    public boolean eliminarArchivo(String rutaArchivo) {
        try {
            Path archivoPath = Paths.get(rutaArchivo);
            return Files.deleteIfExists(archivoPath);
        } catch (IOException e) {
            return false;
        }
    }
}










