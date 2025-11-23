package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando un pago no es encontrado
 */
public class PagoNotFoundException extends EntityNotFoundException {
    
    public PagoNotFoundException(Long pagoId) {
        super("Pago", pagoId);
    }
}



