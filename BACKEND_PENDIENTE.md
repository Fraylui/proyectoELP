# ⚠️ Lo que Falta en el Backend

## 📋 Resumen General

El backend está **95% completo**. Faltan principalmente métodos específicos marcados con `TODO` en los controladores y algunos servicios adicionales opcionales.

## 🔴 CRÍTICO - Implementar Ahora

### 1. **AcademicaController** - Métodos incompletos

#### ❌ `GET /academica/asistencias/pendientes`
```java
// TODO: Implementar asistencias que requieren validación
```
**Necesita**: Método en `AsistenciaService` para obtener asistencias pendientes de validación

#### ❌ `PUT /academica/asistencias/{id}/validar`
```java
// TODO: Implementar validación de asistencia
```
**Necesita**: Método en `AsistenciaService` para validar/ajustar asistencia manualmente

#### ❌ `GET /academica/horarios`
```java
// TODO: Obtener todos los horarios del periodo
```
**Necesita**: Extender `HorarioService` para obtener todos los horarios (no solo del docente autenticado)

#### ❌ `GET /academica/horarios/conflictos`
```java
// TODO: Implementar detección de conflictos
```
**Necesita**: Método en `HorarioService` para detectar conflictos de horarios (mismo docente, mismo horario)

#### ❌ Faltan endpoints de gestión de cursos:
- `POST /academica/cursos` - Crear curso
- `GET /academica/cursos` - Listar cursos
- `PUT /academica/cursos/{id}` - Actualizar curso
- `DELETE /academica/cursos/{id}` - Desactivar curso

#### ❌ Faltan endpoints de gestión de horarios:
- `POST /academica/horarios` - Crear horario
- `PUT /academica/horarios/{id}` - Modificar horario
- `DELETE /academica/horarios/{id}` - Eliminar horario

#### ❌ Faltan endpoints de asignaciones:
- `POST /academica/asignaciones` - Asignar curso a docente
- `GET /academica/asignaciones` - Listar asignaciones
- `DELETE /academica/asignaciones/{id}` - Cancelar asignación

### 2. **ContabilidadController** - Métodos incompletos

#### ❌ `GET /contabilidad/dashboard`
```java
// TODO: Implementar estadísticas del dashboard
```
**Necesita**: Método en `PagoService` para obtener estadísticas (total pagos, pendientes, aprobados, etc.)

#### ❌ `GET /contabilidad/pagos` (con filtros)
```java
// TODO: Implementar filtros avanzados
```
**Necesita**: Método en `PagoService` para filtrar pagos por periodo, mes, año, estado

#### ❌ `GET /contabilidad/pagos/pendientes`
```java
// TODO: Implementar
```
**Necesita**: Método en `PagoService` para obtener pagos con estado `PENDIENTE_REVISION`

#### ❌ `GET /contabilidad/descuentos`
```java
// TODO: Implementar
```
**Necesita**: Método para obtener descuentos agrupados con estadísticas

#### ❌ `GET /contabilidad/ajustes`
```java
// TODO: Implementar
```
**Necesita**: Método para obtener historial de ajustes de pagos

### 3. **RRHHController** - Métodos incompletos

#### ❌ `GET /rrhh/documentos`
```java
// TODO: Obtener todos los documentos enviados por RRHH
```
**Necesita**: Método en `DocumentoService` para obtener documentos por remitente

#### ❌ `GET /rrhh/documentos/observados`
```java
// TODO: Obtener documentos con observaciones
```
**Necesita**: Método en `DocumentoService` para filtrar documentos observados

#### ❌ `GET /rrhh/docentes/buscar`
```java
// TODO: Implementar búsqueda de docentes
```
**Necesita**: Método en `DocenteService` para búsqueda con filtros

### 4. **AdminController** - Métodos incompletos

#### ❌ `POST /admin/usuarios`
```java
// TODO: Implementar creación de usuario
```
**Necesita**: Método completo para crear usuarios con asignación de roles

#### ❌ `void crearCiclosParaCarrera(Carrera carrera)`
```java
// TODO: Implementar creación automática de ciclos
```
**Necesita**: Lógica para crear ciclos automáticamente al crear una carrera

### 5. **Servicios Faltantes**

#### ❌ **CursoService** (NO EXISTE)
**Falta crear completamente:**
- `crearCurso()` - Crear nuevo curso
- `actualizarCurso()` - Actualizar curso
- `desactivarCurso()` - Desactivar curso
- `obtenerCursos()` - Listar cursos con filtros
- `obtenerCursoPorId()` - Obtener detalle de curso

#### ❌ **AsignacionCursoService** (NO EXISTE)
**Falta crear completamente:**
- `asignarCurso()` - Asignar docente a curso
- `obtenerAsignaciones()` - Listar asignaciones
- `cancelarAsignacion()` - Cancelar asignación
- `reasignarClase()` - Reasignar clase (cuando se aprueba permiso)

#### ❌ Extensiones en servicios existentes:
- `AsistenciaService.obtenerAsistenciasPendientes()` - Asistencias que requieren validación
- `AsistenciaService.validarAsistencia()` - Validar/ajustar asistencia manualmente
- `HorarioService.obtenerTodosHorarios()` - Todos los horarios del periodo
- `HorarioService.detectarConflictos()` - Detectar conflictos de horarios
- `HorarioService.crearHorario()` - Crear horario
- `HorarioService.actualizarHorario()` - Actualizar horario
- `HorarioService.eliminarHorario()` - Eliminar horario
- `PagoService.obtenerPagosConFiltros()` - Filtros avanzados
- `PagoService.obtenerPagosPendientes()` - Pagos pendientes
- `PagoService.obtenerEstadisticas()` - Estadísticas del dashboard
- `DocumentoService.obtenerDocumentosPorRemitente()` - Documentos por RRHH
- `DocumentoService.obtenerDocumentosObservados()` - Documentos observados
- `DocenteService.buscarDocentes()` - Búsqueda de docentes

## 🟡 IMPORTANTE - Implementar Pronto

### 6. **Jobs Programados Adicionales**

#### ❌ **DocumentoVencimientoJob** (NO EXISTE)
**Funcionalidad**: Enviar alertas de documentos próximos a vencer
```java
@Scheduled(cron = "0 0 9 * * ?") // Diario a las 9:00 AM
public void verificarDocumentosPorVencer() {
    // Obtener documentos con fecha límite en los próximos 3 días
    // Enviar notificaciones a docentes
}
```

#### ❌ **TramiteSLAJob** (NO EXISTE)
**Funcionalidad**: Monitorear SLA de trámites y enviar alertas
```java
@Scheduled(cron = "0 0 8 * * ?") // Diario a las 8:00 AM
public void monitorearSLATramites() {
    // Obtener trámites cerca de vencer SLA
    // Notificar a RRHH
}
```

### 7. **Servicios Opcionales** (No críticos, pero útiles)

#### ❌ **EmailService** (NO EXISTE - OPCIONAL)
- Configuración SMTP
- Plantillas de email
- Envío de notificaciones por email (adicional a WebSocket)
- Envío de documentos adjuntos

#### ❌ **ReportService** (NO EXISTE - OPCIONAL)
- Generación de PDFs (liquidaciones, reportes)
- Exportación a Excel
- Exportación a CSV
- Plantillas de reportes

## 📊 Resumen de Pendientes

### Por Tipo de Componente:

| Componente | Total | Implementado | Pendiente | % Completo |
|-----------|-------|--------------|-----------|------------|
| **Controladores** | 6 | 6 | 0 | 100% |
| **Endpoints** | ~100 | ~80 | ~20 | 80% |
| **Servicios** | 15 | 11 | 4 | 73% |
| **Jobs** | 4 | 2 | 2 | 50% |
| **Repositorios** | 20+ | 20+ | 0 | 100% |
| **DTOs** | 30+ | 25+ | ~5 | 83% |

### Métodos Pendientes por Controlador:

1. **AcademicaController**: 8 métodos con TODO
2. **ContabilidadController**: 5 métodos con TODO
3. **RRHHController**: 3 métodos con TODO
4. **AdminController**: 2 métodos con TODO

### Servicios a Crear:

1. ✅ **CursoService** - CRUD completo de cursos
2. ✅ **AsignacionCursoService** - Gestión de asignaciones
3. ✅ **EmailService** - Envío de emails (opcional)
4. ✅ **ReportService** - Generación de reportes (opcional)

### Jobs a Crear:

1. ✅ **DocumentoVencimientoJob** - Alertas de vencimiento
2. ✅ **TramiteSLAJob** - Monitoreo de SLA

## 🎯 Prioridades de Implementación

### Prioridad 1 (CRÍTICO):
1. ✅ **CursoService** completo
2. ✅ **AsignacionCursoService** completo
3. ✅ Completar métodos en `AcademicaController` (cursos, horarios, asignaciones)
4. ✅ Completar métodos en `PagoService` para `ContabilidadController`
5. ✅ Completar métodos en `DocumentoService` para `RRHHController`

### Prioridad 2 (IMPORTANTE):
1. ✅ Jobs de alertas (DocumentoVencimientoJob, TramiteSLAJob)
2. ✅ Métodos de validación de asistencias
3. ✅ Detección de conflictos de horarios
4. ✅ Búsqueda de docentes

### Prioridad 3 (OPCIONAL):
1. ✅ EmailService
2. ✅ ReportService
3. ✅ Estadísticas avanzadas en dashboards

## 📝 Notas

- La mayoría de los TODOs son métodos específicos que extienden funcionalidades ya implementadas
- Los servicios faltantes (CursoService, AsignacionCursoService) son necesarios para completar la gestión académica
- Los jobs adicionales mejoran la experiencia del usuario con alertas proactivas
- Los servicios opcionales (Email, Reportes) pueden agregarse según necesidad












