# 📚 Documentación Completa del Sistema de Gestión Académica

**Versión:** 1.0.0  
**Fecha:** Diciembre 2024  
**Descripción:** Sistema integral para la gestión académica de la Escuela Pontificia

---

## 📋 Tabla de Contenidos

1. [Arquitectura del Sistema](#arquitectura-del-sistema)
2. [Roles de Usuario](#roles-de-usuario)
3. [Flujo Principal del Sistema](#flujo-principal-del-sistema)
4. [Módulos y Funcionalidades](#módulos-y-funcionalidades)
5. [Lógica de Negocio](#lógica-de-negocio)
6. [Procesos Automatizados](#procesos-automatizados)

---

## 🏗️ Arquitectura del Sistema

### Tecnologías
- **Backend:** Spring Boot 3.2.0 (Java 17)
- **Frontend:** Next.js (React, TypeScript)
- **Base de Datos:** PostgreSQL
- **Autenticación:** JWT (JSON Web Tokens)
- **WebSockets:** Notificaciones en tiempo real
- **PDFs:** iTextPDF 8.0.2
- **Excel:** Apache POI 5.2.5

### Estructura
```
Sistema de Gestión Académica
├── Backend (Spring Boot)
│   ├── Model (Entidades JPA)
│   ├── Repository (JPA Repositories)
│   ├── Service (Lógica de Negocio)
│   ├── Controller (REST API)
│   ├── Scheduled Jobs (Tareas Automáticas)
│   └── Security (JWT, Roles)
└── Frontend (Next.js)
    ├── app/ (Rutas por Rol)
    ├── components/ (Componentes Reutilizables)
    └── lib/api/ (Servicios de API)
```

---

## 👥 Roles de Usuario

### 1. **DOCENTE** (Teacher)
**Ruta:** `/docente/*`

#### Dashboard Principal
- **Estadísticas personales:**
  - Horas trabajadas del mes
  - Asistencias registradas
  - Clases programadas hoy
  - Pagos pendientes
  - Trámites pendientes

#### Funcionalidades Disponibles:

**1. Asistencias (`/docente/asistencias`)**
- **Vista del calendario:** Muestra clases asignadas con horarios
- **Marcar entrada:**
  - El sistema permite marcar entrada cuando hay una clase programada
  - Muestra hora asignada vs hora marcada
  - Calcula minutos de retraso automáticamente
  - Formato 12 horas (AM/PM)
- **Marcar salida:**
  - El botón aparece automáticamente después de marcar entrada
  - Calcula horas trabajadas automáticamente
  - Muestra resumen: Estado, Entrada, Salida, Horas trabajadas, Tardanza, Observación
- **Resumen de asistencia:**
  - Estado: "Asistencia registrada" cuando está completo
  - Observación: "Pago habilitado" o "Pago no válido"
- **Exportar PDF:** Descarga historial completo de asistencias

**2. Horarios (`/docente/horarios`)**
- Visualiza todos sus horarios asignados
- Ve días, horas, cursos y aulas
- Filtrado por período

**3. Pagos (`/docente/pagos`)**
- Lista de pagos mensuales
- Estados: PENDIENTE_REVISION, APROBADO, PAGADO, RECHAZADO
- **Vista detallada de pago:**
  - Monto base
  - Descuentos aplicados (tardanzas, ausencias)
  - Bonificaciones (puntualidad perfecta, asistencia completa)
  - Ajustes manuales (con fecha y responsable)
  - Total a pagar
  - Fechas de cálculo y pago
  - Referencia bancaria (si aplica)

**4. Trámites (`/docente/tramites`)**
- Crear solicitudes a RRHH:
  - Tipo: Licencia, Certificado, Otros
  - Prioridad: Alta, Media, Baja
  - Descripción y documentos adjuntos
- Ver estado de trámites:
  - NUEVO, EN_REVISION, RESUELTO, RECHAZADO
- **Vista detallada:**
  - Quién atendió el trámite
  - Tiempo de respuesta (SLA)
  - Respuesta de RRHH
  - Documentos adjuntos

**5. Permisos (`/docente/permisos`)**
- Solicitar permisos:
  - Fecha inicio y fin
  - Motivo
  - Tipo: Personal, Médico, Otros
- Ver estado: PENDIENTE, APROBADO, RECHAZADO
- Ver historial completo

**6. Documentos (`/docente/documentos`)**
- Ver documentos enviados por RRHH
- Firmar electrónicamente (Ley 27269)
- Dejar observaciones

**7. Historial (`/docente/historial`)**
- Ver historial completo de:
  - Asistencias
  - Pagos
  - Trámites
  - Permisos

---

### 2. **ACADÉMICA** (Academic Staff)
**Ruta:** `/academica/*`

#### Dashboard Principal
- Asistencias pendientes de revisar
- Permisos pendientes de aprobar
- Cursos activos
- Horarios del período activo
- Conflictos de horarios

#### Funcionalidades Disponibles:

**1. Asignaciones y Horarios (`/academica/asignaciones-horarios`)**
- **Tab 1: Asignaciones**
  - Lista de asignaciones de cursos a docentes
  - Crear nueva asignación:
    - Seleccionar docente, curso, período, aula
    - El sistema valida conflictos automáticamente
  - Cancelar asignaciones
  - Reasignar clases (cuando hay permisos aprobados)
  
- **Tab 2: Horarios**
  - Crear horarios para cursos:
    - Día de la semana
    - Hora inicio y fin
    - Aula (opcional)
    - Tipo de aula (Teoría, Laboratorio)
  - Editar y eliminar horarios
  - Detección automática de conflictos:
    - Conflicto de docente (mismo docente, mismo día, horarios solapados)
    - Conflicto de aula (misma aula, mismo día, horarios solapados)

**2. Permisos (`/academica/permisos`)**
- Ver todos los permisos solicitados por docentes
- Aprobar o rechazar permisos
- Al aprobar, puede reasignar la clase a otro docente disponible
- El sistema busca docentes disponibles automáticamente

**3. Cursos (`/academica/cursos`)**
- Gestionar cursos:
  - Crear, editar, eliminar
  - Asignar a carreras y ciclos
  - Configurar créditos y horas

**4. Dashboard de Estadísticas**
- Gráficos de:
  - Asistencias por período
  - Horarios más solicitados
  - Docentes con más asignaciones

---

### 3. **RRHH** (Human Resources)
**Ruta:** `/rrhh/*`

#### Dashboard Principal
- Trámites nuevos sin atender
- Documentos pendientes de generar
- Boletas de pago pendientes de entrega
- Estadísticas de trámites

#### Funcionalidades Disponibles:

**1. Trámites (`/rrhh/tramites`)**
- Ver todos los trámites solicitados por docentes
- Filtrar por estado (NUEVO, EN_REVISION, RESUELTO)
- **Atender trámite:**
  - Cambia estado a EN_REVISION
  - Se registra quién lo está atendiendo
- **Responder trámite:**
  - Agregar respuesta
  - Cambiar estado final (RESUELTO, RECHAZADO)
  - Adjuntar documentos
  - El sistema calcula tiempo de respuesta automáticamente
- **Vista detallada:**
  - Información completa del docente
  - Historial completo del trámite
  - Documentos adjuntos
  - Tiempo de respuesta (SLA)

**2. Documentos (`/rrhh/documentos`)**
- Generar documentos para docentes:
  - Certificados
  - Constancias
  - Otros documentos oficiales
- Enviar a docentes para firma
- Gestionar documentos firmados

**3. Boletas de Pago (`/rrhh/boletas`)**
- Ver boletas generadas por contabilidad
- Entregar boletas a docentes:
  - Se marca como entregada
  - Se notifica al docente
- Ver estado de entrega
- Descargar PDF de boletas

**4. Docentes (`/rrhh/docentes`)**
- Buscar docentes
- Ver perfil completo
- Historial de trámites y documentos

---

### 4. **CONTABILIDAD** (Accounting)
**Ruta:** `/contabilidad/*`

#### Dashboard Principal
- Pagos pendientes de revisar
- Pagos aprobados listos para generar boleta
- Total a pagar del mes
- Estadísticas de pagos y descuentos

#### Funcionalidades Disponibles:

**1. Pagos (`/contabilidad/pagos`)**
- Ver todos los pagos generados automáticamente (mensual)
- Estados:
  - **PENDIENTE_REVISION:** Recién generado, necesita revisión
  - **APROBADO:** Revisado y aprobado, listo para generar boleta
  - **PAGADO:** Ya se generó la boleta y se pagó
  - **RECHAZADO:** Rechazado, necesita corrección

**2. Revisar y Aprobar Pagos**
- Ver detalle completo del pago:
  - Horas trabajadas
  - Monto base
  - Descuentos (tardanzas, ausencias)
  - Bonificaciones (puntualidad, asistencia completa)
  - Total a pagar
- Aprobar o rechazar pagos
- Agregar observaciones

**3. Ajustes Manuales**
- Agregar ajustes a pagos:
  - Tipo: AUMENTO o DESCUENTO
  - Monto
  - Motivo
  - Se registra quién hizo el ajuste y cuándo

**4. Cortes de Pago**
- Generar cortes mensuales o quincenales
- Seleccionar pagos a incluir
- Generar PDF del corte
- Enviar a RRHH para entrega a docentes

**5. Estadísticas y Reportes**
- Gráficos de:
  - Pagos por período
  - Total de descuentos
  - Total de bonificaciones
  - Promedio de horas trabajadas

---

### 5. **ADMINISTRACIÓN** (Administration)
**Ruta:** `/admin/*`

#### Dashboard Principal
- Usuarios activos
- Docentes activos
- Cursos activos
- Estadísticas generales del sistema

#### Funcionalidades Disponibles:

**1. Gestión de Usuarios (`/admin/usuarios`)**
- Crear usuarios
- Asignar roles
- Activar/desactivar usuarios
- Cambiar contraseñas

**2. Gestión de Docentes (`/admin/docentes`)**
- Crear perfiles de docentes
- Vincular con usuarios
- Editar información personal
- Activar/desactivar docentes

**3. Gestión de Carreras (`/admin/carreras`)**
- Crear y editar carreras
- Asignar coordinadores
- Configurar duración en ciclos

**4. Gestión de Períodos (`/admin/periodos`)**
- Crear períodos académicos
- Configurar fechas de inicio y fin
- Fechas de matrícula y exámenes
- Activar períodos

**5. Gestión de Aulas (`/admin/aulas`)**
- Crear y editar aulas
- Configurar tipo (Teoría, Laboratorio)
- Configurar capacidad

**6. Configuración del Sistema (`/admin/configuracion`)**
- Tolerancia en minutos (default: 5)
- Tarifa horaria base
- Descuentos por tardanza (por minuto)
- Bonificaciones
- **Historial de cambios:**
  - Ver todos los cambios realizados
  - Quién hizo el cambio
  - Cuándo
  - Valor anterior vs nuevo
  - Motivo del cambio

**7. Auditoría (`/admin/auditoria`)**
- Ver todos los registros de acciones del sistema
- Filtrar por:
  - Usuario
  - Fecha
  - Acción (CREAR, ACTUALIZAR, ELIMINAR)
  - Entidad afectada
- Ver detalles:
  - Qué cambió (antes/después)
  - IP del usuario
  - User Agent
  - Resultado (éxito/fallo)
- Exportar a PDF o Excel

---

## 🔄 Flujo Principal del Sistema

### Flujo de Asistencias y Pagos

```
1. ACADÉMICA asigna horarios a docentes
   ↓
2. DOCENTE ve sus horarios en el calendario
   ↓
3. DOCENTE marca entrada y salida según su horario
   ↓
4. Sistema calcula automáticamente:
   - Horas trabajadas
   - Minutos de retraso
   - Estado de asistencia
   ↓
5. Fin de mes: Sistema genera pagos automáticamente (PagoJob)
   - Calcula horas trabajadas del mes
   - Aplica descuentos por tardanzas y ausencias
   - Aplica bonificaciones por puntualidad y asistencia
   ↓
6. CONTABILIDAD revisa y aprueba pagos
   - Puede hacer ajustes manuales
   - Agrega observaciones
   ↓
7. CONTABILIDAD genera boletas de pago (PDF)
   ↓
8. RRHH recibe las boletas y las entrega a docentes
   ↓
9. DOCENTE recibe notificación y puede descargar su boleta
   ↓
10. DOCENTE firma electrónicamente la boleta (Ley 27269)
```

### Flujo de Trámites

```
1. DOCENTE crea solicitud de trámite
   - Selecciona tipo, prioridad
   - Agrega descripción y documentos
   ↓
2. Sistema notifica a RRHH (notificación en tiempo real)
   ↓
3. RRHH atiende el trámite
   - Cambia estado a EN_REVISION
   ↓
4. RRHH responde el trámite
   - Agrega respuesta
   - Adjunta documentos si es necesario
   - Cambia estado final (RESUELTO/RECHAZADO)
   ↓
5. Sistema calcula tiempo de respuesta (SLA)
   ↓
6. Sistema notifica al DOCENTE
   ↓
7. DOCENTE ve la respuesta en su panel
```

### Flujo de Permisos

```
1. DOCENTE solicita permiso
   - Fecha inicio y fin
   - Motivo
   ↓
2. Sistema notifica a ACADÉMICA
   ↓
3. ACADÉMICA revisa y aprueba/rechaza
   ↓
4. Si se aprueba:
   - ACADÉMICA puede reasignar las clases
   - Sistema busca docentes disponibles automáticamente
   - Se notifica al docente reasignado
   ↓
5. DOCENTE recibe notificación del resultado
```

---

## 📊 Lógica de Negocio

### Cálculo de Pagos

#### 1. Horas Trabajadas
```
Por cada asistencia:
- Si marcó ENTRADA y SALIDA:
  - Horas trabajadas = (Hora Salida - Hora Entrada) en horas
- Si solo marcó ENTRADA:
  - Horas trabajadas = 0 (se cuenta como ausencia parcial)
- Si no marcó nada:
  - Horas trabajadas = 0 (ausencia)
```

#### 2. Descuentos

**Por Tardanza:**
```
Si marcó entrada después de la hora asignada:
- Minutos de retraso = (Hora Marcada - Hora Asignada) en minutos
- Aplicar tolerancia (default: 5 minutos)
- Si retraso > tolerancia:
  - Descuento = (Minutos retraso - Tolerancia) × Tarifa minuto
```

**Por Ausencia:**
```
Si no marcó entrada:
- Descuento = Horas asignadas × Tarifa hora
```

#### 3. Bonificaciones

**Puntualidad Perfecta:**
```
Si en todo el mes:
- Todas las entradas fueron puntuales (dentro de la tolerancia)
- Bonificación = X% del monto base (configurable)
```

**Asistencia Completa:**
```
Si en todo el mes:
- No hubo ausencias
- Bonificación = Y% del monto base (configurable)
```

#### 4. Cálculo Final
```
Pago Base = Horas trabajadas × Tarifa hora
Total Descuentos = Descuentos por tardanzas + Descuentos por ausencias
Total Bonificaciones = Bonificación puntualidad + Bonificación asistencia
Ajustes Manuales = Suma de ajustes (positivos o negativos)

Total a Pagar = Pago Base - Total Descuentos + Total Bonificaciones + Ajustes Manuales
```

### Validación de Conflictos de Horario

#### Conflicto de Docente
```
Si un docente tiene:
- Dos o más asignaciones
- En el mismo día
- Con horarios que se solapan

→ Se detecta como conflicto
→ ACADÉMICA debe resolver antes de guardar
```

#### Conflicto de Aula
```
Si un aula tiene:
- Dos o más horarios asignados
- En el mismo día
- Con horarios que se solapan

→ Se detecta como conflicto
→ ACADÉMICA debe resolver antes de guardar
```

### Estado de Asistencias

```
AUSENTE: No marcó entrada (automático a las 23:59)
PRESENTE: Marcó entrada y salida correctamente
TARDE: Marcó entrada después de la hora asignada (pero dentro del día)
JUSTIFICADO: Tiene un permiso aprobado para esa fecha
```

### Estado de Pagos

```
PENDIENTE_REVISION: Generado automáticamente, esperando revisión de CONTABILIDAD
APROBADO: Revisado y aprobado, listo para generar boleta
PAGADO: Boleta generada y pagada
RECHAZADO: Rechazado por CONTABILIDAD, necesita corrección
```

### Estado de Trámites

```
NUEVO: Recién creado por docente, sin atender
EN_REVISION: RRHH lo está revisando
RESUELTO: RRHH respondió favorablemente
RECHAZADO: RRHH rechazó la solicitud
```

### Estado de Permisos

```
PENDIENTE: Esperando aprobación de ACADÉMICA
APROBADO: ACADÉMICA lo aprobó
RECHAZADO: ACADÉMICA lo rechazó
```

---

## 🤖 Procesos Automatizados

### 1. **PagoJob** (Generación Mensual de Pagos)
**Ejecución:** El día 1 de cada mes a las 00:00

**Proceso:**
1. Obtiene período activo
2. Obtiene todos los docentes activos
3. Para cada docente:
   - Obtiene asistencias del mes anterior
   - Calcula horas trabajadas
   - Calcula descuentos (tardanzas, ausencias)
   - Calcula bonificaciones (puntualidad, asistencia)
   - Genera registro de Pago con estado PENDIENTE_REVISION
4. Notifica a CONTABILIDAD

### 2. **AsistenciaJob** (Marcado Automático de Ausencias)
**Ejecución:** Todos los días a las 23:59

**Proceso:**
1. Para cada docente activo:
   - Obtiene horarios asignados para el día actual
   - Para cada horario:
     - Si no hay asistencia marcada:
       - Verifica si tiene permiso aprobado para esa fecha
       - Si tiene permiso: Marca como JUSTIFICADO
       - Si no tiene permiso: Marca como AUSENTE
2. Guarda todas las asistencias automáticas

### 3. **Notificaciones en Tiempo Real** (WebSockets)
**Cuándo se envía:**
- Nuevo trámite creado → Notifica a RRHH
- Trámite respondido → Notifica al docente
- Permiso aprobado/rechazado → Notifica al docente
- Nueva asignación → Notifica al docente
- Reasignación de clase → Notifica a ambos docentes
- Nuevo documento → Notifica al docente
- Nueva boleta → Notifica al docente

---

## 🔐 Seguridad y Autenticación

### Autenticación JWT
- Token expira en 24 horas
- Refresh token disponible
- Tokens almacenados en localStorage (frontend)

### Autorización por Roles
- Cada ruta protegida con `@PreAuthorize`
- Verificación de roles en backend
- Redirección automática si no tiene permisos

### Auditoría Automática
- Todas las acciones importantes se registran:
  - CREAR, ACTUALIZAR, ELIMINAR
  - Se guarda: usuario, fecha, IP, User Agent, cambios (antes/después)
  - Solo ADMINISTRACIÓN puede ver auditoría completa

---

## 📱 Notificaciones

### Tipos de Notificaciones
1. **HORARIO:** Cambios en horarios, asignaciones, reasignaciones
2. **TRAMITE:** Nuevos trámites, respuestas
3. **PAGO:** Nuevos pagos, boletas disponibles
4. **DOCUMENTO:** Nuevos documentos para firmar
5. **PERMISO:** Aprobación/rechazo de permisos

### Forma de Entrega
- **WebSocket:** Notificaciones en tiempo real en el navegador
- **Badge:** Contador de notificaciones no leídas
- **Lista:** Historial de notificaciones en el panel

---

## 📄 Generación de Documentos

### PDFs Generados
1. **Boletas de Pago:** Información completa del pago, descuentos, bonificaciones
2. **Cortes de Pago:** Lista de pagos de un período
3. **Historial de Asistencias:** Resumen mensual o por rango de fechas
4. **Auditoría:** Registro completo de acciones del sistema

### Firma Electrónica
- Implementa Ley 27269 de Perú
- Verificación de identidad mediante contraseña
- Almacenamiento de firma con timestamp
- Certificado digital (opcional)

---

## 🎯 Casos de Uso Principales

### Caso 1: Docente marca su asistencia
```
1. Docente accede a /docente/asistencias
2. Ve calendario con sus clases del día
3. Hace clic en "Marcar Entrada"
4. Sistema registra hora exacta
5. Calcula si llegó tarde
6. Botón cambia a "Marcar Salida"
7. Al finalizar clase, marca salida
8. Sistema calcula horas trabajadas
9. Muestra resumen completo
```

### Caso 2: Fin de mes - Pago automático
```
1. Sistema ejecuta PagoJob el día 1
2. Para cada docente:
   - Suma horas trabajadas del mes
   - Calcula descuentos por tardanzas
   - Aplica bonificaciones
   - Genera Pago con estado PENDIENTE_REVISION
3. Contabilidad ve notificación
4. Revisa cada pago
5. Aprueba o hace ajustes
6. Genera boleta PDF
7. RRHH entrega boleta al docente
```

### Caso 3: Docente solicita trámite
```
1. Docente va a /docente/tramites
2. Crea nueva solicitud
3. Completa tipo, prioridad, descripción
4. Adjunta documentos
5. Envía solicitud
6. Sistema notifica a RRHH en tiempo real
7. RRHH atiende el trámite
8. Responde con documentos adicionales
9. Sistema calcula tiempo de respuesta
10. Docente recibe notificación y ve respuesta
```

### Caso 4: Académica asigna horario
```
1. Académica va a /academica/asignaciones-horarios
2. Crea nuevo horario:
   - Selecciona curso
   - Día, hora inicio, hora fin
   - Aula (opcional)
3. Sistema valida conflictos:
   - ¿Hay otro horario del mismo docente a la misma hora?
   - ¿Hay otro horario en la misma aula a la misma hora?
4. Si hay conflicto: Muestra advertencia
5. Si no hay conflicto: Guarda horario
6. Notifica al docente asignado
```

---

## 🔧 Configuraciones del Sistema

### Configuraciones Disponibles
- **TOLERANCIA_MINUTOS:** Minutos de tolerancia antes de aplicar descuento (default: 5)
- **TARIFA_HORA_BASE:** Tarifa por hora de trabajo (configurable por docente o general)
- **DESCUENTO_TARDANZA_X_YMIN:** Descuento por cada X minutos de tardanza
- **BONIFICACION_PUNTUALIDAD:** Porcentaje de bonificación por puntualidad perfecta
- **BONIFICACION_ASISTENCIA:** Porcentaje de bonificación por asistencia completa

### Historial de Cambios
- Todos los cambios de configuración se registran
- Se guarda: valor anterior, valor nuevo, quién cambió, cuándo, motivo
- Solo ADMINISTRACIÓN puede ver y modificar configuraciones

---

## 📈 Estadísticas y Reportes

### Estadísticas por Rol

**Docente:**
- Horas trabajadas (día, semana, mes)
- Asistencias registradas
- Tardanzas acumuladas
- Pagos recibidos

**Académica:**
- Total de asignaciones
- Conflictos de horarios
- Permisos pendientes
- Cursos más asignados

**RRHH:**
- Trámites nuevos
- Tiempo promedio de respuesta
- Documentos pendientes
- Boletas por entregar

**Contabilidad:**
- Total a pagar
- Descuentos aplicados
- Bonificaciones otorgadas
- Pagos aprobados vs pendientes

**Administración:**
- Usuarios activos
- Docentes activos
- Acciones del sistema (auditoría)
- Uso del sistema

---

## 🚀 Mejoras Futuras Sugeridas

1. **Paginación:** Implementar en endpoints que cargan muchos datos
2. **Caché:** Para configuraciones y datos frecuentes
3. **Exportación Excel:** Para auditoría y reportes
4. **Dashboard Avanzado:** Gráficos interactivos con más detalle
5. **App Móvil:** Para que docentes marquen asistencia desde el celular
6. **Integración con Sistemas Externos:** Sincronización con sistemas contables externos

---

**Última actualización:** Diciembre 2024  
**Mantenido por:** Equipo de Desarrollo





