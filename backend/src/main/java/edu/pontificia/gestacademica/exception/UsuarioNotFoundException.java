package edu.pontificia.gestacademica.exception;

/**
 * Excepción lanzada cuando un usuario no es encontrado
 */
public class UsuarioNotFoundException extends EntityNotFoundException {
    
    public UsuarioNotFoundException(Long usuarioId) {
        super("Usuario", usuarioId);
    }

    public UsuarioNotFoundException(String email) {
        super("Usuario", email);
    }

    public UsuarioNotFoundException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }
}



