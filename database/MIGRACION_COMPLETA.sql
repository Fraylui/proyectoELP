-- ============================================
-- SCRIPT DE MIGRACIÓN COMPLETA
-- Ejecutar este script completo en PostgreSQL
-- ============================================

-- Conectarse a la base de datos primero:
-- \c escuela_pontificia;

-- 1. Agregar columna requiere_firma a documentos
ALTER TABLE documentos 
ADD COLUMN IF NOT EXISTS requiere_firma BOOLEAN NOT NULL DEFAULT true;

-- Actualizar documentos existentes según la base legal
UPDATE documentos 
SET requiere_firma = CASE 
    WHEN tipo_documento = 'BOLETA_PAGO' THEN false
    ELSE true
END;

-- 2. Agregar campos a documento_destinatarios
ALTER TABLE documento_destinatarios 
ADD COLUMN IF NOT EXISTS fecha_descarga TIMESTAMP;

ALTER TABLE documento_destinatarios 
ADD COLUMN IF NOT EXISTS respuesta_rrhh TEXT;

-- 3. Crear tabla firmas_electronicas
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

-- Crear índices
CREATE INDEX IF NOT EXISTS idx_firma_documento ON firmas_electronicas(documento_id);
CREATE INDEX IF NOT EXISTS idx_firma_docente ON firmas_electronicas(docente_id);
CREATE INDEX IF NOT EXISTS idx_firma_timestamp ON firmas_electronicas(fecha_firma);
CREATE INDEX IF NOT EXISTS idx_firma_documento_destinatario ON firmas_electronicas(documento_destinatario_id);

-- Verificar que todo se creó correctamente
SELECT 
    'documentos.requiere_firma' as columna,
    CASE WHEN EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'documentos' AND column_name = 'requiere_firma'
    ) THEN '✓ Existe' ELSE '✗ No existe' END as estado
UNION ALL
SELECT 
    'documento_destinatarios.fecha_descarga',
    CASE WHEN EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'documento_destinatarios' AND column_name = 'fecha_descarga'
    ) THEN '✓ Existe' ELSE '✗ No existe' END
UNION ALL
SELECT 
    'documento_destinatarios.respuesta_rrhh',
    CASE WHEN EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'documento_destinatarios' AND column_name = 'respuesta_rrhh'
    ) THEN '✓ Existe' ELSE '✗ No existe' END
UNION ALL
SELECT 
    'firmas_electronicas (tabla)',
    CASE WHEN EXISTS (
        SELECT 1 FROM information_schema.tables 
        WHERE table_name = 'firmas_electronicas'
    ) THEN '✓ Existe' ELSE '✗ No existe' END;

-- Mensaje final
DO $$
BEGIN
    RAISE NOTICE '========================================';
    RAISE NOTICE 'Migración completada exitosamente!';
    RAISE NOTICE 'Reinicia el backend de Spring Boot';
    RAISE NOTICE '========================================';
END $$;







