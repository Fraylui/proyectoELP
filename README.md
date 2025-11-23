# Sistema de Gestión Académica - Frontend

Frontend del Sistema de Gestión Académica desarrollado con Next.js 14, React 18, TypeScript y Tailwind CSS.

## 🚀 Características

- **Autenticación JWT**: Sistema de autenticación con tokens de acceso y refresh
- **Roles y Permisos**: Control de acceso basado en roles (Admin, Docente, Académica, RRHH, Contabilidad)
- **Dashboard por Rol**: Dashboards personalizados según el rol del usuario
- **Gestión Completa**: Módulos para usuarios, docentes, cursos, carreras, periodos, aulas, ciclos
- **Asistencias**: Registro y validación de asistencias
- **Permisos y Trámites**: Gestión de solicitudes de permisos y trámites
- **Pagos**: Gestión de pagos y boletas
- **Documentos**: Gestión de documentos y respaldos
- **Auditoría**: Registro de actividades del sistema
- **Configuración**: Gestión de configuraciones del sistema

## 📋 Requisitos Previos

- Node.js 18+ 
- npm o yarn
- Backend del sistema corriendo en `http://localhost:8080`

## 🛠️ Instalación

1. Instalar dependencias:
```bash
npm install
```

2. Configurar variables de entorno:
Crear archivo `.env.local`:
```
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

3. Ejecutar en desarrollo:
```bash
npm run dev
```

4. Abrir en el navegador:
```
http://localhost:3000
```

## 📦 Scripts Disponibles

- `npm run dev`: Inicia el servidor de desarrollo
- `npm run build`: Construye la aplicación para producción
- `npm run start`: Inicia el servidor de producción
- `npm run lint`: Ejecuta el linter

## 🏗️ Estructura del Proyecto

```
frontend/
├── app/                    # Páginas y rutas (App Router)
│   ├── admin/             # Módulos de administración
│   ├── docente/            # Módulos de docente
│   ├── academica/          # Módulos académicos
│   ├── rrhh/               # Módulos de RRHH
│   ├── contabilidad/       # Módulos de contabilidad
│   ├── login/              # Página de login
│   └── layout.tsx          # Layout principal
├── components/             # Componentes reutilizables
│   ├── ui/                # Componentes UI básicos
│   └── layout/            # Componentes de layout
├── contexts/               # Contextos de React
│   └── AuthContext.tsx     # Contexto de autenticación
├── hooks/                  # Hooks personalizados
├── lib/                    # Utilidades y servicios
│   ├── api/               # Servicios de API
│   └── utils/             # Utilidades
└── types/                  # Tipos TypeScript
```

## 🔐 Autenticación

El sistema utiliza JWT (JSON Web Tokens) para la autenticación:

- **Access Token**: Almacenado en `sessionStorage`, se envía en cada petición
- **Refresh Token**: Se usa para renovar el access token cuando expira
- **Roles**: Cada usuario tiene uno o más roles que determinan su acceso

### Roles Disponibles

- `ADMINISTRACION`: Acceso completo al sistema
- `DOCENTE`: Acceso a módulos de docente
- `ACADEMICA`: Acceso a módulos académicos
- `RRHH`: Acceso a módulos de recursos humanos
- `CONTABILIDAD`: Acceso a módulos de contabilidad

## 🎨 Componentes UI

### Componentes Básicos
- `Button`: Botón con variantes y estados
- `Input`: Campo de entrada con validación
- `Card`: Contenedor de contenido
- `Badge`: Indicador de estado
- `Modal`: Diálogo modal
- `Table`: Tabla de datos
- `Select`: Selector dropdown
- `Pagination`: Paginación
- `ConfirmDialog`: Diálogo de confirmación

### Componentes de Layout
- `Layout`: Layout principal con header y sidebar
- `Header`: Encabezado con menú de usuario
- `Sidebar`: Barra lateral de navegación
- `ErrorBoundary`: Manejo de errores de React

## 📡 Servicios API

Los servicios API están organizados por módulo:

- `adminService`: Servicios de administración
- `docenteService`: Servicios de docente
- `academicaService`: Servicios académicos
- `rrhhService`: Servicios de RRHH
- `contabilidadService`: Servicios de contabilidad

Todos los servicios utilizan `axiosInstance` que incluye:
- Interceptores para agregar tokens JWT
- Manejo automático de refresh tokens
- Manejo de errores de red

## 🧪 Validaciones

El sistema incluye validaciones robustas:

- **Email**: Formato válido
- **DNI**: 8 dígitos
- **Contraseña**: Mínimo 6 caracteres
- **Campos requeridos**: Validación de no vacío
- **Fechas**: Validación de formato y rangos

Utilidades de validación en `lib/utils/validators.ts`

## 🐛 Manejo de Errores

El sistema incluye manejo de errores mejorado:

- Extracción robusta de mensajes de error
- Mensajes según código HTTP
- Manejo de errores de red
- ErrorBoundary para errores de React

Utilidades de manejo de errores en `lib/utils/errorHandler.ts`

## 🚀 Optimizaciones

- Componentes memoizados con `React.memo`
- Funciones optimizadas con `useCallback`
- Hooks personalizados para optimización
- Configuración optimizada de Axios

## 📝 Notas de Desarrollo

- El proyecto utiliza Next.js 14 con App Router
- TypeScript para type safety
- Tailwind CSS para estilos
- `date-fns` para manejo de fechas
- `recharts` para gráficos
- `react-toastify` para notificaciones

## 🔒 Seguridad

- Tokens almacenados en `sessionStorage` (se limpian al cerrar sesión)
- Validación de roles en cada página
- Interceptores de Axios para manejo de autenticación
- Validación de datos antes de enviar al servidor

## 📄 Licencia

Este proyecto es privado y de uso interno.

## 👥 Desarrollo

Desarrollado como parte del Sistema de Gestión Académica de la Escuela Pontificia.
