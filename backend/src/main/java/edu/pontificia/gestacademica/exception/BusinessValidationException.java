package edu.pontificia.gestacademica.exception;

/**
 * Excepción para validaciones de negocio
 */
public class BusinessValidationException extends RuntimeException {
    
    public BusinessValidationException(String message) {
        super(message);
    }

    public BusinessValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}



