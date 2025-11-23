# 🚀 Inicio Rápido

## Instalación en 5 Pasos

### 1. Crear Base de Datos PostgreSQL

```sql
CREATE DATABASE escuela_pontificia;
```

Credenciales por defecto:
- Usuario: `postgres`
- Contraseña: `root`
- Base de datos: `escuela_pontificia`

### 2. Iniciar Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

El backend estará en: http://localhost:8080

### 3. Iniciar Frontend

```bash
cd frontend
npm install
npm run dev
```

El frontend estará en: http://localhost:3000

### 4. Iniciar Sesión

Usar cualquiera de estos usuarios (todos con contraseña `123456`):

| Email | Rol |
|-------|-----|
| ana.torres@pontificia.edu | DOCENTE |
| carlos.vega@pontificia.edu | ACADEMICA |
| luisa.mendez@pontificia.edu | RRHH |
| jorge.luna@pontificia.edu | CONTABILIDAD |
| sofia.ramos@pontificia.edu | ADMINISTRACION |

### 5. ¡Listo!

Serás redirigido automáticamente al dashboard correspondiente a tu rol.

## Verificar Instalación

### Backend
```bash
curl http://localhost:8080/api/actuator/health
```

Respuesta esperada: `{"status":"UP"}`

### Frontend
Abrir: http://localhost:3000

Deberías ver la página de login.

## Troubleshooting Rápido

### PostgreSQL no conecta
```bash
# Verificar que PostgreSQL esté corriendo
# Windows: services.msc
# Linux/Mac: sudo systemctl status postgresql
```

### Puerto ocupado
- Backend: Cambiar `server.port` en `application.properties`
- Frontend: Automáticamente usa puerto siguiente (3001, 3002, etc.)

### Errores de compilación
```bash
# Backend
cd backend
mvn clean install -U

# Frontend
cd frontend
rm -rf node_modules package-lock.json
npm install
```

## Estructura del Proyecto

```
trabajoELP/
├── backend/          # Spring Boot (Java 17)
├── frontend/         # Next.js 14 (TypeScript)
├── database/         # Scripts SQL
└── README.md         # Documentación completa
```

## Próximos Pasos

1. ✅ Verificar que todo funciona
2. 📖 Leer `README.md` para documentación completa
3. 📖 Leer `INSTALLATION.md` para guía detallada
4. 🎯 Explorar funcionalidades según tu rol

## Notas Importantes

- La base de datos se crea automáticamente con las tablas
- Los usuarios por defecto se crean en el primer inicio
- Las configuraciones del sistema se inicializan automáticamente
- Los archivos subidos se guardan en `backend/uploads/`

## Soporte

Para más información:
- Ver `README.md` - Documentación general
- Ver `INSTALLATION.md` - Guía de instalación detallada
- Revisar logs en la consola para errores específicos












