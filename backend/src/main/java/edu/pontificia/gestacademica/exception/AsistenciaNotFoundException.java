package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando una asistencia no es encontrada
 */
public class AsistenciaNotFoundException extends EntityNotFoundException {
    
    public AsistenciaNotFoundException(Long asistenciaId) {
        super("Asistencia", asistenciaId);
    }
}



