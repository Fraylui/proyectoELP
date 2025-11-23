package edu.pontificia.gestacademica.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de caché para el sistema
 * Usa caché en memoria (ConcurrentMapCacheManager)
 * Para producción, considerar usar Redis o Caffeine
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        // Caché en memoria simple para configuraciones
        // En producción, considerar usar Redis para caché distribuido
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager("configuraciones");
        cacheManager.setAllowNullValues(false); // No cachear valores null
        return cacheManager;
    }
}



