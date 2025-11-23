package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando se intenta realizar una operación con un docente inactivo
 */
public class DocenteNoActivoException extends BusinessValidationException {
    
    public DocenteNoActivoException(Long docenteId) {
        super(String.format("El docente con ID %d no está activo", docenteId));
    }

    public DocenteNoActivoException(String message) {
        super(message);
    }
}



