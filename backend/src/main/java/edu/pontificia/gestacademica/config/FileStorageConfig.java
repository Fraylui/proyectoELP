package edu.pontificia.gestacademica.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileStorageConfig implements WebMvcConfigurer {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageConfig.class);

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${file.documentos-dir}")
    private String documentosDir;

    @Value("${file.boletas-dir:uploads/boletas/}")
    private String boletasDir;

    @Value("${file.cortes-dir:uploads/cortes/}")
    private String cortesDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get(uploadDir);
        
        try {
            Files.createDirectories(uploadPath);
            Files.createDirectories(Paths.get(documentosDir));
            Files.createDirectories(Paths.get(boletasDir));
            Files.createDirectories(Paths.get(cortesDir));
        } catch (Exception e) {
            logger.error("Error al crear directorios de upload: {}", e.getMessage(), e);
        }

        // Configurar rutas para todos los tipos de archivos
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath.toAbsolutePath() + "/");
        
        // Rutas específicas para boletas y cortes si están en ubicaciones diferentes
        if (!boletasDir.startsWith(uploadDir)) {
            registry.addResourceHandler("/uploads/boletas/**")
                    .addResourceLocations("file:" + Paths.get(boletasDir).toAbsolutePath() + "/");
        }
        
        if (!cortesDir.startsWith(uploadDir)) {
            registry.addResourceHandler("/uploads/cortes/**")
                    .addResourceLocations("file:" + Paths.get(cortesDir).toAbsolutePath() + "/");
        }
    }
}







