package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando un curso no es encontrado
 */
public class CursoNotFoundException extends EntityNotFoundException {
    
    public CursoNotFoundException(Long cursoId) {
        super("Curso", cursoId);
    }

    public CursoNotFoundException(String codigo) {
        super("Curso", codigo);
    }
}



