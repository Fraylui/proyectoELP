# 📋 Guía de Instalación y Configuración

## Requisitos Previos

### Software Necesario

1. **Java 17 o superior**
   - Descargar de: https://adoptium.net/
   - Verificar instalación: `java -version`

2. **PostgreSQL 14 o superior**
   - Descargar de: https://www.postgresql.org/download/
   - Verificar instalación: `psql --version`

3. **Node.js 18 o superior**
   - Descargar de: https://nodejs.org/
   - Verificar instalación: `node --version` y `npm --version`

4. **Maven 3.8+**
   - Descargar de: https://maven.apache.org/download.cgi
   - Verificar instalación: `mvn --version`

5. **Git** (opcional)
   - Descargar de: https://git-scm.com/downloads

## Paso 1: Configurar PostgreSQL

### 1.1 Instalar PostgreSQL

Seguir las instrucciones del instalador oficial según tu sistema operativo.

### 1.2 Crear Base de Datos

Abrir pgAdmin o psql y ejecutar:

```sql
CREATE DATABASE escuela_pontificia;
```

O desde la línea de comandos:

```bash
psql -U postgres -c "CREATE DATABASE escuela_pontificia;"
```

### 1.3 Verificar Conexión

```bash
psql -U postgres -d escuela_pontificia
```

Si pide contraseña, ingresar: `root`

### 1.4 Configurar Credenciales

Las credenciales por defecto están configuradas en `backend/src/main/resources/application.properties`:

```properties
spring.datasource.username=postgres
spring.datasource.password=root
spring.datasource.url=jdbc:postgresql://localhost:5432/escuela_pontificia
```

Si cambias las credenciales, actualiza este archivo.

## Paso 2: Configurar Backend (Spring Boot)

### 2.1 Navegar al directorio del backend

```bash
cd backend
```

### 2.2 Compilar el proyecto

```bash
mvn clean install
```

Este comando descargará todas las dependencias y compilará el proyecto.

### 2.3 Ejecutar la aplicación

```bash
mvn spring-boot:run
```

O si prefieres generar un JAR:

```bash
mvn clean package
java -jar target/sistema-gestion-academica-1.0.0.jar
```

### 2.4 Verificar que el backend está funcionando

Abrir en el navegador: http://localhost:8080/api/actuator/health

Deberías ver:
```json
{"status":"UP"}
```

## Paso 3: Configurar Frontend (Next.js)

### 3.1 Navegar al directorio del frontend

```bash
cd frontend
```

### 3.2 Instalar dependencias

```bash
npm install
```

Este proceso puede tardar varios minutos la primera vez.

### 3.3 Ejecutar en modo desarrollo

```bash
npm run dev
```

### 3.4 Verificar que el frontend está funcionando

Abrir en el navegador: http://localhost:3000

Deberías ver la página de login.

## Paso 4: Verificar Usuarios por Defecto

La aplicación crea automáticamente los siguientes usuarios al iniciar por primera vez:

| Email | Contraseña | Rol |
|-------|-----------|-----|
| ana.torres@pontificia.edu | 123456 | DOCENTE |
| carlos.vega@pontificia.edu | 123456 | ACADEMICA |
| luisa.mendez@pontificia.edu | 123456 | RRHH |
| jorge.luna@pontificia.edu | 123456 | CONTABILIDAD |
| sofia.ramos@pontificia.edu | 123456 | ADMINISTRACION |

## Paso 5: Acceder al Sistema

1. Abrir el navegador en: http://localhost:3000
2. Ingresar las credenciales de cualquiera de los usuarios anteriores
3. Serás redirigido automáticamente al dashboard correspondiente a tu rol

## Solución de Problemas

### Error: "No se puede conectar a PostgreSQL"

1. Verificar que PostgreSQL esté corriendo:
   ```bash
   # Windows
   services.msc
   
   # Linux/Mac
   sudo systemctl status postgresql
   ```

2. Verificar que la base de datos existe:
   ```sql
   \l
   ```

3. Verificar credenciales en `application.properties`

### Error: "Puerto 8080 ya en uso"

1. Cambiar el puerto en `backend/src/main/resources/application.properties`:
   ```properties
   server.port=8081
   ```

2. Actualizar el frontend en `frontend/next.config.js`:
   ```javascript
   destination: 'http://localhost:8081/api/:path*',
   ```

### Error: "Puerto 3000 ya en uso"

1. Next.js automáticamente intentará usar el puerto 3001
2. O especificar manualmente:
   ```bash
   npm run dev -- -p 3001
   ```

### Error: "Maven no encuentra dependencias"

1. Verificar conexión a internet
2. Limpiar cache de Maven:
   ```bash
   mvn clean
   rm -rf ~/.m2/repository
   mvn install
   ```

### Error: "npm install falla"

1. Limpiar cache de npm:
   ```bash
   npm cache clean --force
   ```

2. Eliminar `node_modules` y `package-lock.json`:
   ```bash
   rm -rf node_modules package-lock.json
   npm install
   ```

## Estructura de Directorios

```
trabajoELP/
├── backend/                 # Aplicación Spring Boot
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── edu/pontificia/gestacademica/
│   │   │   │       ├── config/        # Configuraciones
│   │   │   │       ├── controller/    # Controladores REST
│   │   │   │       ├── dto/           # Data Transfer Objects
│   │   │   │       ├── model/         # Entidades JPA
│   │   │   │       ├── repository/    # Repositorios JPA
│   │   │   │       ├── security/      # Configuración de seguridad
│   │   │   │       └── service/       # Lógica de negocio
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
├── frontend/                # Aplicación Next.js
│   ├── app/                 # Rutas y páginas
│   ├── components/          # Componentes React
│   ├── lib/                 # Utilidades y configuraciones
│   ├── types/               # Tipos TypeScript
│   └── package.json
├── database/                # Scripts SQL
│   └── init.sql
├── README.md
└── INSTALLATION.md
```

## Próximos Pasos

Después de la instalación:

1. ✅ Verificar que todos los servicios estén corriendo
2. ✅ Probar el login con diferentes roles
3. ✅ Revisar los logs del backend para confirmar que no hay errores
4. ✅ Explorar las diferentes funcionalidades según tu rol

## Notas Importantes

- La base de datos se crea automáticamente con las tablas necesarias al iniciar la aplicación
- Los usuarios por defecto se crean automáticamente en el primer inicio
- Las configuraciones del sistema se inicializan automáticamente
- Los archivos subidos se guardan en el directorio `uploads/` del backend

## Soporte

Para más información, revisar:
- README.md para documentación general
- Los comentarios en el código para detalles específicos
- Los logs de la aplicación en la consola












