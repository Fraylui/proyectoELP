package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando un docente no es encontrado
 */
public class DocenteNotFoundException extends EntityNotFoundException {
    
    public DocenteNotFoundException(Long docenteId) {
        super("Docente", docenteId);
    }

    public DocenteNotFoundException(String identifier) {
        super("Docente", identifier);
    }

    public DocenteNotFoundException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }
}



