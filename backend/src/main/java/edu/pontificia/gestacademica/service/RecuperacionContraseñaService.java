package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.model.TokenRecuperacion;
import edu.pontificia.gestacademica.model.Usuario;
import edu.pontificia.gestacademica.repository.TokenRecuperacionRepository;
import edu.pontificia.gestacademica.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestionar la recuperación de contraseñas
 */
@Service
public class RecuperacionContraseñaService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TokenRecuperacionRepository tokenRecuperacionRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final SecureRandom random = new SecureRandom();
    private static final int EXPIRACION_MINUTOS = 15;

    /**
     * Genera un código de recuperación y envía email
     */
    @Transactional
    public void solicitarRecuperacionContraseña(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No existe un usuario con ese email"));

        // Invalidar tokens anteriores del usuario
        Optional<TokenRecuperacion> tokenAnterior = tokenRecuperacionRepository
                .findFirstByUsuarioAndUsadoFalseOrderByFechaCreacionDesc(usuario);
        
        if (tokenAnterior.isPresent()) {
            tokenAnterior.get().setUsado(true);
            tokenRecuperacionRepository.save(tokenAnterior.get());
        }

        // Generar nuevo código
        String codigo = generarCodigo();
        LocalDateTime expiracion = LocalDateTime.now().plusMinutes(EXPIRACION_MINUTOS);

        // Crear y guardar token
        TokenRecuperacion token = new TokenRecuperacion();
        token.setUsuario(usuario);
        token.setCodigo(codigo);
        token.setExpiracion(expiracion);
        token.setUsado(false);
        token = tokenRecuperacionRepository.save(token);

        // Enviar email
        emailService.enviarEmailRecuperacionContraseña(email, codigo);
    }

    /**
     * Valida el código y actualiza la contraseña
     */
    @Transactional
    public void resetearContraseña(String codigo, String nuevaContraseña) {
        // Buscar el token más reciente válido por código
        List<TokenRecuperacion> tokens = tokenRecuperacionRepository
                .findByCodigoAndUsadoFalseOrderByFechaCreacionDesc(codigo);
        
        if (tokens.isEmpty()) {
            throw new RuntimeException("Código inválido o expirado");
        }
        
        TokenRecuperacion token = tokens.get(0); // Tomar el más reciente

        // Verificar que el token sea válido
        if (!token.esValido()) {
            throw new RuntimeException("Código inválido o expirado");
        }

        // Obtener usuario
        Usuario usuario = token.getUsuario();

        // Marcar otros tokens como usados
        tokenRecuperacionRepository.marcarOtrosTokensComoUsados(usuario, token.getId());

        // Actualizar contraseña
        usuario.setPassword(passwordEncoder.encode(nuevaContraseña));
        usuarioRepository.save(usuario);

        // Marcar token como usado
        token.setUsado(true);
        tokenRecuperacionRepository.save(token);

        // Enviar email de confirmación
        emailService.enviarEmailConfirmacionCambioContraseña(usuario.getEmail());
    }

    /**
     * Valida el código sin actualizar la contraseña
     */
    @Transactional(readOnly = true)
    public boolean validarCodigo(String codigo, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElse(null);
        
        if (usuario == null) {
            return false;
        }

        Optional<TokenRecuperacion> tokenOpt = tokenRecuperacionRepository
                .findByCodigoAndUsuarioAndUsadoFalse(codigo, usuario);

        return tokenOpt.isPresent() && tokenOpt.get().esValido();
    }

    /**
     * Genera un código numérico aleatorio
     */
    private String generarCodigo() {
        int codigo = 100000 + random.nextInt(900000); // Genera número entre 100000 y 999999
        return String.valueOf(codigo);
    }
}
