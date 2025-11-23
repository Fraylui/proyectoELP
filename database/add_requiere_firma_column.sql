-- Script para agregar la columna requiere_firma a la tabla documentos
-- BASE LEGAL: Ley de Simplificación para la Emisión, Remisión y Conservación de Documentos en Materia Laboral
-- Algunos documentos requieren firma electrónica, otros no

-- Agregar columna requiere_firma (boolean, default true)
ALTER TABLE documentos 
ADD COLUMN IF NOT EXISTS requiere_firma BOOLEAN NOT NULL DEFAULT true;

-- Actualizar documentos existentes según la base legal:
-- CONTRATO, RESOLUCION, CITACION, MEMORANDUM, OTRO -> requieren firma (true)
-- BOLETA_PAGO -> NO requiere firma de recepción del trabajador (false)
UPDATE documentos 
SET requiere_firma = CASE 
    WHEN tipo_documento = 'BOLETA_PAGO' THEN false
    ELSE true
END;

-- Comentario en la columna
COMMENT ON COLUMN documentos.requiere_firma IS 
'Indica si el documento requiere firma electrónica según la base legal. BOLETA_PAGO no requiere firma de recepción del trabajador.';

-- Verificar la columna fue creada
SELECT column_name, data_type, column_default, is_nullable 
FROM information_schema.columns 
WHERE table_name = 'documentos' AND column_name = 'requiere_firma';

