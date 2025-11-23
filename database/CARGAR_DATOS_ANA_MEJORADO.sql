-- Script CORREGIDO para cargar datos de prueba para ana.torres@pontificia.edu
-- Este script corrige todos los errores identificados y usa los nombres correctos de columnas

-- ============================================
-- 1. VERIFICAR/CREAR DOCENTE ANA TORRES
-- ============================================

DO $$
DECLARE
    v_docente_id BIGINT;
    v_usuario_id BIGINT;
    v_periodo_id BIGINT;
    v_carrera_id BIGINT;
    v_ciclo_3_id BIGINT;
    v_ciclo_5_id BIGINT;
    v_ciclo_7_id BIGINT;
    v_aula_1_id BIGINT;
    v_aula_2_id BIGINT;
    v_aula_lab_id BIGINT;
    v_curso_1_id BIGINT;
    v_curso_2_id BIGINT;
    v_curso_3_id BIGINT;
    v_curso_4_id BIGINT;
    v_rol_docente_id BIGINT;
BEGIN
    -- Buscar usuario existente
    SELECT id INTO v_usuario_id FROM usuarios WHERE email = 'ana.torres@pontificia.edu';
    
    -- Si el usuario no existe, crearlo
    IF v_usuario_id IS NULL THEN
        INSERT INTO usuarios (email, password, activo, fecha_creacion, ultimo_acceso)
        VALUES ('ana.torres@pontificia.edu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', true, NOW(), NOW())
        RETURNING id INTO v_usuario_id;
        
        -- Obtener rol DOCENTE
        SELECT id INTO v_rol_docente_id FROM roles WHERE nombre = 'DOCENTE';
        
        -- Asignar rol DOCENTE al usuario
        IF v_rol_docente_id IS NOT NULL THEN
            INSERT INTO usuario_roles (usuario_id, rol_id)
            VALUES (v_usuario_id, v_rol_docente_id)
            ON CONFLICT DO NOTHING;
        END IF;
    ELSE
        -- Si el usuario existe, asegurar que tenga el rol DOCENTE
        SELECT id INTO v_rol_docente_id FROM roles WHERE nombre = 'DOCENTE';
        IF v_rol_docente_id IS NOT NULL THEN
            INSERT INTO usuario_roles (usuario_id, rol_id)
            VALUES (v_usuario_id, v_rol_docente_id)
            ON CONFLICT DO NOTHING;
        END IF;
    END IF;
    
    -- Buscar o crear docente
    SELECT id INTO v_docente_id FROM docentes WHERE usuario_id = v_usuario_id;
    
    IF v_docente_id IS NULL THEN
        INSERT INTO docentes (dni, nombres, apellidos, email, telefono, activo, usuario_id, fecha_creacion, fecha_actualizacion)
        VALUES ('12345678', 'Ana', 'Torres', 'ana.torres@pontificia.edu', '987654321', true, v_usuario_id, NOW(), NOW())
        RETURNING id INTO v_docente_id;
    END IF;

    -- ============================================
    -- 2. CREAR PERIODOS
    -- ============================================
    
    SELECT id INTO v_periodo_id FROM periodos WHERE codigo = '2025-I';
    IF v_periodo_id IS NULL THEN
        INSERT INTO periodos (codigo, nombre, fecha_inicio, fecha_fin, fecha_inicio_matricula, fecha_fin_matricula, estado, fecha_creacion, fecha_actualizacion)
        VALUES ('2025-I', 'Periodo Académico 2025-I', '2025-03-01', '2025-07-31', '2025-02-01', '2025-02-28', 'ACTIVO', NOW(), NOW())
        RETURNING id INTO v_periodo_id;
    ELSE
        -- Actualizar estado a ACTIVO si ya existe
        UPDATE periodos SET estado = 'ACTIVO' WHERE id = v_periodo_id;
    END IF;

    -- ============================================
    -- 3. CREAR CARRERAS (si no existen)
    -- ============================================
    
    SELECT id INTO v_carrera_id FROM carreras WHERE codigo = 'ING-SIS' LIMIT 1;
    IF v_carrera_id IS NULL THEN
        INSERT INTO carreras (codigo, nombre, activo, fecha_creacion, fecha_actualizacion)
        VALUES ('ING-SIS', 'Ingeniería de Sistemas', true, NOW(), NOW())
        RETURNING id INTO v_carrera_id;
    END IF;

    -- ============================================
    -- 4. CREAR CICLOS
    -- ============================================
    
    -- Ciclo 3
    SELECT id INTO v_ciclo_3_id FROM ciclos WHERE carrera_id = v_carrera_id AND numero = 3;
    IF v_ciclo_3_id IS NULL THEN
        INSERT INTO ciclos (carrera_id, numero, descripcion, fecha_creacion, fecha_actualizacion)
        VALUES (v_carrera_id, 3, 'Tercer Ciclo - Programación Orientada a Objetos', NOW(), NOW())
        RETURNING id INTO v_ciclo_3_id;
    END IF;

    -- Ciclo 5
    SELECT id INTO v_ciclo_5_id FROM ciclos WHERE carrera_id = v_carrera_id AND numero = 5;
    IF v_ciclo_5_id IS NULL THEN
        INSERT INTO ciclos (carrera_id, numero, descripcion, fecha_creacion, fecha_actualizacion)
        VALUES (v_carrera_id, 5, 'Quinto Ciclo - Bases de Datos', NOW(), NOW())
        RETURNING id INTO v_ciclo_5_id;
    END IF;

    -- Ciclo 7
    SELECT id INTO v_ciclo_7_id FROM ciclos WHERE carrera_id = v_carrera_id AND numero = 7;
    IF v_ciclo_7_id IS NULL THEN
        INSERT INTO ciclos (carrera_id, numero, descripcion, fecha_creacion, fecha_actualizacion)
        VALUES (v_carrera_id, 7, 'Séptimo Ciclo - Ingeniería de Software', NOW(), NOW())
        RETURNING id INTO v_ciclo_7_id;
    END IF;

    -- ============================================
    -- 5. CREAR AULAS
    -- ============================================
    
    -- Aula Teoría 1
    SELECT id INTO v_aula_1_id FROM aulas WHERE codigo = 'A-201';
    IF v_aula_1_id IS NULL THEN
        INSERT INTO aulas (codigo, nombre, tipo, capacidad, edificio, piso, estado, fecha_creacion, fecha_actualizacion)
        VALUES ('A-201', 'Aula 201', 'TEORIA', 40, 'Edificio Principal', 2, 'DISPONIBLE', NOW(), NOW())
        RETURNING id INTO v_aula_1_id;
    END IF;

    -- Aula Teoría 2
    SELECT id INTO v_aula_2_id FROM aulas WHERE codigo = 'A-305';
    IF v_aula_2_id IS NULL THEN
        INSERT INTO aulas (codigo, nombre, tipo, capacidad, edificio, piso, estado, fecha_creacion, fecha_actualizacion)
        VALUES ('A-305', 'Aula 305', 'TEORIA', 35, 'Edificio Principal', 3, 'DISPONIBLE', NOW(), NOW())
        RETURNING id INTO v_aula_2_id;
    END IF;

    -- Aula Laboratorio
    SELECT id INTO v_aula_lab_id FROM aulas WHERE codigo = 'LAB-101';
    IF v_aula_lab_id IS NULL THEN
        INSERT INTO aulas (codigo, nombre, tipo, capacidad, equipamiento, edificio, piso, estado, fecha_creacion, fecha_actualizacion)
        VALUES ('LAB-101', 'Laboratorio de Sistemas', 'LABORATORIO', 30, '30 computadoras, proyector', 'Edificio de Laboratorios', 1, 'DISPONIBLE', NOW(), NOW())
        RETURNING id INTO v_aula_lab_id;
    END IF;

    -- ============================================
    -- 6. CREAR CURSOS
    -- ============================================
    
    -- Curso 1: Programación Orientada a Objetos
    SELECT id INTO v_curso_1_id FROM cursos WHERE codigo = 'POO-2025-I';
    IF v_curso_1_id IS NULL THEN
        INSERT INTO cursos (codigo, nombre, carrera_id, ciclo_id, periodo_id, creditos, horas_teoricas, horas_practicas, activo, fecha_creacion, fecha_actualizacion)
        VALUES ('POO-2025-I', 'Programación Orientada a Objetos', v_carrera_id, v_ciclo_3_id, v_periodo_id, 4, 2, 2, true, NOW(), NOW())
        RETURNING id INTO v_curso_1_id;
    END IF;

    -- Curso 2: Bases de Datos
    SELECT id INTO v_curso_2_id FROM cursos WHERE codigo = 'BD-2025-I';
    IF v_curso_2_id IS NULL THEN
        INSERT INTO cursos (codigo, nombre, carrera_id, ciclo_id, periodo_id, creditos, horas_teoricas, horas_practicas, activo, fecha_creacion, fecha_actualizacion)
        VALUES ('BD-2025-I', 'Bases de Datos', v_carrera_id, v_ciclo_5_id, v_periodo_id, 4, 3, 1, true, NOW(), NOW())
        RETURNING id INTO v_curso_2_id;
    END IF;

    -- Curso 3: Ingeniería de Software
    SELECT id INTO v_curso_3_id FROM cursos WHERE codigo = 'IS-2025-I';
    IF v_curso_3_id IS NULL THEN
        INSERT INTO cursos (codigo, nombre, carrera_id, ciclo_id, periodo_id, creditos, horas_teoricas, horas_practicas, activo, fecha_creacion, fecha_actualizacion)
        VALUES ('IS-2025-I', 'Ingeniería de Software', v_carrera_id, v_ciclo_7_id, v_periodo_id, 4, 2, 2, true, NOW(), NOW())
        RETURNING id INTO v_curso_3_id;
    END IF;

    -- Curso 4: Programación Web
    SELECT id INTO v_curso_4_id FROM cursos WHERE codigo = 'PW-2025-I';
    IF v_curso_4_id IS NULL THEN
        INSERT INTO cursos (codigo, nombre, carrera_id, ciclo_id, periodo_id, creditos, horas_teoricas, horas_practicas, activo, fecha_creacion, fecha_actualizacion)
        VALUES ('PW-2025-I', 'Programación Web', v_carrera_id, v_ciclo_5_id, v_periodo_id, 3, 1, 2, true, NOW(), NOW())
        RETURNING id INTO v_curso_4_id;
    END IF;

    -- ============================================
    -- 7. CREAR ASIGNACIONES DE CURSOS AL DOCENTE
    -- ============================================
    
    -- Asignar Curso 1 (POO)
    IF NOT EXISTS (SELECT 1 FROM asignaciones_curso WHERE docente_id = v_docente_id AND curso_id = v_curso_1_id AND periodo_id = v_periodo_id) THEN
        INSERT INTO asignaciones_curso (docente_id, curso_id, periodo_id, estado, fecha_asignacion, fecha_creacion, fecha_actualizacion)
        VALUES (v_docente_id, v_curso_1_id, v_periodo_id, 'ACTIVA', NOW(), NOW(), NOW());
    ELSE
        -- Actualizar estado a ACTIVA si ya existe
        UPDATE asignaciones_curso SET estado = 'ACTIVA' 
        WHERE docente_id = v_docente_id AND curso_id = v_curso_1_id AND periodo_id = v_periodo_id;
    END IF;

    -- Asignar Curso 2 (BD)
    IF NOT EXISTS (SELECT 1 FROM asignaciones_curso WHERE docente_id = v_docente_id AND curso_id = v_curso_2_id AND periodo_id = v_periodo_id) THEN
        INSERT INTO asignaciones_curso (docente_id, curso_id, periodo_id, estado, fecha_asignacion, fecha_creacion, fecha_actualizacion)
        VALUES (v_docente_id, v_curso_2_id, v_periodo_id, 'ACTIVA', NOW(), NOW(), NOW());
    ELSE
        UPDATE asignaciones_curso SET estado = 'ACTIVA' 
        WHERE docente_id = v_docente_id AND curso_id = v_curso_2_id AND periodo_id = v_periodo_id;
    END IF;

    -- Asignar Curso 3 (IS)
    IF NOT EXISTS (SELECT 1 FROM asignaciones_curso WHERE docente_id = v_docente_id AND curso_id = v_curso_3_id AND periodo_id = v_periodo_id) THEN
        INSERT INTO asignaciones_curso (docente_id, curso_id, periodo_id, estado, fecha_asignacion, fecha_creacion, fecha_actualizacion)
        VALUES (v_docente_id, v_curso_3_id, v_periodo_id, 'ACTIVA', NOW(), NOW(), NOW());
    ELSE
        UPDATE asignaciones_curso SET estado = 'ACTIVA' 
        WHERE docente_id = v_docente_id AND curso_id = v_curso_3_id AND periodo_id = v_periodo_id;
    END IF;

    -- Asignar Curso 4 (PW)
    IF NOT EXISTS (SELECT 1 FROM asignaciones_curso WHERE docente_id = v_docente_id AND curso_id = v_curso_4_id AND periodo_id = v_periodo_id) THEN
        INSERT INTO asignaciones_curso (docente_id, curso_id, periodo_id, estado, fecha_asignacion, fecha_creacion, fecha_actualizacion)
        VALUES (v_docente_id, v_curso_4_id, v_periodo_id, 'ACTIVA', NOW(), NOW(), NOW());
    ELSE
        UPDATE asignaciones_curso SET estado = 'ACTIVA' 
        WHERE docente_id = v_docente_id AND curso_id = v_curso_4_id AND periodo_id = v_periodo_id;
    END IF;

    -- ============================================
    -- 8. CREAR HORARIOS (usando DayOfWeek enum: MONDAY, TUESDAY, etc.)
    -- ============================================
    
    -- Horario 1: POO - Lunes 08:00-10:00 (Teoría)
    IF NOT EXISTS (SELECT 1 FROM horarios WHERE curso_id = v_curso_1_id AND "diaSemana" = 'MONDAY' AND hora_inicio = '08:00:00') THEN
        INSERT INTO horarios (curso_id, periodo_id, aula_id, "diaSemana", hora_inicio, hora_fin, tipo_aula, fecha_creacion, fecha_actualizacion)
        VALUES (v_curso_1_id, v_periodo_id, v_aula_1_id, 'MONDAY', '08:00:00', '10:00:00', 'TEORIA', NOW(), NOW());
    END IF;

    -- Horario 2: POO - Miércoles 14:00-16:00 (Laboratorio)
    IF NOT EXISTS (SELECT 1 FROM horarios WHERE curso_id = v_curso_1_id AND "diaSemana" = 'WEDNESDAY' AND hora_inicio = '14:00:00') THEN
        INSERT INTO horarios (curso_id, periodo_id, aula_id, "diaSemana", hora_inicio, hora_fin, tipo_aula, fecha_creacion, fecha_actualizacion)
        VALUES (v_curso_1_id, v_periodo_id, v_aula_lab_id, 'WEDNESDAY', '14:00:00', '16:00:00', 'LABORATORIO', NOW(), NOW());
    END IF;

    -- Horario 3: BD - Martes 08:00-11:00 (Teoría)
    IF NOT EXISTS (SELECT 1 FROM horarios WHERE curso_id = v_curso_2_id AND "diaSemana" = 'TUESDAY' AND hora_inicio = '08:00:00') THEN
        INSERT INTO horarios (curso_id, periodo_id, aula_id, "diaSemana", hora_inicio, hora_fin, tipo_aula, fecha_creacion, fecha_actualizacion)
        VALUES (v_curso_2_id, v_periodo_id, v_aula_2_id, 'TUESDAY', '08:00:00', '11:00:00', 'TEORIA', NOW(), NOW());
    END IF;

    -- Horario 4: BD - Jueves 10:00-11:00 (Laboratorio - Práctica)
    IF NOT EXISTS (SELECT 1 FROM horarios WHERE curso_id = v_curso_2_id AND "diaSemana" = 'THURSDAY' AND hora_inicio = '10:00:00') THEN
        INSERT INTO horarios (curso_id, periodo_id, aula_id, "diaSemana", hora_inicio, hora_fin, tipo_aula, fecha_creacion, fecha_actualizacion)
        VALUES (v_curso_2_id, v_periodo_id, v_aula_lab_id, 'THURSDAY', '10:00:00', '11:00:00', 'LABORATORIO', NOW(), NOW());
    END IF;

    -- Horario 5: IS - Miércoles 08:00-10:00 (Teoría)
    IF NOT EXISTS (SELECT 1 FROM horarios WHERE curso_id = v_curso_3_id AND "diaSemana" = 'WEDNESDAY' AND hora_inicio = '08:00:00') THEN
        INSERT INTO horarios (curso_id, periodo_id, aula_id, "diaSemana", hora_inicio, hora_fin, tipo_aula, fecha_creacion, fecha_actualizacion)
        VALUES (v_curso_3_id, v_periodo_id, v_aula_1_id, 'WEDNESDAY', '08:00:00', '10:00:00', 'TEORIA', NOW(), NOW());
    END IF;

    -- Horario 6: IS - Viernes 14:00-16:00 (Laboratorio)
    IF NOT EXISTS (SELECT 1 FROM horarios WHERE curso_id = v_curso_3_id AND "diaSemana" = 'FRIDAY' AND hora_inicio = '14:00:00') THEN
        INSERT INTO horarios (curso_id, periodo_id, aula_id, "diaSemana", hora_inicio, hora_fin, tipo_aula, fecha_creacion, fecha_actualizacion)
        VALUES (v_curso_3_id, v_periodo_id, v_aula_lab_id, 'FRIDAY', '14:00:00', '16:00:00', 'LABORATORIO', NOW(), NOW());
    END IF;

    -- Horario 7: PW - Martes 14:00-16:00 (Laboratorio)
    IF NOT EXISTS (SELECT 1 FROM horarios WHERE curso_id = v_curso_4_id AND "diaSemana" = 'TUESDAY' AND hora_inicio = '14:00:00') THEN
        INSERT INTO horarios (curso_id, periodo_id, aula_id, "diaSemana", hora_inicio, hora_fin, tipo_aula, fecha_creacion, fecha_actualizacion)
        VALUES (v_curso_4_id, v_periodo_id, v_aula_lab_id, 'TUESDAY', '14:00:00', '16:00:00', 'LABORATORIO', NOW(), NOW());
    END IF;

    -- Horario 8: PW - Jueves 16:00-18:00 (Laboratorio)
    IF NOT EXISTS (SELECT 1 FROM horarios WHERE curso_id = v_curso_4_id AND "diaSemana" = 'THURSDAY' AND hora_inicio = '16:00:00') THEN
        INSERT INTO horarios (curso_id, periodo_id, aula_id, "diaSemana", hora_inicio, hora_fin, tipo_aula, fecha_creacion, fecha_actualizacion)
        VALUES (v_curso_4_id, v_periodo_id, v_aula_lab_id, 'THURSDAY', '16:00:00', '18:00:00', 'LABORATORIO', NOW(), NOW());
    END IF;

    RAISE NOTICE '========================================';
    RAISE NOTICE 'Datos cargados exitosamente para ana.torres@pontificia.edu';
    RAISE NOTICE 'Docente ID: %', v_docente_id;
    RAISE NOTICE 'Periodo ID: %', v_periodo_id;
    RAISE NOTICE 'Cursos asignados: POO, BD, IS, PW';
    RAISE NOTICE 'Total horarios creados: 8';
    RAISE NOTICE '========================================';

END $$;

-- ============================================
-- VERIFICACIÓN DE DATOS CARGADOS
-- ============================================

-- Verificar docente
SELECT 
    'DOCENTE' as tipo,
    d.id,
    d.nombres || ' ' || d.apellidos as nombre,
    u.email
FROM docentes d
JOIN usuarios u ON d.usuario_id = u.id
WHERE u.email = 'ana.torres@pontificia.edu';

-- Verificar periodo
SELECT 
    'PERIODO' as tipo,
    p.id,
    p.codigo as nombre,
    p.estado::text as email
FROM periodos p
WHERE p.codigo = '2025-I';

-- Verificar cursos
SELECT 
    'CURSO' as tipo,
    c.id,
    c.nombre,
    c.codigo as email
FROM cursos c
WHERE c.codigo IN ('POO-2025-I', 'BD-2025-I', 'IS-2025-I', 'PW-2025-I')
ORDER BY c.codigo;

-- Verificar asignaciones
SELECT 
    'ASIGNACION' as tipo,
    ac.id,
    c.nombre as nombre,
    ac.estado as email
FROM asignaciones_curso ac
JOIN cursos c ON ac.curso_id = c.id
JOIN docentes d ON ac.docente_id = d.id
JOIN usuarios u ON d.usuario_id = u.id
WHERE u.email = 'ana.torres@pontificia.edu'
ORDER BY c.codigo;

-- Verificar horarios
SELECT 
    'HORARIO' as tipo,
    h.id,
    c.nombre || ' - ' || h."diaSemana" || ' ' || h.hora_inicio::text || '-' || h.hora_fin::text as nombre,
    COALESCE(a.nombre, 'Sin aula') || ' (' || h.tipo_aula || ')' as email
FROM horarios h
JOIN cursos c ON h.curso_id = c.id
LEFT JOIN aulas a ON h.aula_id = a.id
WHERE c.codigo IN ('POO-2025-I', 'BD-2025-I', 'IS-2025-I', 'PW-2025-I')
ORDER BY 
    CASE h."diaSemana"
        WHEN 'MONDAY' THEN 1
        WHEN 'TUESDAY' THEN 2
        WHEN 'WEDNESDAY' THEN 3
        WHEN 'THURSDAY' THEN 4
        WHEN 'FRIDAY' THEN 5
        WHEN 'SATURDAY' THEN 6
        WHEN 'SUNDAY' THEN 7
    END,
    h.hora_inicio;

-- Resumen completo de asignaciones
SELECT 
    ac.id as asignacion_id,
    c.codigo as curso_codigo,
    c.nombre as curso_nombre,
    ac.estado as estado_asignacion,
    COUNT(h.id) as total_horarios
FROM asignaciones_curso ac
JOIN cursos c ON ac.curso_id = c.id
JOIN docentes d ON ac.docente_id = d.id
JOIN usuarios u ON d.usuario_id = u.id
LEFT JOIN horarios h ON h.curso_id = c.id AND h.periodo_id = ac.periodo_id
WHERE u.email = 'ana.torres@pontificia.edu'
GROUP BY ac.id, c.codigo, c.nombre, ac.estado
ORDER BY c.codigo;






