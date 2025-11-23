package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando un horario no es encontrado
 */
public class HorarioNotFoundException extends EntityNotFoundException {
    
    public HorarioNotFoundException(Long horarioId) {
        super("Horario", horarioId);
    }
}



