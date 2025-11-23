-- Script para agregar campos faltantes a documento_destinatarios
-- Fecha de descarga y respuesta de RRHH

-- Agregar columna fecha_descarga
ALTER TABLE documento_destinatarios 
ADD COLUMN IF NOT EXISTS fecha_descarga TIMESTAMP;

-- Agregar columna respuesta_rrhh
ALTER TABLE documento_destinatarios 
ADD COLUMN IF NOT EXISTS respuesta_rrhh TEXT;

-- Comentarios
COMMENT ON COLUMN documento_destinatarios.fecha_descarga IS 
'Fecha en que el docente descargó el documento';

COMMENT ON COLUMN documento_destinatarios.respuesta_rrhh IS 
'Respuesta de RRHH a las observaciones del docente';

-- Verificar columnas
SELECT column_name, data_type, is_nullable 
FROM information_schema.columns 
WHERE table_name = 'documento_destinatarios' 
  AND column_name IN ('fecha_descarga', 'respuesta_rrhh')
ORDER BY column_name;







