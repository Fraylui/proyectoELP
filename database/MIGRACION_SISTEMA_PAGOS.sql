-- Script de migración para el sistema de pagos integrado
-- Incluye tablas: cortes_pago, boletas_pago y actualización de pagos

-- 1. Agregar columna corte_pago_id a la tabla pagos
ALTER TABLE pagos
ADD COLUMN IF NOT EXISTS corte_pago_id BIGINT;

-- Agregar foreign key
ALTER TABLE pagos
ADD CONSTRAINT fk_pago_corte_pago
FOREIGN KEY (corte_pago_id) REFERENCES cortes_pago(id) ON DELETE SET NULL;

-- Comentario
COMMENT ON COLUMN pagos.corte_pago_id IS 'Corte de pago al que pertenece este pago (quincenal o mensual)';

-- 2. Crear tabla cortes_pago
CREATE TABLE IF NOT EXISTS cortes_pago (
    id BIGSERIAL PRIMARY KEY,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    tipo_corte VARCHAR(20) NOT NULL, -- QUINCENAL o MENSUAL
    nombre_corte VARCHAR(100) NOT NULL,
    estado VARCHAR(50) NOT NULL DEFAULT 'PENDIENTE',
    archivo_pdf_url VARCHAR(500) NOT NULL,
    observaciones_contabilidad TEXT,
    generado_por_id BIGINT NOT NULL,
    fecha_generacion TIMESTAMP NOT NULL,
    enviado_por_id BIGINT,
    fecha_envio_rrhh TIMESTAMP,
    recibido_por_id BIGINT,
    fecha_recepcion_rrhh TIMESTAMP,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP,
    FOREIGN KEY (generado_por_id) REFERENCES usuarios(id) ON DELETE RESTRICT,
    FOREIGN KEY (enviado_por_id) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (recibido_por_id) REFERENCES usuarios(id) ON DELETE SET NULL
);

-- Comentarios en la tabla cortes_pago
COMMENT ON TABLE cortes_pago IS 'Cortes de pago (quincenales o mensuales) enviados desde contabilidad a RRHH';
COMMENT ON COLUMN cortes_pago.tipo_corte IS 'Tipo de corte: QUINCENAL (15 días) o MENSUAL (30 días)';
COMMENT ON COLUMN cortes_pago.estado IS 'Estado del corte: PENDIENTE, ENVIADO_RRHH, RECIBIDO_RRHH, BOLETAS_GENERADAS, EN_PROCESO_FIRMA, COMPLETADO, OBSERVACIONES, CORREGIDO, CANCELADO';
COMMENT ON COLUMN cortes_pago.archivo_pdf_url IS 'Ruta al PDF generado por contabilidad con todos los pagos del corte';
COMMENT ON COLUMN cortes_pago.nombre_corte IS 'Nombre descriptivo del corte (ej: "Corte Quincenal 01-15 Nov 2025")';

-- Índices
CREATE INDEX IF NOT EXISTS idx_corte_fecha_inicio ON cortes_pago(fecha_inicio);
CREATE INDEX IF NOT EXISTS idx_corte_fecha_fin ON cortes_pago(fecha_fin);
CREATE INDEX IF NOT EXISTS idx_corte_tipo ON cortes_pago(tipo_corte);
CREATE INDEX IF NOT EXISTS idx_corte_estado ON cortes_pago(estado);

-- 3. Crear tabla boletas_pago
CREATE TABLE IF NOT EXISTS boletas_pago (
    id BIGSERIAL PRIMARY KEY,
    numero_boleta VARCHAR(50) NOT NULL UNIQUE,
    docente_id BIGINT NOT NULL,
    pago_id BIGINT NOT NULL,
    corte_pago_id BIGINT NOT NULL,
    estado VARCHAR(50) NOT NULL DEFAULT 'GENERADA',
    archivo_pdf_url VARCHAR(500) NOT NULL,
    fecha_generacion DATE NOT NULL,
    generado_por_id BIGINT NOT NULL,
    fecha_envio_docente TIMESTAMP,
    enviado_por_id BIGINT,
    fecha_recepcion_docente TIMESTAMP,
    requiere_firma BOOLEAN NOT NULL DEFAULT TRUE,
    firmado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_firma TIMESTAMP,
    firmado_por_id BIGINT,
    observacion_docente TEXT,
    respuesta_rrhh TEXT,
    ajuste_contabilidad TEXT,
    version INTEGER NOT NULL DEFAULT 1,
    boleta_anterior_id BIGINT,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP,
    FOREIGN KEY (docente_id) REFERENCES docentes(id) ON DELETE CASCADE,
    FOREIGN KEY (pago_id) REFERENCES pagos(id) ON DELETE CASCADE,
    FOREIGN KEY (corte_pago_id) REFERENCES cortes_pago(id) ON DELETE CASCADE,
    FOREIGN KEY (generado_por_id) REFERENCES usuarios(id) ON DELETE RESTRICT,
    FOREIGN KEY (enviado_por_id) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (firmado_por_id) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (boleta_anterior_id) REFERENCES boletas_pago(id) ON DELETE SET NULL
);

-- Comentarios en la tabla boletas_pago
COMMENT ON TABLE boletas_pago IS 'Boletas de pago generadas por RRHH para cada docente';
COMMENT ON COLUMN boletas_pago.numero_boleta IS 'Número único de la boleta (ej: "BOL-2025-11-001")';
COMMENT ON COLUMN boletas_pago.estado IS 'Estado de la boleta: GENERADA, ENVIADA_DOCENTE, RECIBIDA_DOCENTE, FIRMADA, OBSERVACION, EN_REVISION_RRHH, EN_REVISION_CONTABILIDAD, CORREGIDA, RECHAZADA, CANCELADA';
COMMENT ON COLUMN boletas_pago.archivo_pdf_url IS 'Ruta al PDF de la boleta generada por RRHH';
COMMENT ON COLUMN boletas_pago.observacion_docente IS 'Observación registrada por el docente si no está conforme con la boleta';
COMMENT ON COLUMN boletas_pago.respuesta_rrhh IS 'Respuesta de RRHH a la observación del docente';
COMMENT ON COLUMN boletas_pago.ajuste_contabilidad IS 'Descripción del ajuste realizado por contabilidad';
COMMENT ON COLUMN boletas_pago.version IS 'Versión de la boleta (se incrementa en correcciones)';
COMMENT ON COLUMN boletas_pago.boleta_anterior_id IS 'Referencia a la boleta anterior si hubo corrección';

-- Índices
CREATE INDEX IF NOT EXISTS idx_boleta_docente ON boletas_pago(docente_id);
CREATE INDEX IF NOT EXISTS idx_boleta_corte ON boletas_pago(corte_pago_id);
CREATE INDEX IF NOT EXISTS idx_boleta_pago ON boletas_pago(pago_id);
CREATE INDEX IF NOT EXISTS idx_boleta_estado ON boletas_pago(estado);
CREATE INDEX IF NOT EXISTS idx_boleta_firmado ON boletas_pago(firmado);

-- 4. Actualizar foreign key en pagos después de crear la tabla cortes_pago
-- (Si la FK ya existe, esto fallará pero no causará problemas)
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint 
        WHERE conname = 'fk_pago_corte_pago'
    ) THEN
        ALTER TABLE pagos
        ADD CONSTRAINT fk_pago_corte_pago
        FOREIGN KEY (corte_pago_id) REFERENCES cortes_pago(id) ON DELETE SET NULL;
    END IF;
END $$;






