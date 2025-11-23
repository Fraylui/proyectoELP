package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando una carrera no es encontrada
 */
public class CarreraNotFoundException extends EntityNotFoundException {
    
    public CarreraNotFoundException(Long carreraId) {
        super("Carrera", carreraId);
    }

    public CarreraNotFoundException(String codigo) {
        super("Carrera", codigo);
    }
}



