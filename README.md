# 🎓 Sistema de Gestión Académica - Escuela Pontificia

Sistema integral para la gestión académica de la Escuela Pontificia que incluye gestión de docentes, horarios, asistencias, documentos, pagos, trámites y más.

## 🏗️ Arquitectura

- **Backend**: Spring Boot 3.2.0 + Java 17
- **Frontend**: Next.js 14 + TypeScript
- **Base de Datos**: PostgreSQL
- **Autenticación**: JWT
- **Notificaciones**: WebSockets (STOMP)

## 📋 Requisitos Previos

- Java 17 o superior
- Node.js 18 o superior
- PostgreSQL 14 o superior
- Maven 3.8+
- npm o yarn

## 🗄️ Configuración de Base de Datos

1. Crear base de datos en PostgreSQL:
```sql
CREATE DATABASE escuela_pontificia;
```

2. Configurar usuario y contraseña:
- Usuario: `postgres`
- Contraseña: `root`

3. La aplicación Spring Boot creará automáticamente las tablas al iniciar.

## 🚀 Instalación y Ejecución

### Backend (Spring Boot)

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

El backend estará disponible en `http://localhost:8080`

### Frontend (Next.js)

```bash
cd frontend
npm install
npm run dev
```

El frontend estará disponible en `http://localhost:3000`

## 👥 Usuarios por Defecto

Todos los usuarios tienen la contraseña: `123456`

| Rol | Email |
|-----|-------|
| Docente | ana.torres@pontificia.edu |
| Área Académica | carlos.vega@pontificia.edu |
| Recursos Humanos | luisa.mendez@pontificia.edu |
| Contabilidad y Finanzas | jorge.luna@pontificia.edu |
| Administración General | sofia.ramos@pontificia.edu |

## 📚 Estructura del Proyecto

```
trabajoELP/
├── backend/          # Spring Boot application
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   └── pom.xml
├── frontend/         # Next.js application
│   ├── app/
│   ├── components/
│   ├── lib/
│   └── package.json
└── README.md
```

## 🔐 Seguridad

- Autenticación JWT con tokens de acceso (1 hora) y refresh (7 días)
- Contraseñas hasheadas con BCrypt
- Control de acceso basado en roles (RBAC)
- Auditoría completa de todas las acciones

## 📝 Características Principales

- ✅ Gestión de docentes y cursos
- ✅ Registro de asistencias con cálculo automático de descuentos
- ✅ Gestión de horarios y asignaciones
- ✅ Envío y firma digital de documentos con validación SHA-256
- ✅ Gestión de trámites con SLA
- ✅ Liquidación automática de pagos
- ✅ Sistema de permisos y reasignaciones
- ✅ Notificaciones en tiempo real vía WebSockets
- ✅ Reportes y estadísticas
- ✅ Auditoría completa del sistema












