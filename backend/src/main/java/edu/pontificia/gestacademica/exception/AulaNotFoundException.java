package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando un aula no es encontrada
 */
public class AulaNotFoundException extends EntityNotFoundException {
    
    public AulaNotFoundException(Long aulaId) {
        super("Aula", aulaId);
    }

    public AulaNotFoundException(String codigo) {
        super("Aula", codigo);
    }
}



