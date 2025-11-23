# 🎯 PLAN DE TRABAJO COMPLETO - FRONTEND

## 📋 ORGANIZACIÓN

El trabajo se organizará en **6 PARTES** por módulos y áreas, priorizando las más críticas primero.

**Tiempo Total Estimado**: 12-15 horas
**Total de Páginas**: 48 archivos .tsx
**Páginas Pendientes**: ~42 (88%)

---

## 🟢 PARTE 1: MÓDULO ADMIN - Páginas Principales (2-3 horas)
**Prioridad**: 🔴 CRÍTICA
**Páginas**: 6 páginas

### ✅ Ya Completadas:
- ✅ `admin/cursos/page.tsx`
- ✅ `admin/asignaciones/page.tsx`

### ⚠️ Pendientes:
1. **`admin/docentes/page.tsx`**
   - ❌ 6 alert() - Reemplazar con toast
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ Sin loading states en botones
   - ❌ 1 console.log

2. **`admin/ciclos/page.tsx`**
   - ❌ 4 alert() + 1 confirm() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin ConfirmDialog
   - ❌ Sin verificación authLoading
   - ❌ 4 console.error

3. **`admin/usuarios/page.tsx`**
   - ❌ 1 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 2 console.error

4. **`admin/carreras/page.tsx`**
   - ❌ 1 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 2 console.error

5. **`admin/periodos/page.tsx`**
   - ❌ 1 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 2 console.error

6. **`admin/tramites/page.tsx`**
   - ❌ 3 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 4 console.error

**Tareas por página**:
1. Agregar `import { useToast } from '@/lib/hooks/useToast'`
2. Agregar `const toast = useToast()`
3. Reemplazar `alert()` con `toast.showError/Warning/Success()`
4. Reemplazar `confirm()` con `ConfirmDialog`
5. Agregar verificación `if (authLoading) return null`
6. Agregar `loading={submitting}` en botones
7. Remover `console.log/error`

**Tiempo estimado**: 30-45 min por página

---

## 🟢 PARTE 2: MÓDULO ADMIN - Páginas Secundarias (2 horas)
**Prioridad**: 🔴 CRÍTICA
**Páginas**: 7 páginas

### ⚠️ Pendientes:
1. **`admin/permisos/page.tsx`**
   - ❌ 3 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 4 console.error

2. **`admin/asistencias/page.tsx`**
   - ❌ 2 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 3 console.error

3. **`admin/aulas/page.tsx`**
   - ❌ 8 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 2 console.error

4. **`admin/respaldos/page.tsx`**
   - ❌ 6 alert() + 2 confirm() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin ConfirmDialog
   - ❌ Sin verificación authLoading
   - ❌ 4 console.error

5. **`admin/configuracion/page.tsx`**
   - ❌ 1 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 3 console.error

6. **`admin/auditoria/page.tsx`**
   - ❌ 2 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading

7. **`admin/pagos/page.tsx`**
   - ❌ 1 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading

**Tareas**: Similar a Parte 1
**Tiempo estimado**: 20-30 min por página

---

## 🟢 PARTE 3: MÓDULO ACADEMICA (2-3 horas)
**Prioridad**: 🟡 ALTA
**Páginas**: 7 páginas

### ✅ Ya Completadas:
- ✅ `academica/cursos/page.tsx`
- ✅ `academica/aulas/page.tsx` (excepto 2 alert pendientes)

### ⚠️ Pendientes:
1. **`academica/periodos/page.tsx`**
   - ❌ 5 alert() + 1 confirm() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin ConfirmDialog
   - ❌ Sin verificación authLoading
   - ❌ 3 console.error

2. **`academica/carreras/page.tsx`**
   - ❌ 5 alert() + 1 confirm() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin ConfirmDialog
   - ❌ Sin verificación authLoading
   - ❌ 3 console.error

3. **`academica/asistencias/page.tsx`**
   - ❌ 1 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 1 console.error

4. **`academica/permisos/page.tsx`**
   - ❌ 3 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 3 console.error

5. **`academica/asignaciones-horarios/page.tsx`** ⚠️ **CRÍTICA**
   - ❌ 12 alert() + 2 confirm() - Muchas instancias
   - ❌ Sin useToast
   - ❌ Sin ConfirmDialog
   - ❌ Sin verificación authLoading
   - ❌ 5 console.error

6. **`academica/asignaciones/page.tsx`**
   - ⚠️ Revisar alert/confirm
   - ⚠️ Revisar console

7. **`academica/horarios/page.tsx`**
   - ⚠️ Revisar alert/confirm
   - ⚠️ Revisar console

**Tareas**: Similar a Parte 1
**Tiempo estimado**: 20-45 min por página

---

## 🟢 PARTE 4: MÓDULO DOCENTE (2-3 horas)
**Prioridad**: 🟡 ALTA
**Páginas**: 7 páginas

### ✅ Ya Completadas:
- ✅ `docente/tramites/page.tsx`

### ⚠️ Pendientes:
1. **`docente/asistencias/page.tsx`** ⚠️ **MUY CRÍTICA**
   - ❌ 7 alert() - Reemplazar
   - ❌ 15+ console.log/error - Limpiar muchos
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ⚠️ Muchos console.log de debug que deben removerse

2. **`docente/pagos/page.tsx`**
   - ❌ 6 alert() + 1 confirm() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin ConfirmDialog
   - ❌ Sin verificación authLoading
   - ❌ 2 console.error

3. **`docente/permisos/page.tsx`**
   - ❌ 6 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 2 console.error

4. **`docente/perfil/page.tsx`**
   - ❌ 1 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 1 console.error

5. **`docente/horarios/page.tsx`**
   - ⚠️ Revisar console
   - ⚠️ Revisar verificación authLoading

6. **`docente/documentos/page.tsx`**
   - ⚠️ Revisar alert/confirm
   - ⚠️ Revisar console

7. **`docente/historial/page.tsx`**
   - ⚠️ Revisar alert/confirm
   - ⚠️ Revisar console

**Tareas**: Similar a Parte 1 + limpieza exhaustiva de console.log
**Tiempo estimado**: 30-60 min por página (docente/asistencias más tiempo)

---

## 🟢 PARTE 5: RRHH Y CONTABILIDAD (2 horas)
**Prioridad**: 🟡 MEDIA-ALTA
**Páginas**: 7 páginas

### ⚠️ Pendientes:
1. **`rrhh/tramites/page.tsx`**
   - ❌ 3 alert() - Reemplazar
   - ❌ 6 console.log/error - Limpiar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading

2. **`rrhh/boletas/page.tsx`**
   - ❌ 7 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 2 console.error

3. **`rrhh/docentes/page.tsx`**
   - ⚠️ Revisar console
   - ⚠️ Revisar verificación authLoading

4. **`rrhh/documentos/page.tsx`**
   - ⚠️ Revisar alert/confirm
   - ⚠️ Revisar console

5. **`contabilidad/pagos/page.tsx`**
   - ❌ 7 alert() + 1 confirm() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin ConfirmDialog
   - ❌ Sin verificación authLoading
   - ❌ 5 console.error

6. **`contabilidad/cortes/page.tsx`**
   - ❌ 5 alert() - Reemplazar
   - ❌ Sin useToast
   - ❌ Sin verificación authLoading
   - ❌ 1 console.error

7. **`contabilidad/ajustes/page.tsx`**
   - ⚠️ Revisar console
   - ⚠️ Revisar alert/confirm
   - ⚠️ Revisar verificación authLoading

**Tareas**: Similar a Parte 1
**Tiempo estimado**: 20-30 min por página

---

## 🟢 PARTE 6: DASHBOARDS Y AUTH (1-2 horas)
**Prioridad**: 🟢 MEDIA
**Páginas**: 5 páginas

### ✅ Ya Revisadas:
- ✅ `academica/dashboard/page.tsx`
- ✅ `docente/dashboard/page.tsx`
- ✅ `login/page.tsx`

### ⚠️ Pendientes:
1. **`admin/dashboard/page.tsx`**
   - ⚠️ Revisar console.error
   - ⚠️ Revisar verificación authLoading

2. **`rrhh/dashboard/page.tsx`**
   - ⚠️ Revisar console
   - ⚠️ Revisar verificación authLoading

3. **`contabilidad/dashboard/page.tsx`**
   - ⚠️ Revisar console
   - ⚠️ Revisar verificación authLoading

4. **`forgot-password/page.tsx`**
   - ⚠️ Revisar alert/confirm
   - ⚠️ Revisar console

5. **`reset-password/page.tsx`**
   - ⚠️ Revisar alert/confirm
   - ⚠️ Revisar console

**Tareas**: Limpiar console, verificar authLoading, agregar toast si falta
**Tiempo estimado**: 15-25 min por página

---

## 📊 RESUMEN POR ESTADO

### ✅ Completadas (6 páginas - 12%):
- admin/cursos/page.tsx
- admin/asignaciones/page.tsx
- admin/horarios/page.tsx
- docente/tramites/page.tsx
- academica/aulas/page.tsx
- academica/cursos/page.tsx

### ⚠️ Pendientes Críticas (24 páginas - 50%):
- 6 páginas admin principales
- 7 páginas admin secundarias
- 7 páginas academica
- 4 páginas docente principales

### ⚠️ Pendientes Medias (12 páginas - 25%):
- 7 páginas RRHH y Contabilidad
- 5 páginas Dashboards y Auth

### 🔍 Por Revisar (6 páginas - 13%):
- Páginas que necesitan revisión completa

---

## 🎯 PRIORIZACIÓN

### 🔴 CRÍTICO (Hacer primero):
1. Parte 1: Admin - Páginas Principales (2-3h)
2. Parte 2: Admin - Páginas Secundarias (2h)
3. Parte 3: Módulo Academica (2-3h)

### 🟡 IMPORTANTE (Hacer segundo):
4. Parte 4: Módulo Docente (2-3h) - Especialmente docente/asistencias

### 🟢 MEDIO (Hacer tercero):
5. Parte 5: RRHH y Contabilidad (2h)
6. Parte 6: Dashboards y Auth (1-2h)

---

## 📋 CHECKLIST ESTÁNDAR POR PÁGINA

Para cada página pendiente, aplicar:

- [ ] Agregar `import { useToast } from '@/lib/hooks/useToast'`
- [ ] Agregar `const toast = useToast()`
- [ ] Reemplazar todos los `alert()` con `toast.showError/Warning/Success()`
- [ ] Agregar `import ConfirmDialog from '@/components/ui/ConfirmDialog'` si hay confirm()
- [ ] Reemplazar todos los `confirm()` con `ConfirmDialog`
- [ ] Agregar verificación `if (authLoading) return null` antes de cargar datos
- [ ] Agregar `loading={submitting}` en todos los botones de submit
- [ ] Remover o reemplazar todos los `console.log/error`
- [ ] Verificar manejo de errores consistente
- [ ] Probar la funcionalidad después de cambios

---

**Tiempo Total Estimado**: 12-15 horas
**Última actualización**: ${new Date().toLocaleDateString('es-ES')}



