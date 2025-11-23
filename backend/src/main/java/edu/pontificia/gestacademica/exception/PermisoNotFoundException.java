package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando un permiso no es encontrado
 */
public class PermisoNotFoundException extends EntityNotFoundException {
    
    public PermisoNotFoundException(Long permisoId) {
        super("Permiso", permisoId);
    }
}



