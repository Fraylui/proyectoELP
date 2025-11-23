# 🔴 Módulos Faltantes en Administración - Control Total del Sistema

**Fecha de Análisis:** Diciembre 2024  
**Módulo:** Administración General (`/admin/*`)  
**Estado Actual:** ~60% Completo ⚠️

---

## 📋 RESUMEN EJECUTIVO

El módulo de **Administración** actualmente tiene control sobre:
- ✅ Usuarios
- ✅ Docentes
- ✅ Periodos
- ✅ Carreras
- ✅ Aulas
- ✅ Auditoría (consulta y PDF)
- ✅ Configuración del Sistema

**PERO FALTA** control total sobre:
- ❌ **Cursos** (actualmente solo en Académica)
- ❌ **Ciclos** (no existe gestión en ningún módulo)
- ❌ **Asignaciones** (no hay vista en Admin)
- ❌ **Horarios** (no hay vista en Admin)
- ❌ **Pagos** (vista completa del sistema)
- ❌ **Asistencias** (vista completa del sistema)
- ❌ **Trámites** (vista completa del sistema)
- ❌ **Permisos** (vista completa del sistema)
- ❌ **Documentos** (vista completa del sistema)
- ❌ **Reportes Globales**
- ❌ **Respaldos de Base de Datos**

---

## 🔴 CRÍTICO - Módulos Faltantes para Control Total

### 1. ❌ **Gestión de Cursos** (`/admin/cursos`)
**Estado:** Los cursos se gestionan desde `/academica/cursos`, pero Admin NO puede gestionarlos.

**Problema:**
- Administración no tiene control total sobre los cursos del sistema
- No puede ver, crear, editar o desactivar cursos
- Depende de Académica para esta gestión

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@GetMapping("/cursos")
public ResponseEntity<ApiResponse<List<CursoDTO>>> obtenerCursos(
    @RequestParam(required = false) Long periodoId,
    @RequestParam(required = false) Long carreraId,
    @RequestParam(required = false) Boolean activo)

@PostMapping("/cursos")
public ResponseEntity<ApiResponse<CursoDTO>> crearCurso(
    @Valid @RequestBody CrearCursoRequest request)

@PutMapping("/cursos/{id}")
public ResponseEntity<ApiResponse<CursoDTO>> actualizarCurso(
    @PathVariable Long id,
    @Valid @RequestBody ActualizarCursoRequest request)

@DeleteMapping("/cursos/{id}")
public ResponseEntity<ApiResponse<String>> desactivarCurso(@PathVariable Long id)

@PutMapping("/cursos/{id}/activar")
public ResponseEntity<ApiResponse<CursoDTO>> activarCurso(@PathVariable Long id)
```

**Frontend:**
- Crear página `/admin/cursos/page.tsx`
- Lista de cursos con filtros (período, carrera, activo)
- Modal para crear/editar cursos
- Acciones: Activar/Desactivar

**Tiempo Estimado:** 3-4 horas

---

### 2. ❌ **Gestión de Ciclos** (`/admin/ciclos`)
**Estado:** NO existe gestión de ciclos en ningún módulo.

**Problema:**
- Los ciclos se crean automáticamente al crear una carrera
- No hay manera de editar o gestionar ciclos individualmente
- Admin no tiene control sobre la estructura de ciclos

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@GetMapping("/ciclos")
public ResponseEntity<ApiResponse<List<CicloDTO>>> obtenerCiclos(
    @RequestParam(required = false) Long carreraId)

@GetMapping("/ciclos/{id}")
public ResponseEntity<ApiResponse<CicloDTO>> obtenerCiclo(@PathVariable Long id)

@PutMapping("/ciclos/{id}")
public ResponseEntity<ApiResponse<CicloDTO>> actualizarCiclo(
    @PathVariable Long id,
    @Valid @RequestBody ActualizarCicloRequest request)

@DeleteMapping("/ciclos/{id}")
public ResponseEntity<ApiResponse<String>> eliminarCiclo(@PathVariable Long id)
```

**Frontend:**
- Crear página `/admin/ciclos/page.tsx`
- Lista de ciclos por carrera
- Edición de descripción de ciclos
- Acciones: Editar, Eliminar (solo si no tiene cursos asociados)

**Tiempo Estimado:** 2-3 horas

---

### 3. ❌ **Vista de Asignaciones** (`/admin/asignaciones`)
**Estado:** NO existe vista de todas las asignaciones en Admin.

**Problema:**
- Admin no puede ver todas las asignaciones del sistema
- No puede gestionar asignaciones directamente
- Depende de Académica para esta información

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@GetMapping("/asignaciones")
public ResponseEntity<ApiResponse<List<AsignacionCursoDTO>>> obtenerAsignaciones(
    @RequestParam(required = false) Long periodoId,
    @RequestParam(required = false) Long docenteId,
    @RequestParam(required = false) String estado)

@GetMapping("/asignaciones/{id}")
public ResponseEntity<ApiResponse<AsignacionCursoDTO>> obtenerAsignacion(@PathVariable Long id)

@DeleteMapping("/asignaciones/{id}")
public ResponseEntity<ApiResponse<String>> cancelarAsignacion(@PathVariable Long id)
```

**Frontend:**
- Crear página `/admin/asignaciones/page.tsx`
- Tabla con todas las asignaciones
- Filtros: Período, Docente, Estado (ACTIVA, CANCELADA)
- Acciones: Ver detalle, Cancelar

**Tiempo Estimado:** 2-3 horas

---

### 4. ❌ **Vista de Horarios** (`/admin/horarios`)
**Estado:** NO existe vista de todos los horarios en Admin.

**Problema:**
- Admin no puede ver todos los horarios del sistema
- No puede gestionar horarios directamente
- No puede ver conflictos globales de horarios

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@GetMapping("/horarios")
public ResponseEntity<ApiResponse<List<HorarioDTO>>> obtenerHorarios(
    @RequestParam(required = false) Long periodoId,
    @RequestParam(required = false) Long cursoId,
    @RequestParam(required = false) Long docenteId)

@GetMapping("/horarios/conflictos")
public ResponseEntity<ApiResponse<List<ConflictoHorarioDTO>>> obtenerConflictosHorarios()

@DeleteMapping("/horarios/{id}")
public ResponseEntity<ApiResponse<String>> eliminarHorario(@PathVariable Long id)
```

**Frontend:**
- Crear página `/admin/horarios/page.tsx`
- Tabla con todos los horarios
- Filtros: Período, Curso, Docente
- Sección de conflictos de horarios
- Visualización de conflictos en tiempo real

**Tiempo Estimado:** 3-4 horas

---

### 5. ❌ **Vista Completa de Pagos** (`/admin/pagos`)
**Estado:** Admin no puede ver todos los pagos del sistema.

**Problema:**
- Admin no tiene visibilidad completa de todos los pagos
- No puede ver estadísticas globales de pagos
- No puede hacer ajustes administrativos a pagos

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@GetMapping("/pagos")
public ResponseEntity<ApiResponse<List<PagoDTO>>> obtenerPagos(
    @RequestParam(required = false) Long periodoId,
    @RequestParam(required = false) Long docenteId,
    @RequestParam(required = false) String estado,
    @RequestParam(required = false) Integer mes,
    @RequestParam(required = false) Integer anio)

@GetMapping("/pagos/estadisticas")
public ResponseEntity<ApiResponse<EstadisticasPagosAdminDTO>> obtenerEstadisticasPagos()

@GetMapping("/pagos/{id}")
public ResponseEntity<ApiResponse<PagoDetalladoDTO>> obtenerPagoDetallado(@PathVariable Long id)

@PutMapping("/pagos/{id}/forzar-aprobacion")
public ResponseEntity<ApiResponse<PagoDTO>> forzarAprobacionPago(@PathVariable Long id)
```

**Frontend:**
- Crear página `/admin/pagos/page.tsx`
- Tabla con todos los pagos
- Filtros avanzados: Período, Docente, Estado, Mes, Año
- Gráficos de estadísticas globales
- Acciones: Ver detalle, Forzar aprobación (para casos especiales)

**Tiempo Estimado:** 4-5 horas

---

### 6. ❌ **Vista Completa de Asistencias** (`/admin/asistencias`)
**Estado:** Admin no puede ver todas las asistencias del sistema.

**Problema:**
- Admin no tiene visibilidad completa de todas las asistencias
- No puede hacer ajustes administrativos
- No puede ver estadísticas globales

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@GetMapping("/asistencias")
public ResponseEntity<ApiResponse<List<AsistenciaDTO>>> obtenerAsistencias(
    @RequestParam(required = false) Long docenteId,
    @RequestParam(required = false) Long periodoId,
    @RequestParam(required = false) String fechaInicio,
    @RequestParam(required = false) String fechaFin,
    @RequestParam(required = false) String estado)

@GetMapping("/asistencias/estadisticas")
public ResponseEntity<ApiResponse<EstadisticasAsistenciasDTO>> obtenerEstadisticasAsistencias()

@PutMapping("/asistencias/{id}/ajustar")
public ResponseEntity<ApiResponse<AsistenciaDTO>> ajustarAsistenciaAdmin(
    @PathVariable Long id,
    @Valid @RequestBody AjustarAsistenciaAdminRequest request)
```

**Frontend:**
- Crear página `/admin/asistencias/page.tsx`
- Tabla con todas las asistencias
- Filtros: Docente, Período, Fecha, Estado
- Gráficos de estadísticas (por docente, por período)
- Acciones: Ajustar asistencia manualmente

**Tiempo Estimado:** 3-4 horas

---

### 7. ❌ **Vista Completa de Trámites** (`/admin/tramites`)
**Estado:** Admin no puede ver todos los trámites del sistema.

**Problema:**
- Admin no tiene visibilidad de todos los trámites
- No puede ver estadísticas de trámites
- No puede intervenir en trámites críticos

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@GetMapping("/tramites")
public ResponseEntity<ApiResponse<List<TramiteDTO>>> obtenerTramites(
    @RequestParam(required = false) Long docenteId,
    @RequestParam(required = false) String estado,
    @RequestParam(required = false) String tipoTramite)

@GetMapping("/tramites/estadisticas")
public ResponseEntity<ApiResponse<EstadisticasTramitesDTO>> obtenerEstadisticasTramites()

@GetMapping("/tramites/{id}")
public ResponseEntity<ApiResponse<TramiteDTO>> obtenerTramiteDetalle(@PathVariable Long id)

@PutMapping("/tramites/{id}/escalar")
public ResponseEntity<ApiResponse<TramiteDTO>> escalarTramite(@PathVariable Long id)
```

**Frontend:**
- Crear página `/admin/tramites/page.tsx`
- Tabla con todos los trámites
- Filtros: Docente, Estado, Tipo
- Gráficos de estadísticas (tiempo promedio de respuesta, por tipo)
- Acciones: Ver detalle, Escalar trámite

**Tiempo Estimado:** 2-3 horas

---

### 8. ❌ **Vista Completa de Permisos** (`/admin/permisos`)
**Estado:** Admin no puede ver todos los permisos del sistema.

**Problema:**
- Admin no tiene visibilidad de todos los permisos
- No puede ver estadísticas de permisos
- No puede aprobar/rechazar permisos si es necesario

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@GetMapping("/permisos")
public ResponseEntity<ApiResponse<List<PermisoDTO>>> obtenerPermisos(
    @RequestParam(required = false) Long docenteId,
    @RequestParam(required = false) String estado,
    @RequestParam(required = false) String tipoPermiso)

@GetMapping("/permisos/estadisticas")
public ResponseEntity<ApiResponse<EstadisticasPermisosDTO>> obtenerEstadisticasPermisos()

@PutMapping("/permisos/{id}/aprobar")
public ResponseEntity<ApiResponse<PermisoDTO>> aprobarPermisoAdmin(@PathVariable Long id)

@PutMapping("/permisos/{id}/rechazar")
public ResponseEntity<ApiResponse<PermisoDTO>> rechazarPermisoAdmin(
    @PathVariable Long id,
    @RequestParam String motivo)
```

**Frontend:**
- Crear página `/admin/permisos/page.tsx`
- Tabla con todos los permisos
- Filtros: Docente, Estado, Tipo
- Gráficos de estadísticas (por tipo, por mes)
- Acciones: Aprobar, Rechazar

**Tiempo Estimado:** 2-3 horas

---

### 9. ❌ **Vista Completa de Documentos** (`/admin/documentos`)
**Estado:** Admin no puede ver todos los documentos del sistema.

**Problema:**
- Admin no tiene visibilidad de todos los documentos
- No puede ver estadísticas de documentos
- No puede descargar documentos para auditoría

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@GetMapping("/documentos")
public ResponseEntity<ApiResponse<List<DocumentoDTO>>> obtenerDocumentos(
    @RequestParam(required = false) Long docenteId,
    @RequestParam(required = false) String estado,
    @RequestParam(required = false) String tipoDocumento)

@GetMapping("/documentos/estadisticas")
public ResponseEntity<ApiResponse<EstadisticasDocumentosDTO>> obtenerEstadisticasDocumentos()

@GetMapping("/documentos/{id}/descargar")
public ResponseEntity<Resource> descargarDocumentoAdmin(@PathVariable Long id)
```

**Frontend:**
- Crear página `/admin/documentos/page.tsx`
- Tabla con todos los documentos
- Filtros: Docente, Estado, Tipo
- Gráficos de estadísticas (por tipo, por estado)
- Acciones: Ver, Descargar

**Tiempo Estimado:** 2-3 horas

---

### 10. ❌ **Reportes Globales** (`/admin/reportes`)
**Estado:** NO existe módulo de reportes en Admin.

**Problema:**
- Admin no puede generar reportes globales del sistema
- No puede exportar datos para análisis externo
- No tiene herramientas de business intelligence

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@GetMapping("/reportes/generar")
public ResponseEntity<Resource> generarReporteGlobal(
    @RequestParam String tipoReporte,
    @RequestParam(required = false) Long periodoId,
    @RequestParam(required = false) String fechaInicio,
    @RequestParam(required = false) String fechaFin)

// Tipos de reporte:
// - REPORTE_ASISTENCIAS_COMPLETO
// - REPORTE_PAGOS_COMPLETO
// - REPORTE_TRAMITES_COMPLETO
// - REPORTE_PERMISOS_COMPLETO
// - REPORTE_DOCENTES_COMPLETO
// - REPORTE_ACADEMICO_COMPLETO
```

**Frontend:**
- Crear página `/admin/reportes/page.tsx`
- Selector de tipo de reporte
- Filtros: Período, Fechas
- Botón "Generar Reporte"
- Descarga automática en PDF o Excel

**Tiempo Estimado:** 5-6 horas

---

### 11. ❌ **Gestión de Respaldos** (`/admin/respaldos`)
**Estado:** NO existe módulo de respaldos.

**Problema:**
- Admin no puede hacer respaldos de la base de datos
- No puede restaurar datos desde respaldos
- No tiene control sobre la seguridad de los datos

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@PostMapping("/respaldos/crear")
public ResponseEntity<ApiResponse<RespaldoDTO>> crearRespaldo(
    @RequestParam(required = false) String descripcion)

@GetMapping("/respaldos")
public ResponseEntity<ApiResponse<List<RespaldoDTO>>> obtenerRespaldos()

@GetMapping("/respaldos/{id}/descargar")
public ResponseEntity<Resource> descargarRespaldo(@PathVariable Long id)

@PostMapping("/respaldos/{id}/restaurar")
public ResponseEntity<ApiResponse<String>> restaurarRespaldo(
    @PathVariable Long id,
    @RequestParam String confirmacion) // Debe ser "CONFIRMAR_RESTAURAR"
```

**Nota:** Requiere integración con herramienta de respaldo (pg_dump para PostgreSQL)

**Frontend:**
- Crear página `/admin/respaldos/page.tsx`
- Lista de respaldos realizados
- Botón "Crear Respaldo"
- Acciones: Descargar, Restaurar (con confirmación doble)
- Mostrar tamaño y fecha de cada respaldo

**Tiempo Estimado:** 4-5 horas

---

## 🟡 IMPORTANTE - Mejoras Pendientes

### 12. ⚠️ **Tab "Historial" en Configuración** (Frontend)
**Estado:**
- ✅ Backend ya tiene endpoint `/admin/configuracion/historial`
- ❌ Frontend NO tiene tab para ver historial

**Implementación Necesaria:**

**Frontend:**
- Modificar `/admin/configuracion/page.tsx`
- Agregar tabs: "Configuraciones" y "Historial"
- Tab "Historial" debe mostrar tabla con:
  - Fecha
  - Usuario
  - Configuración (clave)
  - Valor Anterior
  - Valor Nuevo
  - Motivo
- Filtros: Por configuración, fecha, usuario

**Tiempo Estimado:** 1-2 horas

---

### 13. ⚠️ **Exportar Excel de Auditoría**
**Estado:**
- ✅ Existe exportación PDF
- ❌ NO existe exportación Excel

**Implementación Necesaria:**

**Backend:**
```java
// AdminController.java
@GetMapping("/auditoria/exportar-excel")
public ResponseEntity<Resource> exportarAuditoriaExcel(
    @RequestParam(required = false) String fechaInicio,
    @RequestParam(required = false) String fechaFin,
    @RequestParam(required = false) Long usuarioId,
    @RequestParam(required = false) String accion,
    @RequestParam(required = false) String entidadAfectada)
```

**Frontend:**
- Agregar botón "Exportar Excel" en `/admin/auditoria/page.tsx`
- Usar mismo sistema de filtros que PDF

**Tiempo Estimado:** 1-2 horas

---

### 14. ⚠️ **Paginación en Todas las Vistas**
**Estado:** Muchas vistas cargan todos los datos sin paginación.

**Problema:**
- Con grandes volúmenes de datos, las vistas pueden ser lentas
- Consumo excesivo de memoria

**Implementación Necesaria:**

**Backend:**
- Implementar paginación con `Pageable` en todos los endpoints GET de listas
- Ejemplo:
```java
@GetMapping("/cursos")
public ResponseEntity<ApiResponse<Page<CursoDTO>>> obtenerCursos(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size,
    @RequestParam(required = false) Long periodoId)
```

**Frontend:**
- Implementar paginación en todas las tablas
- Usar componente de paginación reutilizable

**Tiempo Estimado:** 4-5 horas

---

## 📊 RESUMEN DE TIEMPO ESTIMADO

| Módulo | Tiempo Estimado |
|--------|----------------|
| Cursos | 3-4 horas |
| Ciclos | 2-3 horas |
| Asignaciones | 2-3 horas |
| Horarios | 3-4 horas |
| Pagos | 4-5 horas |
| Asistencias | 3-4 horas |
| Trámites | 2-3 horas |
| Permisos | 2-3 horas |
| Documentos | 2-3 horas |
| Reportes | 5-6 horas |
| Respaldos | 4-5 horas |
| Historial Config (Frontend) | 1-2 horas |
| Exportar Excel Auditoría | 1-2 horas |
| Paginación | 4-5 horas |
| **TOTAL** | **~40-50 horas** |

---

## 🎯 PRIORIDAD DE IMPLEMENTACIÓN

### **Prioridad ALTA (Implementar Primero):**
1. ✅ Cursos
2. ✅ Asignaciones
3. ✅ Horarios
4. ✅ Pagos
5. ✅ Tab Historial Configuración

### **Prioridad MEDIA:**
6. ✅ Ciclos
7. ✅ Asistencias
8. ✅ Trámites
9. ✅ Permisos
10. ✅ Documentos

### **Prioridad BAJA (Puede esperar):**
11. ✅ Reportes Globales
12. ✅ Respaldos
13. ✅ Exportar Excel Auditoría
14. ✅ Paginación (puede hacerse gradualmente)

---

**Última actualización:** Diciembre 2024





