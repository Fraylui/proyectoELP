package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando una operación no está permitida
 */
public class OperacionNoPermitidaException extends BusinessValidationException {
    
    public OperacionNoPermitidaException(String message) {
        super(message);
    }

    public OperacionNoPermitidaException(String message, Throwable cause) {
        super(message, cause);
    }
}



