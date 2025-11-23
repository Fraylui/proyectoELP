-- Script para hacer nullable la columna aula_id en la tabla horarios
-- Ejecutar en PostgreSQL después de actualizar el modelo

-- Conectarse a la base de datos escuela_pontificia
-- \c escuela_pontificia;

-- Alterar la columna aula_id para permitir valores NULL
ALTER TABLE horarios ALTER COLUMN aula_id DROP NOT NULL;

-- Verificar el cambio
SELECT 
    column_name, 
    is_nullable, 
    data_type 
FROM information_schema.columns 
WHERE table_name = 'horarios' 
AND column_name = 'aula_id';












