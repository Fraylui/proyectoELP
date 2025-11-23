# Instrucciones para Cargar Datos de Prueba para Ana Torres

## 📋 Descripción

Este script carga datos completos de prueba para el usuario **ana.torres@pontificia.edu**, incluyendo:
- ✅ Periodos académicos
- ✅ Ciclos (3, 5, 7)
- ✅ Aulas (Teoría y Laboratorio)
- ✅ Cursos (4 cursos diferentes)
- ✅ Horarios (8 horarios distribuidos en la semana)
- ✅ Asignaciones de cursos al docente

## 🚀 Ejecución del Script

### Opción 1: Usando pgAdmin

1. Abre **pgAdmin**
2. Conéctate a tu base de datos: `escuela_pontificia`
3. Click derecho en la base de datos → **Query Tool**
4. Abre el archivo: `database/DATOS_PRUEBA_ANA_TORRES.sql`
5. Ejecuta el script (F5 o botón "Execute")
6. Verifica que no haya errores

### Opción 2: Usando psql (línea de comandos)

```bash
psql -U tu_usuario -d escuela_pontificia -f database/DATOS_PRUEBA_ANA_TORRES.sql
```

### Opción 3: Desde la terminal del backend

Si tienes acceso a la base de datos desde tu aplicación:

```bash
cd backend
# Conectarte a la base de datos y ejecutar el script
psql -h localhost -U postgres -d escuela_pontificia -f ../database/DATOS_PRUEBA_ANA_TORRES.sql
```

## 📊 Datos que se Cargarán

### 👤 Docente
- **Email**: ana.torres@pontificia.edu
- **Nombre**: Ana Torres
- **DNI**: 12345678
- **Teléfono**: 987654321

### 📅 Periodo
- **Código**: 2025-I
- **Nombre**: Periodo Académico 2025-I
- **Fecha Inicio**: 2025-03-01
- **Fecha Fin**: 2025-07-31
- **Estado**: ACTIVO

### 🎓 Carrera
- **Código**: ING-SIS
- **Nombre**: Ingeniería de Sistemas

### 📚 Ciclos
- **Ciclo 3**: Programación Orientada a Objetos
- **Ciclo 5**: Bases de Datos
- **Ciclo 7**: Ingeniería de Software

### 🏫 Aulas
1. **A-201**: Aula 201 (Teoría, 40 alumnos, Piso 2)
2. **A-305**: Aula 305 (Teoría, 35 alumnos, Piso 3)
3. **LAB-101**: Laboratorio de Sistemas (30 computadoras, Piso 1)

### 📖 Cursos Asignados

1. **POO-2025-I**: Programación Orientada a Objetos
   - Ciclo: 3
   - Créditos: 4
   - Horas Teóricas: 2
   - Horas Prácticas: 2

2. **BD-2025-I**: Bases de Datos
   - Ciclo: 5
   - Créditos: 4
   - Horas Teóricas: 3
   - Horas Prácticas: 1

3. **IS-2025-I**: Ingeniería de Software
   - Ciclo: 7
   - Créditos: 4
   - Horas Teóricas: 2
   - Horas Prácticas: 2

4. **PW-2025-I**: Programación Web
   - Ciclo: 5
   - Créditos: 3
   - Horas Teóricas: 1
   - Horas Prácticas: 2

### ⏰ Horarios Creados

| Curso | Día | Hora | Aula | Tipo |
|-------|-----|------|------|------|
| POO | Lunes | 08:00-10:00 | A-201 | Teoría |
| POO | Miércoles | 14:00-16:00 | LAB-101 | Laboratorio |
| BD | Martes | 08:00-11:00 | A-305 | Teoría |
| BD | Jueves | 10:00-11:00 | LAB-101 | Práctica |
| IS | Miércoles | 08:00-10:00 | A-201 | Teoría |
| IS | Viernes | 14:00-16:00 | LAB-101 | Laboratorio |
| PW | Martes | 14:00-16:00 | LAB-101 | Laboratorio |
| PW | Jueves | 16:00-18:00 | LAB-101 | Laboratorio |

## ✅ Verificación

Después de ejecutar el script, verifica que los datos se hayan cargado correctamente:

### 1. Verificar docente
```sql
SELECT d.*, u.email 
FROM docentes d 
JOIN usuarios u ON d.usuario_id = u.id 
WHERE u.email = 'ana.torres@pontificia.edu';
```

### 2. Verificar asignaciones
```sql
SELECT 
    c.codigo,
    c.nombre,
    ac.estado,
    COUNT(h.id) as horarios
FROM asignaciones_curso ac
JOIN cursos c ON ac.curso_id = c.id
JOIN docentes d ON ac.docente_id = d.id
JOIN usuarios u ON d.usuario_id = u.id
LEFT JOIN horarios h ON h.curso_id = c.id
WHERE u.email = 'ana.torres@pontificia.edu'
GROUP BY c.codigo, c.nombre, ac.estado;
```

### 3. Verificar horarios
```sql
SELECT 
    h.dia_semana,
    h.hora_inicio,
    h.hora_fin,
    c.nombre as curso,
    a.nombre as aula
FROM horarios h
JOIN cursos c ON h.curso_id = c.id
LEFT JOIN aulas a ON h.aula_id = a.id
JOIN asignaciones_curso ac ON ac.curso_id = c.id
JOIN docentes d ON ac.docente_id = d.id
JOIN usuarios u ON d.usuario_id = u.id
WHERE u.email = 'ana.torres@pontificia.edu'
ORDER BY 
    CASE h.dia_semana
        WHEN 'LUNES' THEN 1
        WHEN 'MARTES' THEN 2
        WHEN 'MIERCOLES' THEN 3
        WHEN 'JUEVES' THEN 4
        WHEN 'VIERNES' THEN 5
        WHEN 'SABADO' THEN 6
        WHEN 'DOMINGO' THEN 7
    END,
    h.hora_inicio;
```

## 🔐 Credenciales de Acceso

- **Email**: ana.torres@pontificia.edu
- **Contraseña**: (debe ser la misma que se configuró en el sistema inicial)

Si necesitas restablecer la contraseña, puedes usar:
```
$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
```
(Esta es la contraseña hasheada para "123456")

## 📝 Notas Importantes

1. **El script es idempotente**: Puedes ejecutarlo múltiples veces sin crear duplicados
2. **Verifica errores**: Si hay errores, revisa que las tablas existan y que las relaciones sean correctas
3. **Periodo activo**: El periodo 2025-I se crea con estado ACTIVO, lo que permitirá que los horarios y asistencias funcionen
4. **Asignaciones activas**: Todas las asignaciones se crean con estado ACTIVA

## 🎯 Resultado Esperado

Después de ejecutar el script, Ana Torres debería poder:
- ✅ Iniciar sesión con su email
- ✅ Ver sus horarios en `/docente/horarios`
- ✅ Ver sus 4 cursos asignados
- ✅ Marcar asistencias para cada clase
- ✅ Ver su historial de horas trabajadas
- ✅ Recibir pagos calculados automáticamente

## 🐛 Solución de Problemas

### Error: "usuario no encontrado"
- Asegúrate de que el usuario existe o que el script lo cree correctamente

### Error: "periodo no encontrado"
- Verifica que el periodo 2025-I se haya creado correctamente

### Error: "curso duplicado"
- El script verifica duplicados, pero si persiste, elimina los cursos existentes primero

### Horarios no aparecen
- Verifica que las asignaciones de curso estén en estado ACTIVA
- Verifica que los horarios estén asociados al periodo correcto






