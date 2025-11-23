-- Script de migración para agregar soporte de firma electrónica
-- BASE LEGAL: Ley Nº 27269 - Ley de Firmas y Certificados Digitales

-- 1. Agregar columna requiere_firma a la tabla documentos
ALTER TABLE documentos 
ADD COLUMN IF NOT EXISTS requiere_firma BOOLEAN NOT NULL DEFAULT true;

-- Actualizar documentos existentes según la base legal:
-- BOLETA_PAGO -> NO requiere firma de recepción del trabajador
UPDATE documentos 
SET requiere_firma = CASE 
    WHEN tipo_documento = 'BOLETA_PAGO' THEN false
    ELSE true
END;

-- Comentario en la columna
COMMENT ON COLUMN documentos.requiere_firma IS 
'Indica si el documento requiere firma electrónica según la base legal. BOLETA_PAGO no requiere firma de recepción del trabajador.';

-- 2. Crear tabla firmas_electronicas
CREATE TABLE IF NOT EXISTS firmas_electronicas (
    id BIGSERIAL PRIMARY KEY,
    documento_id BIGINT NOT NULL,
    docente_id BIGINT NOT NULL,
    documento_destinatario_id BIGINT NOT NULL,
    tipo_firma VARCHAR(20) NOT NULL CHECK (tipo_firma IN ('ELECTRONICA', 'DIGITAL')),
    hash_documento VARCHAR(64) NOT NULL,
    certificado_digital TEXT,
    hash_firma VARCHAR(64) NOT NULL,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    fecha_firma TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    identificador_firmante VARCHAR(20) NOT NULL,
    nombre_firmante VARCHAR(200) NOT NULL,
    integridad_verificada BOOLEAN NOT NULL DEFAULT true,
    comentarios TEXT,
    estado VARCHAR(20) NOT NULL DEFAULT 'VALIDA' CHECK (estado IN ('VALIDA', 'REVOCADA', 'COMPROMETIDA')),
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_firma_documento FOREIGN KEY (documento_id) 
        REFERENCES documentos(id) ON DELETE CASCADE,
    CONSTRAINT fk_firma_docente FOREIGN KEY (docente_id) 
        REFERENCES docentes(id) ON DELETE CASCADE,
    CONSTRAINT fk_firma_documento_destinatario FOREIGN KEY (documento_destinatario_id) 
        REFERENCES documento_destinatarios(id) ON DELETE CASCADE
);

-- Crear índices para optimizar consultas
CREATE INDEX IF NOT EXISTS idx_firma_documento ON firmas_electronicas(documento_id);
CREATE INDEX IF NOT EXISTS idx_firma_docente ON firmas_electronicas(docente_id);
CREATE INDEX IF NOT EXISTS idx_firma_timestamp ON firmas_electronicas(fecha_firma);
CREATE INDEX IF NOT EXISTS idx_firma_documento_destinatario ON firmas_electronicas(documento_destinatario_id);

-- Comentarios en la tabla
COMMENT ON TABLE firmas_electronicas IS 
'Tabla para almacenar firmas electrónicas según Ley Nº 27269 y Art. 141-A del Código Civil';

COMMENT ON COLUMN firmas_electronicas.tipo_firma IS 
'Tipo de firma: ELECTRONICA (según Ley 27269) o DIGITAL (según Art. 141-A Código Civil)';

COMMENT ON COLUMN firmas_electronicas.hash_documento IS 
'Hash SHA-256 del documento en el momento de la firma para validación de integridad';

COMMENT ON COLUMN firmas_electronicas.certificado_digital IS 
'Certificado digital del firmante en base64 (opcional)';

COMMENT ON COLUMN firmas_electronicas.hash_firma IS 
'Hash SHA-256 de la firma para validación posterior';

COMMENT ON COLUMN firmas_electronicas.integridad_verificada IS 
'Indica si el documento ha sido modificado después de la firma';

-- Verificar que las columnas fueron creadas
SELECT 
    table_name, 
    column_name, 
    data_type, 
    column_default, 
    is_nullable 
FROM information_schema.columns 
WHERE table_name IN ('documentos', 'firmas_electronicas') 
    AND column_name IN ('requiere_firma', 'tipo_firma', 'hash_documento')
ORDER BY table_name, column_name;







