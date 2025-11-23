# 🚨 IMPORTANTE: Ejecutar Migración SQL

## Error Actual
El error que estás viendo es porque falta la columna `requiere_firma` en la base de datos.

## Solución Rápida

### Opción 1: Usando pgAdmin (Recomendado)

1. Abre **pgAdmin**
2. Conéctate a tu servidor PostgreSQL
3. Haz clic derecho en la base de datos `escuela_pontificia`
4. Selecciona **Query Tool**
5. Abre el archivo `database/MIGRACION_COMPLETA.sql`
6. Copia TODO el contenido
7. Pégalo en el Query Tool
8. Haz clic en **Execute** (▶️) o presiona `F5`
9. Deberías ver mensajes de éxito

### Opción 2: Desde la línea de comandos

Si tienes `psql` instalado y en tu PATH:

```bash
# Conéctate a PostgreSQL
psql -U postgres -d escuela_pontificia

# Luego ejecuta:
\i database/MIGRACION_COMPLETA.sql
```

### Opción 3: Copiar y pegar directamente

Si no tienes acceso a pgAdmin, puedes copiar este SQL y ejecutarlo en cualquier cliente SQL:

```sql
-- Agregar columna requiere_firma
ALTER TABLE documentos 
ADD COLUMN IF NOT EXISTS requiere_firma BOOLEAN NOT NULL DEFAULT true;

UPDATE documentos 
SET requiere_firma = CASE 
    WHEN tipo_documento = 'BOLETA_PAGO' THEN false
    ELSE true
END;

-- Agregar campos a documento_destinatarios
ALTER TABLE documento_destinatarios 
ADD COLUMN IF NOT EXISTS fecha_descarga TIMESTAMP;

ALTER TABLE documento_destinatarios 
ADD COLUMN IF NOT EXISTS respuesta_rrhh TEXT;
```

## Después de Ejecutar

1. **Reinicia el backend de Spring Boot** (Ctrl + C y luego `mvn spring-boot:run`)
2. Recarga la página en el navegador
3. El error debería desaparecer

## Verificar que Funcionó

Ejecuta esta consulta para verificar:

```sql
SELECT column_name 
FROM information_schema.columns 
WHERE table_name = 'documentos' 
  AND column_name = 'requiere_firma';
```

Si devuelve una fila, ¡está funcionando!







