# 📋 Resumen de Funcionalidades Faltantes Identificadas

## ✅ Recientemente Implementado
1. **Página de Permisos para Docentes** (`/docente/permisos/page.tsx`) ✅ COMPLETADO
2. **Mejora de Resumen de Asistencia** ✅ COMPLETADO  
3. **Exportación PDF de Historial de Asistencias** ✅ COMPLETADO

---

## 🔴 ALTA PRIORIDAD - Falta Implementar

### 1. ❌ **Vista Detallada de Pago con Descuentos y Ajustes**
**Estado Actual:**
- Existe vista básica de detalle (`selectedPago`)
- Existe endpoint backend: `GET /docente/pagos/{id}/detalle` ✅
- **NO se usa** el endpoint de detalle completo en frontend ❌
- El endpoint devuelve `List<DescuentoDTO>` y `List<AjustePagoDTO>` pero no se muestran

**Problema:**
- Los docentes ven solo información básica (horas, monto)
- No ven el desglose de descuentos individuales
- No ven los ajustes manuales aplicados
- No ven detalles de bonificaciones

**Implementación Necesaria:**
- Crear modal o sección expandida que use `pagoService.obtenerDetallePago(id)`
- Mostrar tabla de descuentos con motivo, monto, tipo
- Mostrar tabla de ajustes con motivo, monto, fecha
- Mostrar desglose completo de bonificaciones
- Integrar con el onClick de la tabla de pagos

---

### 2. ❌ **Vista Detallada de Trámite con Historial Completo**
**Estado Actual:**
- Existe lista básica de trámites ✅
- Existe tabla con información básica ✅
- **NO existe** modal o página de detalle ❌
- El backend tiene más información (`atendidoPor`, `tiempoRespuesta`, `documentosAdjuntos`)

**Problema:**
- Los docentes no pueden ver quién atendió el trámite
- No ven el tiempo de respuesta (SLA)
- No ven documentos adjuntos si existen
- No hay vista del historial completo de estados

**Implementación Necesaria:**
- Crear modal de detalle de trámite
- Mostrar información completa: quien atendió, fechas, SLA
- Mostrar documentos adjuntos si existen
- Mostrar historial de estados si está disponible
- Integrar con onClick de la tabla

---

### 3. ❌ **Historial de Cambios de Configuración**
**Estado Actual:**
- Se guarda solo `modificadoPor` y `fechaModificacion` en `ConfiguracionSistema`
- **NO existe** entidad de historial ❌
- **NO existe** tabla/página para ver cambios ❌

**Problema:**
- No se puede auditar quién cambió qué configuración y cuándo
- No se guarda el valor anterior
- No hay trazabilidad de cambios

**Implementación Necesaria Backend:**
- Crear entidad `HistorialConfiguracion` con:
  - `configuracionId`, `clave`, `valorAnterior`, `valorNuevo`
  - `modificadoPor`, `fechaModificacion`, `motivo`
- Modificar `ConfiguracionSistemaService` para guardar historial
- Crear endpoint `GET /admin/configuracion/historial`

**Implementación Necesaria Frontend:**
- Agregar tab "Historial" en `/admin/configuracion`
- Mostrar tabla de cambios con filtros (por configuración, fecha, usuario)
- Mostrar valores antes/después

---

### 4. ❌ **Exportación Excel de Auditoría**
**Estado Actual:**
- Existe exportación CSV ✅
- Existe exportación PDF ✅
- **NO existe** exportación Excel ❌

**Implementación Necesaria:**
- Backend: Endpoint `GET /admin/auditoria/exportar-excel` usando Apache POI
- Frontend: Botón "Exportar Excel" en `/admin/auditoria`
- Ya está Apache POI en `pom.xml` ✅

---

## 🟡 MEDIA PRIORIDAD - Mejoras

### 5. ⚠️ **UI para Reasignación de Clases desde Permisos**
**Estado Actual:**
- Backend tiene endpoint: `POST /academica/asignaciones/{id}/reasignar` ✅
- Frontend: NO tiene UI para reasignar ❌

**Problema:**
- Cuando se aprueba un permiso, no hay manera fácil de reasignar la clase
- Falta modal o sección para buscar docentes disponibles y reasignar

**Implementación Necesaria:**
- Agregar botón "Reasignar Clase" en `/academica/permisos` cuando se aprueba
- Modal con búsqueda de docentes disponibles
- Integrar con endpoint existente

---

### 6. ⚠️ **Mejoras en Vista de Detalle de Trámite (RRHH)**
**Estado Actual:**
- Existe lista y responder trámite ✅
- Falta vista detallada completa ❌

**Problema Similar:**
- RRHH no puede ver historial completo de un trámite
- No se muestra información completa del docente
- No se muestran documentos adjuntos

---

## 🟢 BAJA PRIORIDAD - Mejoras Opcionales

### 7. ⚠️ **Gráficos Avanzados en Dashboards**
- Más visualizaciones de tendencias
- Gráficos comparativos entre periodos

### 8. ⚠️ **Notificaciones en Tiempo Real Mejoradas**
- Bell de notificaciones con contador
- Centro de notificaciones
- Notificaciones toast más visibles

### 9. ⚠️ **Búsqueda Global**
- Búsqueda unificada que busque en múltiples módulos

---

## 📊 RESUMEN

### Funcionalidades Críticas Faltantes: **4**
1. Vista detallada de pago con descuentos/ajustes
2. Vista detallada de trámite con historial
3. Historial de cambios de configuración
4. Exportación Excel de auditoría

### Mejoras Importantes: **2**
5. UI para reasignación de clases
6. Mejoras en vista de trámites (RRHH)

### Mejoras Opcionales: **3**
7. Gráficos avanzados
8. Notificaciones mejoradas
9. Búsqueda global

---

## 🎯 RECOMENDACIÓN PRIORITARIA

**Implementar AHORA:**
1. **Vista Detallada de Pago** - Los docentes necesitan ver el desglose completo
2. **Vista Detallada de Trámite** - Mejora importante de UX
3. **Historial de Configuración** - Importante para auditoría

**Implementar PRONTO:**
4. Exportación Excel de auditoría (complementa CSV y PDF)
5. UI para reasignación de clases

**Implementar DESPUÉS:**
- Resto de mejoras opcionales





