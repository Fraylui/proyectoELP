package edu.pontificia.gestacademica.exception;

/**
 * Excepción base para entidades no encontradas
 */
public class EntityNotFoundException extends RuntimeException {
    
    private final String entityName;
    private final Long entityId;

    public EntityNotFoundException(String entityName, Long entityId) {
        super(String.format("%s con ID %d no encontrado", entityName, entityId));
        this.entityName = entityName;
        this.entityId = entityId;
    }

    public EntityNotFoundException(String entityName, String identifier) {
        super(String.format("%s '%s' no encontrado", entityName, identifier));
        this.entityName = entityName;
        this.entityId = null;
    }

    public EntityNotFoundException(String message) {
        super(message);
        this.entityName = null;
        this.entityId = null;
    }

    public String getEntityName() {
        return entityName;
    }

    public Long getEntityId() {
        return entityId;
    }
}



