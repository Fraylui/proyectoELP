# 📋 Lo que Falta en el Sistema

## 🔴 CRÍTICO - Implementar Ahora

### 1. **Dashboards sin Estadísticas** (3 controladores)

#### ❌ `AdminController.dashboard()`
- **Ubicación**: `backend/src/main/java/edu/pontificia/gestacademica/controller/AdminController.java:62`
- **Necesita**: Estadísticas generales del sistema
  - Total de usuarios activos
  - Total de periodos activos
  - Total de carreras
  - Total de cursos
  - Últimos cambios en auditoría

#### ❌ `AcademicaController.dashboard()`
- **Ubicación**: `backend/src/main/java/edu/pontificia/gestacademica/controller/AcademicaController.java:37`
- **Necesita**: Estadísticas académicas
  - Total de asistencias pendientes
  - Total de permisos pendientes
  - Total de cursos activos
  - Total de horarios del periodo

#### ❌ `RRHHController.dashboard()`
- **Ubicación**: `backend/src/main/java/edu/pontificia/gestacademica/controller/RRHHController.java:43`
- **Necesita**: Estadísticas de RRHH
  - Total de documentos pendientes
  - Total de trámites pendientes
  - Documentos observados
  - Trámites cerca de vencer SLA

---

## 🟡 IMPORTANTE - Implementar Pronto

### 2. **Recuperación de Contraseña** (Opcional pero útil)

#### ❌ `AuthController.forgotPassword()`
- **Ubicación**: `backend/src/main/java/edu/pontificia/gestacademica/controller/AuthController.java:73`
- **Necesita**:
  - Generar código de recuperación (token temporal)
  - Enviar email con código (requiere EmailService)
  - Guardar código en base de datos con expiración

#### ❌ `AuthController.resetPassword()`
- **Ubicación**: `backend/src/main/java/edu/pontificia/gestacademica/controller/AuthController.java:81`
- **Necesita**:
  - Validar código de recuperación
  - Verificar expiración
  - Actualizar contraseña
  - Invalidar código usado

**Nota**: Requiere crear `EmailService` o usar servicio externo (SendGrid, AWS SES, etc.)

---

## 🟢 MENOR - Mejoras Opcionales

### 3. **TODOs en Frontend**

#### ❌ `frontend/app/docente/pagos/page.tsx:119`
- **TODO**: Mostrar modal con detalle completo de pago
- **Impacto**: Mejora UX al ver detalles de descuentos y bonificaciones

#### ❌ `frontend/app/academica/horarios/page.tsx:150`
- **TODO**: Obtener aulaId del horario correctamente
- **Impacto**: Pequeño ajuste para mostrar aula correcta

---

## 📊 Resumen de Pendientes

| Componente | Tipo | Prioridad | Estado |
|-----------|------|-----------|--------|
| AdminController.dashboard | Backend | 🔴 CRÍTICO | TODO pendiente |
| AcademicaController.dashboard | Backend | 🔴 CRÍTICO | TODO pendiente |
| RRHHController.dashboard | Backend | 🔴 CRÍTICO | TODO pendiente |
| AuthController.forgotPassword | Backend | 🟡 IMPORTANTE | TODO pendiente |
| AuthController.resetPassword | Backend | 🟡 IMPORTANTE | TODO pendiente |
| Frontend: Modal detalle pago | Frontend | 🟢 MENOR | TODO pendiente |
| Frontend: aulaId en horarios | Frontend | 🟢 MENOR | TODO pendiente |

---

## ✅ Lo que YA está Completo

- ✅ Todos los endpoints principales funcionando
- ✅ Todos los servicios implementados
- ✅ Todos los jobs programados funcionando
- ✅ WebSocket para notificaciones
- ✅ Gráficos en dashboards
- ✅ Contextos y hooks (AuthContext, WebSocketContext)
- ✅ 26 páginas frontend implementadas
- ✅ 100+ endpoints REST
- ✅ Autenticación JWT completa

---

## 🎯 Recomendación

**Prioridad 1**: Implementar los 3 dashboards (AdminController, AcademicaController, RRHHController) - **15-30 minutos**

**Prioridad 2**: Implementar recuperación de contraseña - **1-2 horas** (si se requiere EmailService)

**Prioridad 3**: Mejoras menores en frontend - **30 minutos**

---

**Estado General**: 🟢 **95% COMPLETO**

El sistema está funcionalmente completo. Los pendientes son principalmente estadísticas en dashboards y funcionalidades opcionales de recuperación de contraseña.












