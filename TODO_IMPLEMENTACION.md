# 📋 TODO - Implementación Pendiente

## 🔴 BACKEND - Lo que falta implementar

### 📦 Controladores REST (CRÍTICOS)

#### 1. **DocenteController** ⚠️ ALTA PRIORIDAD
- `GET /api/docente/perfil` - Obtener perfil del docente autenticado
- `PUT /api/docente/perfil` - Actualizar perfil
- `GET /api/docente/horarios` - Listar horarios asignados
- `GET /api/docente/asistencias` - Historial de asistencias
- `POST /api/docente/asistencias/marcar` - Marcar entrada/salida
- `GET /api/docente/documentos` - Listar documentos recibidos
- `GET /api/docente/documentos/{id}/descargar` - Descargar PDF
- `POST /api/docente/documentos/{id}/firmar` - Firmar documento digitalmente
- `POST /api/docente/documentos/{id}/observar` - Enviar observaciones
- `GET /api/docente/pagos` - Listar liquidaciones
- `GET /api/docente/pagos/{id}/detalle` - Detalle completo de pago
- `POST /api/docente/tramites` - Crear trámite
- `GET /api/docente/tramites` - Listar trámites
- `POST /api/docente/permisos` - Solicitar permiso
- `GET /api/docente/permisos` - Listar permisos

#### 2. **AcademicaController** ⚠️ ALTA PRIORIDAD
- `GET /api/academica/dashboard` - Estadísticas del día
- `POST /api/academica/cursos` - Crear curso
- `GET /api/academica/cursos` - Listar cursos
- `PUT /api/academica/cursos/{id}` - Actualizar curso
- `DELETE /api/academica/cursos/{id}` - Desactivar curso
- `POST /api/academica/horarios` - Crear horario
- `GET /api/academica/horarios` - Listar horarios
- `GET /api/academica/horarios/conflictos` - Verificar conflictos
- `PUT /api/academica/horarios/{id}` - Modificar horario
- `DELETE /api/academica/horarios/{id}` - Eliminar horario
- `POST /api/academica/asignaciones` - Asignar curso a docente
- `GET /api/academica/asignaciones` - Listar asignaciones
- `DELETE /api/academica/asignaciones/{id}` - Cancelar asignación
- `GET /api/academica/asistencias/pendientes` - Asistencias que requieren validación
- `PUT /api/academica/asistencias/{id}/validar` - Validar/ajustar asistencia
- `GET /api/academica/asistencias/estadisticas` - Reportes de asistencia
- `GET /api/academica/permisos/pendientes` - Permisos pendientes de aprobación
- `PUT /api/academica/permisos/{id}/aprobar` - Aprobar permiso
- `PUT /api/academica/permisos/{id}/rechazar` - Rechazar permiso
- `GET /api/academica/docentes/disponibilidad` - Buscar docentes disponibles
- `POST /api/academica/reasignaciones` - Reasignar clase manualmente

#### 3. **RRHHController** ⚠️ ALTA PRIORIDAD
- `GET /api/rrhh/dashboard` - Resumen de documentos y trámites
- `POST /api/rrhh/documentos` - Subir documento PDF
- `GET /api/rrhh/documentos` - Listar documentos enviados
- `PUT /api/rrhh/documentos/{id}` - Editar documento
- `POST /api/rrhh/documentos/enviar-individual` - Enviar a docente específico
- `POST /api/rrhh/documentos/enviar-masivo` - Envío masivo
- `GET /api/rrhh/documentos/{id}/destinatarios` - Estado por destinatario
- `GET /api/rrhh/documentos/observados` - Documentos con observaciones
- `GET /api/rrhh/tramites` - Listar trámites
- `GET /api/rrhh/tramites/nuevos` - Trámites sin atender
- `PUT /api/rrhh/tramites/{id}/atender` - Atender trámite
- `PUT /api/rrhh/tramites/{id}/responder` - Responder trámite
- `PUT /api/rrhh/tramites/{id}/requiere-info` - Solicitar más información
- `POST /api/rrhh/tramites/{id}/adjuntar` - Adjuntar documentos
- `GET /api/rrhh/docentes/buscar` - Buscar docentes
- `GET /api/rrhh/estadisticas/documentos` - Reportes de documentos
- `GET /api/rrhh/estadisticas/tramites` - Estadísticas de trámites

#### 4. **ContabilidadController** ⚠️ ALTA PRIORIDAD
- `GET /api/contabilidad/dashboard` - Resumen financiero
- `GET /api/contabilidad/pagos` - Listar pagos
- `GET /api/contabilidad/pagos/{id}` - Detalle de liquidación
- `PUT /api/contabilidad/pagos/{id}/aprobar` - Aprobar pago
- `POST /api/contabilidad/pagos/{id}/ajustar` - Aplicar ajuste manual
- `GET /api/contabilidad/pagos/pendientes` - Pagos pendientes de revisión
- `GET /api/contabilidad/descuentos` - Listar descuentos
- `GET /api/contabilidad/ajustes` - Historial de ajustes
- `PUT /api/contabilidad/configuracion/tolerancia` - Modificar tolerancia
- `PUT /api/contabilidad/configuracion/tarifa` - Ajustar tarifa
- `GET /api/contabilidad/estadisticas/periodo` - Reporte financiero
- `GET /api/contabilidad/estadisticas/descuentos` - Análisis de descuentos
- `GET /api/contabilidad/exportar/liquidaciones` - Exportar a Excel
- `POST /api/contabilidad/pagos/recalcular` - Recalcular pagos

#### 5. **AdminController** ⚠️ ALTA PRIORIDAD
- `GET /api/admin/dashboard` - Estadísticas del sistema
- `POST /api/admin/usuarios` - Crear usuario
- `GET /api/admin/usuarios` - Listar usuarios
- `PUT /api/admin/usuarios/{id}` - Actualizar usuario
- `DELETE /api/admin/usuarios/{id}` - Desactivar usuario
- `PUT /api/admin/usuarios/{id}/activar` - Reactivar usuario
- `PUT /api/admin/usuarios/{id}/cambiar-rol` - Cambiar rol
- `POST /api/admin/usuarios/{id}/resetear-password` - Resetear contraseña
- `GET /api/admin/auditoria` - Consultar logs
- `GET /api/admin/auditoria/usuario/{id}` - Logs de usuario
- `GET /api/admin/auditoria/entidad/{tipo}/{id}` - Historial de entidad
- `GET /api/admin/auditoria/exportar` - Exportar logs
- `GET /api/admin/configuracion` - Listar configuraciones
- `PUT /api/admin/configuracion/{clave}` - Actualizar configuración
- `GET /api/admin/periodos` - Listar periodos
- `POST /api/admin/periodos` - Crear periodo
- `PUT /api/admin/periodos/{id}` - Actualizar periodo
- `PUT /api/admin/periodos/{id}/activar` - Activar periodo
- `GET /api/admin/carreras` - Listar carreras
- `POST /api/admin/carreras` - Crear carrera
- `PUT /api/admin/carreras/{id}` - Actualizar carrera
- `GET /api/admin/aulas` - Listar aulas
- `POST /api/admin/aulas` - Crear aula
- `PUT /api/admin/aulas/{id}` - Actualizar aula
- `GET /api/admin/reportes/actividad` - Reporte de actividad

#### 6. **AuthController** - Completar
- `POST /api/auth/refresh` - Renovar access token
- `POST /api/auth/logout` - Cerrar sesión
- `POST /api/auth/forgot-password` - Recuperar contraseña
- `POST /api/auth/reset-password` - Resetear contraseña con código

#### 7. **NotificacionController**
- `GET /api/notificaciones` - Listar notificaciones del usuario
- `PUT /api/notificaciones/{id}/leido` - Marcar como leída
- `PUT /api/notificaciones/marcar-todas-leidas` - Marcar todas como leídas
- `GET /api/notificaciones/desde/{timestamp}` - Notificaciones desde timestamp

### 🔧 Servicios de Negocio (CRÍTICOS)

#### 1. **DocenteService**
- Lógica de negocio para docentes
- Validaciones de perfil
- Cálculos de disponibilidad

#### 2. **AsistenciaService** ⚠️ CRÍTICO
- Cálculo automático de descuentos por tardanza
- Validación de horarios
- Reglas de tolerancia (5 minutos)
- Cálculo de minutos de retraso
- Estados: PRESENTE, TARDE, AUSENTE, JUSTIFICADO

#### 3. **PagoService** ⚠️ CRÍTICO
- Generación automática de liquidaciones mensuales
- Cálculo de pagoBase (horas × tarifa)
- Suma de descuentos
- Aplicación de bonificaciones
- Generación de detalleJson

#### 4. **DocumentoService** ⚠️ CRÍTICO
- Cálculo de hash SHA-256 al subir
- Validación de integridad al firmar
- Manejo de versiones
- Envío masivo con filtros
- Reenvío a docentes con observaciones

#### 5. **PermisoService** ⚠️ CRÍTICO
- Validación de fechas
- Identificación de clases afectadas
- Búsqueda de docentes disponibles para reasignación
- Creación de AsignacionCurso temporales
- Actualización de Horarios
- Marcado de asistencias como JUSTIFICADO

#### 6. **TramiteService**
- Validación de tipos de trámite
- Cálculo de tiempo de respuesta
- Alertas de SLA (5 días hábiles)
- Escalamiento automático

#### 7. **HorarioService**
- Validación de conflictos (mismo docente, misma aula)
- Verificación de rangos horarios
- Validación de tipo de aula

#### 8. **CursoService**
- Validación de códigos únicos
- Asociación con carreras y ciclos

#### 9. **NotificacionService**
- Envío de notificaciones WebSocket
- Envío de emails
- Agrupación de notificaciones similares

#### 10. **ConfiguracionSistemaService**
- Lectura de configuraciones
- Validación de tipos
- Historial de cambios

### ⏰ Jobs Programados (CRÍTICOS)

#### 1. **AsistenciaJob** ⚠️ CRÍTICO
- `@Scheduled(cron = "0 59 23 * * ?")` - Diario a las 23:59
- Procesar asistencias del día
- Calcular descuentos automáticamente
- Crear asistencias AUSENTE para horarios sin marcado
- Generar reporte diario para Área Académica

#### 2. **PagoJob** ⚠️ CRÍTICO
- `@Scheduled(cron = "0 0 0 L * ?")` - Último día del mes a las 00:00
- Generar liquidaciones para todos los docentes
- Calcular pagoBase, descuentos, bonificaciones
- Crear registros de Pago con estado CALCULADO
- Enviar notificaciones a Contabilidad

#### 3. **DocumentoVencimientoJob**
- `@Scheduled(cron = "0 0 * * * ?")` - Cada hora
- Identificar documentos próximos a vencer
- Enviar recordatorios
- Marcar documentos vencidos

#### 4. **TramiteSLAJob**
- `@Scheduled(cron = "0 0 8-18 * * MON-FRI")` - Cada 2 horas en horario laboral
- Verificar trámites próximos a superar SLA
- Enviar alertas
- Escalar trámites urgentes

#### 5. **TokenCleanupJob**
- `@Scheduled(cron = "0 0 3 * * ?")` - Diario a las 03:00
- Limpiar tokens revocados expirados

#### 6. **AuditoriaBackupJob**
- `@Scheduled(cron = "0 0 2 * * SUN")` - Domingos a las 02:00
- Exportar auditoría de la semana
- Comprimir y almacenar

#### 7. **EstadisticasJob**
- `@Scheduled(cron = "0 0 1 1 * ?")` - Primer día de cada mes
- Generar estadísticas agregadas
- Crear dashboard ejecutivo

### 🔐 DTOs (Data Transfer Objects)

#### Faltan DTOs para:
- DocenteDTO (crear, actualizar, respuesta)
- CursoDTO
- HorarioDTO
- AsistenciaDTO (marcar, respuesta)
- DocumentoDTO (crear, respuesta, enviar)
- TramiteDTO (crear, responder)
- PagoDTO (respuesta, detalle)
- PermisoDTO (crear, aprobar)
- PeriodoDTO
- CarreraDTO
- AulaDTO
- AsignacionCursoDTO
- DescuentoDTO
- AjustePagoDTO
- NotificacionDTO

### 🔔 WebSocket Handlers

#### 1. **WebSocketController**
- Configuración de canales topic y queue
- Handlers para envío de notificaciones
- Integración con NotificacionService

#### 2. **WebSocketEventListener**
- Event listeners para diferentes eventos del sistema
- Disparar notificaciones automáticas

### 📧 Servicio de Email

#### 1. **EmailService**
- Configuración SMTP
- Plantillas de email
- Envío de notificaciones
- Envío de documentos adjuntos

### 📄 Manejo de Archivos

#### 1. **FileStorageService**
- Subida de archivos (PDF, imágenes)
- Validación de formato y tamaño
- Almacenamiento en servidor o cloud (S3)
- Generación de URLs
- Eliminación de archivos

### 📊 Exportación de Reportes

#### 1. **ReportService**
- Generación de PDFs (Apache PDFBox o iText)
- Exportación a Excel (Apache POI)
- Exportación a CSV
- Plantillas de reportes

### ⚙️ Repositorios Adicionales

#### Faltan queries personalizadas en:
- CursoRepository
- HorarioRepository
- CarreraRepository
- CicloRepository
- AulaRepository
- AsignacionCursoRepository
- DescuentoRepository
- AjustePagoRepository
- NotificacionRepository

### 🛡️ Validaciones y Excepciones

#### 1. **GlobalExceptionHandler**
- Manejo centralizado de excepciones
- Respuestas HTTP consistentes
- Logging de errores

#### 2. **CustomExceptions**
- NotFoundException
- ValidationException
- BusinessRuleException
- UnauthorizedException

### 🧪 Testing

#### Tests faltantes:
- Unit tests para servicios
- Integration tests para controladores
- Repository tests
- Security tests

---

## 🟡 FRONTEND - Lo que falta implementar

### 🏗️ Estructura Base

#### 1. **Componentes UI Base**
- `Button` - Botones reutilizables (primary, secondary, danger)
- `Input` - Inputs con validación
- `Card` - Tarjetas de contenido
- `Modal` - Modales reutilizables
- `Dropdown` - Menús desplegables
- `Toast` - Notificaciones toast
- `Table` - Tablas con paginación y ordenamiento
- `Chart` - Wrapper para Recharts
- `Loading` - Spinners y skeletons
- `Badge` - Etiquetas de estado
- `Avatar` - Fotos de perfil

#### 2. **Componentes de Layout**
- `Header` - Header con logo, usuario, notificaciones
- `Sidebar` - Menú lateral por rol
- `Footer` - Pie de página
- `PageContainer` - Contenedor de páginas
- `Breadcrumbs` - Navegación de breadcrumbs

#### 3. **Componentes de Formularios**
- `LoginForm` - ✅ Ya existe
- `MarcarAsistenciaForm` - Formulario para marcar asistencia
- `EnviarDocumentoForm` - Wizard de envío de documentos
- `SolicitarTramiteForm` - Formulario de trámites
- `CrearCursoForm` - Formulario de cursos
- `CrearHorarioForm` - Formulario de horarios
- `AsignarDocenteForm` - Asignación de docentes

#### 4. **Componentes de Tablas**
- `TablaAsistencias` - Tabla de asistencias con filtros
- `TablaDocumentos` - Tabla de documentos
- `TablaPagos` - Tabla de liquidaciones
- `TablaTramites` - Tabla de trámites
- `TablaUsuarios` - Tabla de usuarios (admin)
- `TablaHorarios` - Tabla de horarios

#### 5. **Componentes de Gráficos**
- `GraficoAsistencias` - Gráfico de asistencias
- `GraficoPagos` - Evolución de pagos
- `GraficoTramites` - Volumen de trámites
- `GraficoPuntualidad` - Puntualidad por docente

#### 6. **Componentes Compartidos**
- `NotificationBell` - Icono de notificaciones con badge
- `UserProfile` - Perfil de usuario
- `SearchBar` - Barra de búsqueda
- `DatePicker` - Selector de fechas
- `FileUpload` - Subida de archivos

### 📱 Páginas por Rol

#### 1. **Docente** (`/docente/`)
- ✅ `/login` - Ya existe
- ❌ `/docente/dashboard` - Dashboard principal
- ❌ `/docente/horarios` - Vista de horarios (calendario y lista)
- ❌ `/docente/asistencias` - Historial de asistencias
- ❌ `/docente/asistencias/marcar` - Modal para marcar asistencia
- ❌ `/docente/documentos` - Lista de documentos recibidos
- ❌ `/docente/documentos/[id]` - Ver y firmar documento
- ❌ `/docente/pagos` - Lista de liquidaciones
- ❌ `/docente/pagos/[id]` - Detalle completo de pago
- ❌ `/docente/tramites` - Lista y crear trámites
- ❌ `/docente/tramites/[id]` - Detalle de trámite
- ❌ `/docente/permisos` - Solicitar y listar permisos
- ❌ `/docente/perfil` - Editar perfil personal

#### 2. **Área Académica** (`/academica/`)
- ❌ `/academica/dashboard` - Dashboard con estadísticas
- ❌ `/academica/cursos` - Gestión de cursos (CRUD)
- ❌ `/academica/horarios` - Gestión de horarios (calendario visual)
- ❌ `/academica/asignaciones` - Asignar docentes a cursos
- ❌ `/academica/asistencias` - Validar asistencias
- ❌ `/academica/permisos` - Aprobar/rechazar permisos
- ❌ `/academica/reasignaciones` - Reasignar clases
- ❌ `/academica/aulas` - Gestión de aulas
- ❌ `/academica/reportes` - Generar reportes

#### 3. **Recursos Humanos** (`/rrhh/`)
- ❌ `/rrhh/dashboard` - Dashboard con documentos y trámites
- ❌ `/rrhh/documentos` - Lista de documentos enviados
- ❌ `/rrhh/documentos/nuevo` - Wizard de envío de documentos
- ❌ `/rrhh/documentos/[id]` - Ver detalle y destinatarios
- ❌ `/rrhh/envio-masivo` - Envío masivo con templates
- ❌ `/rrhh/tramites` - Gestión de trámites
- ❌ `/rrhh/tramites/[id]` - Atender trámite
- ❌ `/rrhh/busqueda` - Búsqueda de docentes
- ❌ `/rrhh/estadisticas` - Estadísticas de documentos y trámites

#### 4. **Contabilidad y Finanzas** (`/contabilidad/`)
- ❌ `/contabilidad/dashboard` - Dashboard financiero
- ❌ `/contabilidad/pagos` - Gestión de liquidaciones
- ❌ `/contabilidad/pagos/[id]` - Detalle y aprobar pago
- ❌ `/contabilidad/pagos/[id]/ajustar` - Modal de ajuste manual
- ❌ `/contabilidad/descuentos` - Análisis de descuentos
- ❌ `/contabilidad/ajustes` - Historial de ajustes
- ❌ `/contabilidad/configuracion` - Configurar parámetros
- ❌ `/contabilidad/reportes` - Reportes financieros

#### 5. **Administración General** (`/admin/`)
- ❌ `/admin/dashboard` - Dashboard del sistema
- ❌ `/admin/usuarios` - Gestión de usuarios
- ❌ `/admin/usuarios/nuevo` - Wizard de creación de usuario
- ❌ `/admin/periodos` - Gestión de periodos académicos
- ❌ `/admin/carreras` - Gestión de carreras
- ❌ `/admin/auditoria` - Consultar logs del sistema
- ❌ `/admin/configuracion` - Configuración global
- ❌ `/admin/respaldos` - Gestión de respaldos

### 🔌 Integración con Backend

#### 1. **Servicios API** (`lib/api/`)
- ✅ `axiosInstance.ts` - Ya existe
- ❌ `docenteService.ts` - Llamadas API de docente
- ❌ `academicaService.ts` - Llamadas API académica
- ❌ `rrhhService.ts` - Llamadas API RRHH
- ❌ `contabilidadService.ts` - Llamadas API contabilidad
- ❌ `adminService.ts` - Llamadas API admin
- ❌ `documentoService.ts` - Gestión de documentos
- ❌ `asistenciaService.ts` - Gestión de asistencias
- ❌ `pagoService.ts` - Gestión de pagos
- ❌ `tramiteService.ts` - Gestión de trámites
- ❌ `notificacionService.ts` - Gestión de notificaciones

#### 2. **WebSocket Client** (`lib/websocket/`)
- ❌ `websocketClient.ts` - Cliente STOMP
- ❌ `useWebSocket.ts` - Hook de React para WebSocket
- ❌ `websocketContext.tsx` - Context de WebSocket

#### 3. **Hooks Personalizados** (`hooks/`)
- ❌ `useAuth.ts` - Autenticación
- ❌ `useNotifications.ts` - Notificaciones
- ❌ `usePagination.ts` - Paginación
- ❌ `useFilters.ts` - Filtros
- ❌ `useForm.ts` - Validación de formularios

#### 4. **Contextos** (`contexts/`)
- ❌ `AuthContext.tsx` - Estado de autenticación
- ❌ `NotificationContext.tsx` - Estado de notificaciones
- ❌ `WebSocketContext.tsx` - Conexión WebSocket
- ❌ `ThemeContext.tsx` - Tema claro/oscuro

### 🎨 Estilos y Temas

#### 1. **Tema por Rol**
- Colores personalizados por rol en `tailwind.config.js`
- Estilos de badges según estado
- Paleta de colores completa

#### 2. **Modo Oscuro**
- Implementar toggle de tema
- Variables CSS para modo oscuro
- Transiciones suaves

### 🔐 Protección de Rutas

#### 1. **Middleware de Autenticación** (`middleware.ts`)
- ❌ Verificar token JWT
- ❌ Validar rol del usuario
- ❌ Redirigir según rol
- ❌ Proteger rutas por rol

#### 2. **HOC de Protección**
- ❌ `withAuth` - HOC para páginas protegidas
- ❌ `withRole` - HOC para validar rol específico

### 📊 Funcionalidades Avanzadas

#### 1. **Visualización de PDFs**
- Integrar visor de PDF (react-pdf o PDF.js)
- Visualización embebida en modales
- Descarga de documentos

#### 2. **Calendarios Interactivos**
- Calendario semanal para horarios
- Calendario mensual para asistencias
- Integrar react-big-calendar o similar

#### 3. **Gráficos Interactivos**
- Gráficos con Recharts
- Tooltips y leyendas
- Exportación de gráficos

#### 4. **Exportación de Datos**
- Exportar tablas a Excel
- Exportar reportes a PDF
- Generar CSV

#### 5. **Búsqueda y Filtros Avanzados**
- Búsqueda en tiempo real
- Filtros múltiples
- Guardar filtros favoritos

### 🔔 Sistema de Notificaciones

#### 1. **Componente de Notificaciones**
- Dropdown de notificaciones
- Badge con contador
- Lista de notificaciones
- Marcar como leída

#### 2. **Toasts**
- Integrar react-toastify
- Diferentes tipos (success, error, warning, info)
- Sonidos opcionales

#### 3. **Integración WebSocket**
- Conexión automática al iniciar sesión
- Reconexión automática
- Recepción de notificaciones en tiempo real
- Actualización de UI automática

### 📱 Responsive Design

#### 1. **Adaptaciones Móviles**
- Sidebar colapsable en móvil
- Tablas con scroll horizontal
- Modales fullscreen en móvil
- Menú hamburguesa

#### 2. **Adaptaciones Tablet**
- Grid adaptable
- Sidebar opcional
- Navegación táctil

### 🧪 Testing

#### 1. **Tests Unitarios**
- Tests de componentes
- Tests de hooks
- Tests de utilidades

#### 2. **Tests de Integración**
- Tests de flujos completos
- Tests E2E con Playwright

### 📦 Utilidades

#### 1. **Helpers** (`lib/utils/`)
- ❌ `formatters.ts` - Formateo de fechas, moneda, etc.
- ❌ `validators.ts` - Validaciones de formularios
- ❌ `constants.ts` - Constantes de la aplicación
- ❌ `helpers.ts` - Funciones auxiliares

#### 2. **Constantes** (`lib/constants/`)
- ❌ `roles.ts` - Roles del sistema
- ❌ `estados.ts` - Estados de entidades
- ❌ `tipos.ts` - Tipos de documentos, trámites, etc.

### 🔧 Configuración

#### 1. **Variables de Entorno** (`.env.local`)
- URL del backend
- Configuración de WebSocket
- Configuración de email (si aplica)

#### 2. **Configuración Next.js**
- ✅ Ya existe configuración básica
- Ajustar para producción
- Optimizaciones de imágenes
- Configuración de PWA (opcional)

---

## 📊 Resumen de Progreso

### Backend: ~15% completado
- ✅ Estructura base
- ✅ Entidades JPA
- ✅ Repositorios básicos
- ✅ Autenticación JWT
- ✅ Middleware de auditoría
- ❌ Controladores REST (95% faltante)
- ❌ Servicios de negocio (90% faltante)
- ❌ Jobs programados (100% faltante)
- ❌ WebSocket handlers (100% faltante)
- ❌ Servicio de email (100% faltante)

### Frontend: ~5% completado
- ✅ Estructura base Next.js
- ✅ Página de login
- ✅ Configuración de Tailwind
- ✅ Cliente Axios
- ❌ Componentes UI (95% faltante)
- ❌ Páginas por rol (98% faltante)
- ❌ Integración API (95% faltante)
- ❌ WebSocket client (100% faltante)
- ❌ Contextos y hooks (100% faltante)

---

## 🎯 Prioridades de Implementación

### Fase 1 - Funcionalidad Básica (CRÍTICO)
1. DocenteService + DocenteController (marcar asistencia)
2. AsistenciaService + lógica de descuentos
3. Dashboard de docente básico
4. Componente de marcar asistencia

### Fase 2 - Gestión Documental
1. DocumentoService + DocumentoController
2. Cálculo de hash SHA-256
3. Dashboard de RRHH
4. Wizard de envío de documentos
5. Visualizador de PDFs

### Fase 3 - Liquidación de Pagos
1. PagoService + PagoJob
2. ContabilidadController
3. Dashboard de contabilidad
4. Cálculo automático de liquidaciones

### Fase 4 - Gestión Académica
1. CursoService + HorarioService
2. AcademicaController completo
3. Dashboard académica
4. Gestión de permisos y reasignaciones

### Fase 5 - Administración y Notificaciones
1. AdminController
2. WebSocket handlers
3. NotificacionService
4. Sistema de notificaciones en tiempo real

### Fase 6 - Pulido y Optimización
1. Reportes y estadísticas
2. Exportación de datos
3. Testing
4. Optimizaciones de rendimiento












