-- Migración para agregar tabla de tokens de recuperación de contraseña

-- Crear tabla de tokens de recuperación
CREATE TABLE IF NOT EXISTS tokens_recuperacion (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    codigo VARCHAR(10) NOT NULL UNIQUE,
    expiracion TIMESTAMP NOT NULL,
    usado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_token_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- Crear índices para optimizar búsquedas
CREATE INDEX IF NOT EXISTS idx_token_codigo ON tokens_recuperacion(codigo);
CREATE INDEX IF NOT EXISTS idx_token_usuario ON tokens_recuperacion(usuario_id);
CREATE INDEX IF NOT EXISTS idx_token_expiracion ON tokens_recuperacion(expiracion);
CREATE INDEX IF NOT EXISTS idx_token_usado ON tokens_recuperacion(usado);

-- Comentarios para documentación
COMMENT ON TABLE tokens_recuperacion IS 'Tabla para almacenar tokens de recuperación de contraseña';
COMMENT ON COLUMN tokens_recuperacion.codigo IS 'Código de 6 dígitos para recuperación';
COMMENT ON COLUMN tokens_recuperacion.expiracion IS 'Fecha y hora de expiración del token (15 minutos desde creación)';
COMMENT ON COLUMN tokens_recuperacion.usado IS 'Indica si el token ya fue utilizado para resetear la contraseña';





