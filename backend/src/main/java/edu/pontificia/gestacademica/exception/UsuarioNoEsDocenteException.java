package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando un usuario no tiene perfil de docente
 */
public class UsuarioNoEsDocenteException extends BusinessValidationException {
    
    public UsuarioNoEsDocenteException(Long usuarioId) {
        super(String.format("El usuario con ID %d no tiene perfil de docente", usuarioId));
    }

    public UsuarioNoEsDocenteException(String message) {
        super(message);
    }
}



