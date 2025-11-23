-- Script SQL para hacer nullable la columna aula_id en la tabla horarios
-- Ejecutar en PostgreSQL: psql -U postgres -d escuela_pontificia -f ALTER_horarios_aula_nullable.sql

-- Conectarse a la base de datos (ejecutar desde psql o pgAdmin)
\c escuela_pontificia;

-- Verificar el estado actual
SELECT 
    column_name, 
    is_nullable, 
    data_type 
FROM information_schema.columns 
WHERE table_name = 'horarios' 
AND column_name = 'aula_id';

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












