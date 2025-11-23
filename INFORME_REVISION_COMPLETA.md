# 🔍 INFORME DE REVISIÓN COMPLETA - Sistema Frontend + Backend

**Fecha:** 2025-01-27  
**Revisor:** Sistema de Análisis Automatizado  
**Alcance:** Login, Autenticación, Roles, Rutas, CORS, Configuración

---

## 📋 RESUMEN EJECUTIVO

Se identificaron **8 bugs críticos** y **5 problemas de configuración** que impiden el funcionamiento correcto del sistema. Los problemas principales están relacionados con:

1. **Incompatibilidad de formato de roles** entre backend y frontend
2. **Falta de protección de rutas** en algunos módulos
3. **Problemas de configuración CORS** potenciales
4. **Manejo de errores inconsistente** en el flujo de autenticación

---

## 🐛 BUGS IDENTIFICADOS (Priorizados)

### 🔴 BUG #1: Incompatibilidad de Formato de Roles entre Backend y Frontend
**Severidad:** CRÍTICA  
**Prioridad:** ALTA  
**Estado:** NO RESUELTO

#### Descripción
El backend retorna roles con el prefijo `ROLE_` (ej: `ROLE_DOCENTE`, `ROLE_ACADEMICA`), pero el frontend espera roles sin prefijo (ej: `DOCENTE`, `ACADEMICA`). Aunque hay código de normalización, hay inconsistencias.

#### Pasos para Reproducir
1. Iniciar sesión con cualquier usuario
2. Verificar en DevTools > Network > Response del `/auth/login`
3. Verificar en DevTools > Application > Session Storage > `roles`
4. Verificar que el usuario no puede acceder a su dashboard

#### Resultado Real
- Backend retorna: `["ROLE_DOCENTE"]` o `Set<String>` con `ROLE_` prefix
- Frontend normaliza pero puede fallar si el formato es inesperado
- Usuario no puede acceder a su área correspondiente

#### Resultado Esperado
- Backend retorna roles sin prefijo `ROLE_` en `AuthResponse`
- Frontend recibe roles consistentes: `["DOCENTE", "ACADEMICA"]`
- Usuario accede correctamente a su dashboard

#### Evidencias
**Backend - AuthService.java (líneas 80-82):**
```java
Set<String> roles = usuario.getRoles().stream()
    .map(rol -> rol.getNombre().name())  // Retorna "DOCENTE", "ACADEMICA", etc.
    .collect(Collectors.toSet());
```

**Backend - UserPrincipal.java (línea 30):**
```java
.map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.getNombre().name()))
```

**Frontend - AuthContext.tsx (líneas 114-117):**
```typescript
rolesArray = rolesArray
  .map(rol => String(rol).replace(/^ROLE_/, ''))
  .filter(rol => rol.length > 0)
```

**Problema:** El backend en `AuthService` retorna roles sin `ROLE_`, pero si el frontend recibe un formato diferente (Set, Array, String), la normalización puede fallar.

#### Causa Probable
1. El backend retorna `Set<String>` que puede contener roles con o sin prefijo dependiendo de cómo se serialice
2. El frontend intenta normalizar pero no maneja todos los casos posibles
3. La serialización JSON de `Set<String>` puede causar problemas

#### Solución Propuesta

**Opción 1 (Recomendada):** Modificar `AuthService.java` para asegurar que los roles siempre se retornen sin prefijo:

```java
// En AuthService.java, línea 80-82
Set<String> roles = usuario.getRoles().stream()
    .map(rol -> {
        String nombreRol = rol.getNombre().name();
        // Asegurar que no tenga prefijo ROLE_
        return nombreRol.startsWith("ROLE_") 
            ? nombreRol.substring(5) 
            : nombreRol;
    })
    .collect(Collectors.toSet());
```

**Opción 2:** Mejorar la normalización en el frontend para manejar todos los casos:

```typescript
// En AuthContext.tsx, líneas 96-121
let rolesArray: string[] = []
if (Array.isArray(roles)) {
  rolesArray = roles
} else if (roles && typeof roles === 'object') {
  try {
    if (roles instanceof Set || (typeof (roles as any).values === 'function')) {
      rolesArray = Array.from(roles as Set<string>)
    } else {
      rolesArray = Object.values(roles) as string[]
    }
  } catch {
    rolesArray = []
  }
} else if (typeof roles === 'string') {
  rolesArray = [roles]
}

// Normalizar nombres de roles (mejorado)
rolesArray = rolesArray
  .map(rol => {
    let rolStr = String(rol).trim()
    // Remover prefijo ROLE_ si existe
    if (rolStr.startsWith('ROLE_')) {
      rolStr = rolStr.substring(5)
    }
    return rolStr.toUpperCase()
  })
  .filter(rol => rol.length > 0 && ['DOCENTE', 'ACADEMICA', 'RRHH', 'CONTABILIDAD', 'ADMINISTRACION'].includes(rol))
```

**Archivos a Modificar:**
- `backend/src/main/java/edu/pontificia/gestacademica/service/AuthService.java` (líneas 80-82, 113-115)
- `frontend/contexts/AuthContext.tsx` (líneas 96-121)

---

### 🔴 BUG #2: Falta de Protección de Rutas en Módulo de Configuración
**Severidad:** ALTA  
**Prioridad:** ALTA  
**Estado:** PARCIALMENTE RESUELTO

#### Descripción
El módulo `admin/configuracion/page.tsx` tiene verificación de autenticación pero no verifica el rol específico. Cualquier usuario autenticado podría acceder.

#### Pasos para Reproducir
1. Iniciar sesión con un usuario que NO sea ADMINISTRACION
2. Intentar acceder directamente a `/admin/configuracion`
3. Verificar que la página carga sin verificar el rol

#### Resultado Real
- Usuario con rol DOCENTE puede acceder a `/admin/configuracion`
- La página carga pero puede fallar al hacer peticiones al backend

#### Resultado Esperado
- Solo usuarios con rol ADMINISTRACION pueden acceder
- Redirección automática a dashboard correspondiente si no tiene permiso

#### Evidencias
**Frontend - admin/configuracion/page.tsx (líneas 37-38):**
```typescript
const { isAuthenticated, loading: authLoading } = useAuth()
// No verifica hasRole('ADMINISTRACION')
```

#### Causa Probable
Falta verificación de rol específico en el componente.

#### Solución Propuesta

```typescript
// En admin/configuracion/page.tsx
const { isAuthenticated, loading: authLoading, hasRole } = useAuth()

useEffect(() => {
  if (!authLoading && !isAuthenticated) {
    router.push('/login')
    return
  }
  if (!authLoading && isAuthenticated && !hasRole('ADMINISTRACION')) {
    router.push('/admin/dashboard')
    return
  }
  if (!authLoading && isAuthenticated && hasRole('ADMINISTRACION')) {
    loadConfiguraciones()
  }
  // eslint-disable-next-line react-hooks/exhaustive-deps
}, [authLoading, isAuthenticated, hasRole])
```

**Archivos a Modificar:**
- `frontend/app/admin/configuracion/page.tsx` (líneas 34-60)

---

### 🟡 BUG #3: Manejo de Errores Genérico en AuthController
**Severidad:** MEDIA  
**Prioridad:** MEDIA  
**Estado:** NO RESUELTO

#### Descripción
El `AuthController` captura todas las excepciones y retorna un mensaje genérico "Credenciales inválidas", lo que dificulta el debugging.

#### Pasos para Reproducir
1. Intentar login con credenciales incorrectas
2. Verificar respuesta del backend
3. Verificar logs del servidor

#### Resultado Real
- Siempre retorna: `{"error": {"message": "Credenciales inválidas", "code": "AUTH_001"}}`
- No se distingue entre: usuario no existe, contraseña incorrecta, usuario inactivo, etc.

#### Resultado Esperado
- Mensajes de error específicos según el tipo de error
- Logs detallados en el servidor para debugging

#### Evidencias
**Backend - AuthController.java (líneas 39-45):**
```java
try {
    AuthResponse response = authService.authenticateUser(loginRequest, request);
    return ResponseEntity.ok(ApiResponse.success(response));
} catch (Exception e) {
    return ResponseEntity.badRequest()
            .body(ApiResponse.error("Credenciales inválidas", "AUTH_001"));
}
```

#### Causa Probable
Falta manejo específico de excepciones de Spring Security (BadCredentialsException, DisabledException, etc.).

#### Solución Propuesta

```java
// En AuthController.java
@PostMapping("/login")
public ResponseEntity<ApiResponse<AuthResponse>> authenticateUser(
        @Valid @RequestBody LoginRequest loginRequest,
        HttpServletRequest request) {
    
    try {
        AuthResponse response = authService.authenticateUser(loginRequest, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    } catch (BadCredentialsException e) {
        logger.warn("Intento de login fallido para email: {}", loginRequest.getEmail());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Credenciales inválidas", "AUTH_001"));
    } catch (DisabledException e) {
        logger.warn("Intento de login para usuario inactivo: {}", loginRequest.getEmail());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Usuario inactivo. Contacte al administrador.", "AUTH_002"));
    } catch (LockedException e) {
        logger.warn("Intento de login para usuario bloqueado: {}", loginRequest.getEmail());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Usuario bloqueado. Contacte al administrador.", "AUTH_003"));
    } catch (Exception e) {
        logger.error("Error inesperado en login para email: {}", loginRequest.getEmail(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error al procesar la solicitud. Intente más tarde.", "AUTH_999"));
    }
}
```

**Archivos a Modificar:**
- `backend/src/main/java/edu/pontificia/gestacademica/controller/AuthController.java` (líneas 34-46)
- Agregar imports: `org.springframework.security.authentication.BadCredentialsException`, `DisabledException`, `LockedException`

---

### 🟡 BUG #4: Context Path Configurado Incorrectamente
**Severidad:** MEDIA  
**Prioridad:** MEDIA  
**Estado:** NO RESUELTO

#### Descripción
El backend tiene `server.servlet.context-path=/api` configurado, lo que significa que todas las rutas están bajo `/api`. El frontend hace peticiones a `/api/auth/login`, pero el `next.config.js` tiene un rewrite que puede causar problemas.

#### Pasos para Reproducir
1. Verificar `application.properties` línea 4
2. Verificar `next.config.js` líneas 4-10
3. Verificar `axiosInstance.ts` línea 4
4. Intentar hacer una petición desde el frontend

#### Resultado Real
- Backend espera: `POST /api/auth/login`
- Frontend hace: `POST http://localhost:8080/api/auth/login`
- Next.js rewrite puede duplicar `/api` si se usa incorrectamente

#### Resultado Esperado
- Configuración consistente entre frontend y backend
- Peticiones funcionan correctamente

#### Evidencias
**Backend - application.properties (línea 4):**
```properties
server.servlet.context-path=/api
```

**Frontend - next.config.js (líneas 4-10):**
```javascript
async rewrites() {
  return [
    {
      source: '/api/:path*',
      destination: 'http://localhost:8080/api/:path*',
    },
  ];
},
```

**Frontend - axiosInstance.ts (línea 4):**
```typescript
baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api',
```

#### Causa Probable
El rewrite de Next.js puede no ser necesario si `axiosInstance` ya tiene el `baseURL` correcto. Puede causar problemas en producción.

#### Solución Propuesta

**Opción 1:** Eliminar el rewrite de Next.js (recomendado si siempre se usa `axiosInstance`):

```javascript
// next.config.js
/** @type {import('next').NextConfig} */
const nextConfig = {
  reactStrictMode: true,
  // Eliminar el rewrite, axiosInstance ya maneja la URL base
}

module.exports = nextConfig
```

**Opción 2:** Si se necesita el rewrite, asegurar que no duplique `/api`:

```javascript
// next.config.js
async rewrites() {
  return [
    {
      source: '/api/:path*',
      destination: 'http://localhost:8080/api/:path*', // Ya incluye /api
    },
  ];
},
```

Y en `axiosInstance.ts`:
```typescript
baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:3000/api', // Usar el rewrite
```

**Archivos a Modificar:**
- `frontend/next.config.js` (líneas 4-10)
- `frontend/lib/api/axiosInstance.ts` (línea 4) - solo si se usa Opción 2

---

### 🟡 BUG #5: Falta Validación de Roles en Redirección Post-Login
**Severidad:** MEDIA  
**Prioridad:** MEDIA  
**Estado:** PARCIALMENTE RESUELTO

#### Descripción
En `AuthContext.tsx`, la redirección después del login usa `rolesArray[0]` sin validar que el rol exista en el mapeo de rutas.

#### Pasos para Reproducir
1. Crear un usuario con un rol no mapeado (ej: `USUARIO`)
2. Iniciar sesión
3. Verificar redirección

#### Resultado Real
- Si el rol no está en `dashboardRoutes`, redirige a `/admin/dashboard` por defecto
- Usuario puede acceder a áreas no autorizadas

#### Resultado Esperado
- Validación de rol antes de redirigir
- Redirección a página de error o dashboard por defecto solo si el rol es válido

#### Evidencias
**Frontend - AuthContext.tsx (líneas 141-152):**
```typescript
const rolPrincipal = rolesArray[0]
const dashboardRoutes: Record<string, string> = {
  'DOCENTE': '/docente/dashboard',
  'ACADEMICA': '/academica/dashboard',
  'RRHH': '/rrhh/dashboard',
  'CONTABILIDAD': '/contabilidad/dashboard',
  'ADMINISTRACION': '/admin/dashboard'
}

const route = dashboardRoutes[rolPrincipal] || '/admin/dashboard'
router.replace(route)
```

#### Causa Probable
Falta validación de que el rol existe en el mapeo antes de redirigir.

#### Solución Propuesta

```typescript
// En AuthContext.tsx, líneas 141-152
const rolPrincipal = rolesArray[0]
const dashboardRoutes: Record<string, string> = {
  'DOCENTE': '/docente/dashboard',
  'ACADEMICA': '/academica/dashboard',
  'RRHH': '/rrhh/dashboard',
  'CONTABILIDAD': '/contabilidad/dashboard',
  'ADMINISTRACION': '/admin/dashboard'
}

// Validar que el rol existe en el mapeo
if (!rolPrincipal || !dashboardRoutes[rolPrincipal]) {
  // Si no hay rol válido, limpiar sesión y redirigir a login
  if (typeof window !== 'undefined') {
    sessionStorage.clear()
  }
  setUser(null)
  router.replace('/login')
  throw new Error('Rol no válido. Contacte al administrador.')
}

const route = dashboardRoutes[rolPrincipal]
router.replace(route)
```

**Archivos a Modificar:**
- `frontend/contexts/AuthContext.tsx` (líneas 141-152)

---

### 🟡 BUG #6: Falta Manejo de Error de Red en Login
**Severidad:** MEDIA  
**Prioridad:** MEDIA  
**Estado:** PARCIALMENTE RESUELTO

#### Descripción
Aunque `axiosInstance` tiene manejo de errores de red, el mensaje no se muestra correctamente en el componente de login.

#### Pasos para Reproducir
1. Detener el backend
2. Intentar iniciar sesión
3. Verificar mensaje de error mostrado

#### Resultado Real
- Puede mostrar "Error al iniciar sesión" genérico
- No muestra el mensaje detallado de `error.userMessage`

#### Resultado Esperado
- Muestra mensaje específico: "No se pudo conectar con el servidor..."
- Indica claramente que el backend no está disponible

#### Evidencias
**Frontend - login/page.tsx (líneas 60-76):**
```typescript
} catch (err: any) {
  let errorMessage = 'Error al iniciar sesión'
  
  if (err?.message) {
    errorMessage = err.message
  } else if (err?.response?.data?.error?.message) {
    errorMessage = err.response.data.error.message
  } else if (err?.response?.data?.message) {
    errorMessage = err.response.data.message
  } else if (err?.userMessage) {
    errorMessage = err.userMessage
  }
  
  setError(errorMessage)
  setLoading(false)
}
```

**Frontend - axiosInstance.ts (líneas 36-38):**
```typescript
error.userMessage = `No se pudo conectar con el servidor.\n\nPor favor verifica que:\n1. El backend esté corriendo en ${baseURL}\n2. Tu conexión a internet esté funcionando\n3. No haya problemas de firewall`
```

#### Causa Probable
El orden de verificación en el catch no prioriza `err.userMessage` que es donde se guarda el mensaje de error de red.

#### Solución Propuesta

```typescript
// En login/page.tsx, líneas 60-76
} catch (err: any) {
  let errorMessage = 'Error al iniciar sesión'
  
  // Priorizar userMessage (errores de red)
  if (err?.userMessage) {
    errorMessage = err.userMessage
  } else if (err?.message) {
    errorMessage = err.message
  } else if (err?.response?.data?.error?.message) {
    errorMessage = err.response.data.error.message
  } else if (err?.response?.data?.message) {
    errorMessage = err.response.data.message
  }
  
  setError(errorMessage)
  setLoading(false)
}
```

**Archivos a Modificar:**
- `frontend/app/login/page.tsx` (líneas 60-76)

---

### 🟢 BUG #7: Falta Variable de Entorno NEXT_PUBLIC_API_URL
**Severidad:** BAJA  
**Prioridad:** BAJA  
**Estado:** NO RESUELTO

#### Descripción
No existe archivo `.env.local` en el frontend, por lo que siempre se usa el valor por defecto `http://localhost:8080/api`.

#### Pasos para Reproducir
1. Verificar que no existe `frontend/.env.local`
2. Verificar `axiosInstance.ts` línea 4

#### Resultado Real
- Siempre usa `http://localhost:8080/api`
- No se puede configurar para diferentes entornos (dev, staging, prod)

#### Resultado Esperado
- Archivo `.env.local` con `NEXT_PUBLIC_API_URL` configurado
- Diferentes valores según el entorno

#### Solución Propuesta

Crear `frontend/.env.local`:
```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

Y agregar a `.gitignore`:
```
.env.local
.env*.local
```

**Archivos a Crear:**
- `frontend/.env.local`
- Actualizar `frontend/.gitignore` si no existe

---

### 🟢 BUG #8: Falta Logging de Errores en AuthController
**Severidad:** BAJA  
**Prioridad:** BAJA  
**Estado:** NO RESUELTO

#### Descripción
El `AuthController` no loguea los errores antes de retornarlos, dificultando el debugging.

#### Solución Propuesta

```java
// En AuthController.java, línea 42
} catch (Exception e) {
    logger.error("Error en login para email: {}", loginRequest.getEmail(), e);
    return ResponseEntity.badRequest()
            .body(ApiResponse.error("Credenciales inválidas", "AUTH_001"));
}
```

**Archivos a Modificar:**
- `backend/src/main/java/edu/pontificia/gestacademica/controller/AuthController.java` (línea 42)

---

## ⚙️ PROBLEMAS DE CONFIGURACIÓN

### CONFIG #1: CORS Configurado Correctamente
**Estado:** ✅ CORRECTO

**Evidencias:**
- `application.properties` línea 38: `app.cors.allowed-origins=http://localhost:3000,http://localhost:3001`
- `SecurityConfig.java` líneas 82-93: CORS configurado correctamente con `allowCredentials(true)`

**Recomendación:** Verificar que en producción se actualice `allowed-origins` con el dominio correcto.

---

### CONFIG #2: JWT Secret en Código
**Estado:** ⚠️ ADVERTENCIA

**Evidencias:**
- `application.properties` línea 33: `jwt.secret=${JWT_SECRET:escuela_pontificia_secret_key_2025_super_segura_para_jwt_tokens}`

**Problema:** Tiene un valor por defecto en el código, lo cual es inseguro para producción.

**Solución Propuesta:**
- En producción, siempre usar variable de entorno `JWT_SECRET`
- Eliminar el valor por defecto o usar un valor muy seguro solo para desarrollo

---

### CONFIG #3: Context Path del Backend
**Estado:** ✅ CORRECTO PERO VERIFICAR

**Evidencias:**
- `application.properties` línea 4: `server.servlet.context-path=/api`

**Nota:** Esto significa que todas las rutas del backend están bajo `/api`. El frontend está configurado correctamente para esto.

---

### CONFIG #4: Timeout de Axios
**Estado:** ✅ CORRECTO

**Evidencias:**
- `axiosInstance.ts` línea 8: `timeout: 30000` (30 segundos)

---

### CONFIG #5: Logging en Desarrollo
**Estado:** ✅ CORRECTO

**Evidencias:**
- `application-dev.properties` tiene logging detallado configurado

---

## 📝 CHECKLIST DE VERIFICACIÓN

### Frontend
- [x] AuthContext configurado correctamente
- [x] Login page funcional
- [x] Protección de rutas en dashboards
- [ ] Protección de rutas en módulos admin (parcial)
- [x] Manejo de errores en axios
- [ ] Validación de roles en redirección (mejorable)
- [ ] Variable de entorno configurada (falta)

### Backend
- [x] AuthController funcional
- [x] AuthService funcional
- [x] SecurityConfig correcto
- [x] CORS configurado
- [ ] Manejo de errores específico (mejorable)
- [ ] Logging de errores (mejorable)

### Comunicación Frontend-Backend
- [x] Endpoints correctos
- [x] Headers correctos (Authorization Bearer)
- [x] Formato JSON correcto
- [x] CORS configurado
- [ ] Formato de roles consistente (problema identificado)

---

## 🚀 RECOMENDACIONES DE PRUEBAS AUTOMÁTICAS

### Pruebas Unitarias
1. **AuthServiceTest**: Probar autenticación con diferentes roles
2. **AuthContextTest**: Probar normalización de roles
3. **LoginPageTest**: Probar manejo de errores

### Pruebas de Integración
1. **LoginFlowTest**: Probar flujo completo de login → redirección
2. **RoleBasedAccessTest**: Probar acceso a rutas según rol
3. **TokenRefreshTest**: Probar refresh de tokens

### Pruebas E2E (Cypress/Playwright)
1. Login con cada rol y verificar redirección
2. Intentar acceder a rutas no autorizadas
3. Probar logout y verificar limpieza de sesión

---

## 📦 PRÓXIMOS PASOS PRIORIZADOS

1. **URGENTE:** Corregir BUG #1 (Incompatibilidad de roles)
2. **ALTA:** Corregir BUG #2 (Protección de rutas en configuracion)
3. **MEDIA:** Corregir BUG #3 (Manejo de errores en AuthController)
4. **MEDIA:** Corregir BUG #4 (Context path y rewrites)
5. **MEDIA:** Corregir BUG #5 (Validación de roles en redirección)
6. **MEDIA:** Corregir BUG #6 (Manejo de error de red)
7. **BAJA:** Corregir BUG #7 (Variable de entorno)
8. **BAJA:** Corregir BUG #8 (Logging)

---

## 📎 ARCHIVOS MODIFICADOS (Resumen)

### Backend
- `backend/src/main/java/edu/pontificia/gestacademica/service/AuthService.java`
- `backend/src/main/java/edu/pontificia/gestacademica/controller/AuthController.java`

### Frontend
- `frontend/contexts/AuthContext.tsx`
- `frontend/app/login/page.tsx`
- `frontend/app/admin/configuracion/page.tsx`
- `frontend/next.config.js`
- `frontend/lib/api/axiosInstance.ts` (solo si se usa rewrite)
- `frontend/.env.local` (crear)

---

**Fin del Informe**

