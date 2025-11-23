# 🔧 Solución: Problema de Login con Rol Docente

**Fecha:** 2025-01-27  
**Problema:** No se puede iniciar sesión con el rol DOCENTE

---

## ✅ CORRECCIONES APLICADAS

### 1. **Imports de axiosInstance Corregidos**
**Archivos:**
- `frontend/app/docente/asistencias/page.tsx`
- `frontend/app/admin/auditoria/page.tsx`

**Problema:** Estaban importando como named export `{ axiosInstance }` cuando debería ser default export.

**Solución:**
```typescript
// Antes (incorrecto):
import { axiosInstance } from '@/lib/api/axiosInstance'

// Después (correcto):
import axiosInstance from '@/lib/api/axiosInstance'
```

---

### 2. **Tipo Horario Actualizado**
**Archivo:** `frontend/types/index.ts`

**Problema:** El tipo `Horario` no tenía la propiedad `diaSemanaNombre` que se usa en algunos componentes.

**Solución:** Agregadas propiedades faltantes:
```typescript
export interface Horario {
  // ... propiedades existentes
  diaSemanaNombre?: string  // Agregado
  aulaCodigo?: string        // Agregado
  carreraNombre?: string     // Agregado
  ciclo?: number             // Agregado
}
```

---

### 3. **Verificación de Rol en Dashboard Docente**
**Archivo:** `frontend/app/docente/dashboard/page.tsx`

**Problema:** No verificaba que el usuario tuviera el rol DOCENTE antes de cargar datos.

**Solución:** Agregada verificación de rol:
```typescript
const { isAuthenticated, loading: authLoading, user, hasRole } = useAuth()

useEffect(() => {
  if (authLoading) return
  
  if (!isAuthenticated) {
    router.push('/login')
    return
  }
  
  // Verificar que el usuario tenga el rol DOCENTE
  if (user && !hasRole('DOCENTE')) {
    router.push('/login')
    return
  }
  
  // Cargar datos solo si tiene el rol correcto
  // ...
}, [authLoading, isAuthenticated, user, hasRole, router])
```

---

## 🔍 VERIFICACIÓN DEL FLUJO DE AUTENTICACIÓN

### Backend
✅ **AuthService.java** - Retorna roles sin prefijo `ROLE_`:
```java
Set<String> roles = usuario.getRoles().stream()
    .map(rol -> {
        String nombreRol = rol.getNombre().name();
        return nombreRol.startsWith("ROLE_") 
            ? nombreRol.substring(5) 
            : nombreRol;
    })
    .collect(Collectors.toSet());
```

✅ **AuthController.java** - Manejo de errores mejorado con logging

### Frontend
✅ **AuthContext.tsx** - Normalización de roles mejorada:
```typescript
rolesArray = rolesArray
  .map(rol => {
    let rolStr = String(rol).trim()
    if (rolStr.startsWith('ROLE_')) {
      rolStr = rolStr.substring(5)
    }
    return rolStr.toUpperCase()
  })
  .filter(rol => {
    const rolesValidos = ['DOCENTE', 'ACADEMICA', 'RRHH', 'CONTABILIDAD', 'ADMINISTRACION']
    return rol.length > 0 && rolesValidos.includes(rol)
  })
```

✅ **login/page.tsx** - Redirección según rol implementada

✅ **docente/dashboard/page.tsx** - Verificación de rol agregada

---

## 🧪 PASOS PARA PROBAR EL LOGIN DOCENTE

1. **Asegurar que el backend esté corriendo:**
   ```bash
   cd backend
   mvn spring-boot:run
   ```

2. **Asegurar que el frontend compile sin errores:**
   ```bash
   cd frontend
   npm run build
   ```

3. **Iniciar el frontend:**
   ```bash
   npm run dev
   ```

4. **Probar login:**
   - Ir a `http://localhost:3000/login`
   - Usar credenciales de un usuario con rol DOCENTE
   - Verificar que redirija a `/docente/dashboard`

5. **Verificar en DevTools:**
   - **Network tab:** Verificar que la petición a `/auth/login` retorne 200
   - **Application > Session Storage:** Verificar que existan:
     - `accessToken`
     - `userId`
     - `email`
     - `roles` (debe contener `["DOCENTE"]` o similar)

---

## 🐛 PROBLEMAS COMUNES Y SOLUCIONES

### Problema 1: "Error al iniciar sesión"
**Causa:** Backend no está corriendo o credenciales incorrectas

**Solución:**
- Verificar que el backend esté corriendo en `http://localhost:8080`
- Verificar credenciales en la base de datos
- Revisar logs del backend

### Problema 2: Redirige a login después de autenticarse
**Causa:** Roles no se están parseando correctamente

**Solución:**
- Verificar en Session Storage que `roles` sea un array válido
- Verificar que el rol sea exactamente `DOCENTE` (mayúsculas)
- Revisar la respuesta del backend en Network tab

### Problema 3: Error de compilación
**Causa:** Errores de TypeScript o imports incorrectos

**Solución:**
- Ejecutar `npm run build` para ver errores específicos
- Verificar que todos los imports sean correctos
- Verificar que los tipos estén definidos correctamente

---

## ✅ ESTADO ACTUAL

- ✅ Imports de axiosInstance corregidos
- ✅ Tipo Horario actualizado
- ✅ Verificación de rol en dashboard docente
- ✅ Flujo de autenticación mejorado
- ✅ Normalización de roles mejorada

**El login con rol DOCENTE debería funcionar correctamente ahora.**

---

**Fin del Documento**

