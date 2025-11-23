package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando un periodo no es encontrado
 */
public class PeriodoNotFoundException extends EntityNotFoundException {
    
    public PeriodoNotFoundException(Long periodoId) {
        super("Periodo", periodoId);
    }

    public PeriodoNotFoundException(String codigo) {
        super("Periodo", codigo);
    }
}



