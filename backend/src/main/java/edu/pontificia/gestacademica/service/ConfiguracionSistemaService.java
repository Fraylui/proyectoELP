package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.model.ConfiguracionSistema;
import edu.pontificia.gestacademica.repository.ConfiguracionSistemaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar configuraciones del sistema con caché
 * Las configuraciones se cachean para evitar múltiples consultas a BD
 */
@Service
public class ConfiguracionSistemaService {

    private static final Logger logger = LoggerFactory.getLogger(ConfiguracionSistemaService.class);

    @Autowired
    private ConfiguracionSistemaRepository configuracionSistemaRepository;

    /**
     * Obtiene todas las configuraciones (con caché)
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "configuraciones", key = "'all'")
    public List<ConfiguracionSistema> obtenerTodas() {
        logger.debug("Cargando todas las configuraciones desde BD");
        return configuracionSistemaRepository.findAll();
    }

    /**
     * Obtiene una configuración por clave (con caché)
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "configuraciones", key = "#clave")
    public ConfiguracionSistema obtenerPorClave(String clave) {
        logger.debug("Cargando configuración '{}' desde BD", clave);
        return configuracionSistemaRepository.findByClave(clave)
                .orElse(null);
    }

    /**
     * Obtiene el valor de una configuración como String
     */
    @Transactional(readOnly = true)
    public String obtenerValor(String clave) {
        ConfiguracionSistema config = obtenerPorClave(clave);
        return config != null ? config.getValor() : null;
    }

    /**
     * Obtiene el valor de una configuración como Integer
     */
    @Transactional(readOnly = true)
    public Integer obtenerValorInteger(String clave, Integer valorPorDefecto) {
        try {
            ConfiguracionSistema config = obtenerPorClave(clave);
            if (config != null && config.getValor() != null) {
                return Integer.parseInt(config.getValor());
            }
        } catch (NumberFormatException e) {
            logger.warn("Error al parsear configuración '{}' como Integer: {}", clave, e.getMessage());
        }
        return valorPorDefecto;
    }

    /**
     * Obtiene el valor de una configuración como BigDecimal
     */
    @Transactional(readOnly = true)
    public BigDecimal obtenerValorBigDecimal(String clave, BigDecimal valorPorDefecto) {
        try {
            ConfiguracionSistema config = obtenerPorClave(clave);
            if (config != null && config.getValor() != null) {
                return new BigDecimal(config.getValor());
            }
        } catch (NumberFormatException e) {
            logger.warn("Error al parsear configuración '{}' como BigDecimal: {}", clave, e.getMessage());
        }
        return valorPorDefecto;
    }

    /**
     * Obtiene el valor de una configuración como Boolean
     */
    @Transactional(readOnly = true)
    public Boolean obtenerValorBoolean(String clave, Boolean valorPorDefecto) {
        ConfiguracionSistema config = obtenerPorClave(clave);
        if (config != null && config.getValor() != null) {
            return Boolean.parseBoolean(config.getValor());
        }
        return valorPorDefecto;
    }

    /**
     * Actualiza una configuración y limpia el caché
     */
    @Transactional
    @CacheEvict(value = "configuraciones", allEntries = true)
    public ConfiguracionSistema actualizar(ConfiguracionSistema configuracion) {
        logger.info("Actualizando configuración '{}' y limpiando caché", configuracion.getClave());
        return configuracionSistemaRepository.save(configuracion);
    }

    /**
     * Crea una nueva configuración y limpia el caché
     */
    @Transactional
    @CacheEvict(value = "configuraciones", allEntries = true)
    public ConfiguracionSistema crear(ConfiguracionSistema configuracion) {
        logger.info("Creando configuración '{}' y limpiando caché", configuracion.getClave());
        return configuracionSistemaRepository.save(configuracion);
    }

    /**
     * Obtiene todas las configuraciones como mapa (para uso en dashboards)
     */
    @Transactional(readOnly = true)
    public Map<String, String> obtenerComoMapa() {
        List<ConfiguracionSistema> configs = obtenerTodas();
        return configs.stream()
                .collect(Collectors.toMap(
                        ConfiguracionSistema::getClave,
                        ConfiguracionSistema::getValor,
                        (v1, v2) -> v1 // En caso de duplicados, tomar el primero
                ));
    }

    /**
     * Limpia el caché de configuraciones (útil para testing o actualizaciones manuales)
     */
    @CacheEvict(value = "configuraciones", allEntries = true)
    public void limpiarCache() {
        logger.debug("Cache de configuraciones limpiado");
    }
}

