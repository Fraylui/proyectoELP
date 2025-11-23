package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando un trámite no es encontrado
 */
public class TramiteNotFoundException extends EntityNotFoundException {
    
    public TramiteNotFoundException(Long tramiteId) {
        super("Trámite", tramiteId);
    }
}



