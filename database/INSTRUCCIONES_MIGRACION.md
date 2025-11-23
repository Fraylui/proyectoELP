# 📋 Instrucciones para Ejecutar la Migración de Firma Electrónica

## ⚠️ IMPORTANTE
Debes ejecutar el script SQL antes de usar el sistema de firma electrónica.

## Opción 1: Usando pgAdmin (Recomendado)

1. Abre **pgAdmin**
2. Conéctate a tu servidor PostgreSQL
3. Selecciona la base de datos `escuela_pontificia`
4. Haz clic derecho en la base de datos → **Query Tool**
5. Abre el archivo `database/add_firma_electronica.sql`
6. Copia todo el contenido y pégalo en el Query Tool
7. Haz clic en **Execute** (▶️) o presiona `F5`
8. Verifica que no haya errores

## Opción 2: Usando psql desde la línea de comandos

Si tienes PostgreSQL instalado y `psql` en tu PATH:

```bash
# Conéctate a PostgreSQL
psql -U postgres -d escuela_pontificia

# En la consola de psql, ejecuta:
\i database/add_firma_electronica.sql

# O directamente:
psql -U postgres -d escuela_pontificia -f database/add_firma_electronica.sql
```

## Opción 3: Desde el archivo SQL directamente

Si no tienes acceso a pgAdmin o psql, puedes copiar y pegar el contenido del archivo `database/add_firma_electronica.sql` en cualquier cliente SQL que tengas configurado.

## Verificar que funcionó

Después de ejecutar el script, verifica con esta consulta:

```sql
-- Verificar que la columna requiere_firma existe
SELECT column_name, data_type, column_default, is_nullable 
FROM information_schema.columns 
WHERE table_name = 'documentos' AND column_name = 'requiere_firma';

-- Verificar que la tabla firmas_electronicas existe
SELECT table_name 
FROM information_schema.tables 
WHERE table_name = 'firmas_electronicas';

-- Ver estructura de firmas_electronicas
\d firmas_electronicas
```

## ⚠️ Si hay errores

Si ves errores como "la columna ya existe" o "la tabla ya existe", no hay problema. Los comandos usan `IF NOT EXISTS` para evitar errores en caso de que ya existan.

## Después de ejecutar

1. Reinicia el backend de Spring Boot
2. Verifica que la aplicación inicie sin errores
3. Prueba crear un documento nuevo - debería funcionar correctamente







