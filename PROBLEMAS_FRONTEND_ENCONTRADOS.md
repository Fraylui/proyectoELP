# 🔴 Problemas Frontend Encontrados y Soluciones

**Fecha:** Diciembre 2024  
**Prioridad:** CRÍTICA - Funcionalidades no trabajando

---

## 🔴 PROBLEMAS IDENTIFICADOS

### 1. ❌ **Paginación en `/admin/auditoria` - Respuesta puede ser PageResponse o List**

**Problema:**
- El backend retorna `PageResponse<AuditoriaDTO>` cuando se solicita paginación
- El backend retorna `List<AuditoriaDTO>` cuando NO se solicita paginación
- El frontend espera siempre `List<AuditoriaDTO>`
- Esto causa error al intentar usar `.filter()` o `.map()` si viene `PageResponse`

**Ubicación:**
- `frontend/lib/api/adminService.ts` - `obtenerAuditoria()`
- `frontend/app/admin/auditoria/page.tsx` - `loadAuditoria()`

**Solución:**
```typescript
// En adminService.ts
async obtenerAuditoria(
  fechaInicio?: string, 
  fechaFin?: string, 
  usuarioId?: number,
  accion?: string,
  entidadAfectada?: string,
  page?: number,
  size?: number
) {
  const response = await axiosInstance.get('/admin/auditoria', {
    params: { fechaInicio, fechaFin, usuarioId, accion, entidadAfectada, page, size }
  })
  const data = response.data.data
  
  // Verificar si es PageResponse o List
  if (data && typeof data === 'object' && 'content' in data) {
    // Es PageResponse
    return data
  } else {
    // Es List - convertir a PageResponse para consistencia
    return {
      content: data || [],
      currentPage: 0,
      pageSize: data?.length || 0,
      totalItems: data?.length || 0,
      totalPages: 1,
      hasNext: false,
      hasPrevious: false
    }
  }
}

// En page.tsx
const loadAuditoria = async () => {
  try {
    setLoading(true)
    const result = await adminService.obtenerAuditoria(...)
    
    // Manejar PageResponse o List
    const auditoriaData = result.content || result || []
    const totalItems = result.totalItems || auditoriaData.length
    
    // Aplicar filtros...
    let filteredData = auditoriaData
    
    // Resto del código...
  }
}
```

---

### 2. ❌ **Faltan validaciones de datos nulos/undefined**

**Problema:**
- Muchos servicios no validan si `response.data.data` es `null` o `undefined`
- Esto causa errores cuando el backend retorna datos vacíos o errores

**Ubicación:**
- Todos los servicios en `frontend/lib/api/`

**Solución:**
```typescript
// Agregar validación en todos los servicios
async obtenerAlgo() {
  const response = await axiosInstance.get('/endpoint')
  const data = response.data?.data
  
  if (!data) {
    console.warn('No se recibieron datos del servidor')
    return []
  }
  
  return data
}
```

---

### 3. ❌ **Manejo de errores inconsistente**

**Problema:**
- Algunos servicios solo retornan el error
- Algunos no manejan errores de red
- Mensajes de error poco informativos

**Ubicación:**
- Todos los servicios y páginas

**Solución:**
- Crear función helper para manejo de errores
- Logging consistente de errores
- Mensajes de error más descriptivos

---

### 4. ❌ **Problema potencial con axiosInstance - Paréntesis faltante**

**Problema:**
- En `axiosInstance.ts` línea 12-18, hay un problema de sintaxis potencial
- Falta validación de `config` antes de acceder a `config.headers`

**Solución:**
```typescript
axiosInstance.interceptors.request.use(
  (config) => {
    if (typeof window !== 'undefined') {
      const token = sessionStorage.getItem('accessToken')
      if (token && config && config.headers) {
        config.headers.Authorization = `Bearer ${token}`
      }
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)
```

---

### 5. ❌ **Falta timeout en axiosInstance**

**Problema:**
- No hay timeout configurado en axiosInstance
- Las peticiones pueden quedarse colgadas indefinidamente

**Solución:**
```typescript
const axiosInstance = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 30000, // 30 segundos
})
```

---

### 6. ❌ **Problema con paginación - Backend no implementa correctamente**

**Problema:**
- En `AdminController.obtenerAuditoria()` se cargan TODAS las auditorías primero
- Luego se aplica paginación con `.skip()` y `.limit()`
- Esto es ineficiente - todavía carga todos los datos en memoria

**Ubicación:**
- `backend/src/main/java/edu/pontificia/gestacademica/controller/AdminController.java`

**Solución:**
- Usar `Pageable` de Spring Data para paginación real en BD
- Modificar query para aplicar LIMIT y OFFSET directamente

---

### 7. ❌ **Frontend no usa paginación del backend**

**Problema:**
- El frontend de `/admin/auditoria` carga TODOS los datos
- Luego aplica paginación client-side
- No está usando los parámetros `page` y `size` del backend

**Ubicación:**
- `frontend/app/admin/auditoria/page.tsx`

**Solución:**
- Actualizar `loadAuditoria()` para enviar `page` y `size` al backend
- Usar `PageResponse` retornado en lugar de filtrar en memoria
- Integrar componente `Pagination` creado

---

## ✅ SOLUCIONES PRIORITARIAS

### Prioridad 1: CRÍTICA
1. ✅ Corregir manejo de `PageResponse` vs `List` en auditoría
2. ✅ Agregar validaciones de datos nulos en servicios
3. ✅ Agregar timeout en axiosInstance
4. ✅ Actualizar frontend para usar paginación del backend

### Prioridad 2: ALTA
5. ✅ Mejorar manejo de errores en servicios
6. ✅ Validar sintaxis de axiosInstance
7. ✅ Optimizar paginación en backend (usar Pageable de Spring)

---

## 🔧 ARCHIVOS A MODIFICAR

### Frontend:
1. `frontend/lib/api/axiosInstance.ts` - Agregar timeout, mejorar validaciones
2. `frontend/lib/api/adminService.ts` - Manejar PageResponse
3. `frontend/app/admin/auditoria/page.tsx` - Usar paginación del backend
4. Todos los servicios - Agregar validaciones de datos nulos

### Backend:
1. `AdminController.java` - Optimizar paginación usando Pageable
2. `AuditoriaRepository.java` - Agregar método con Pageable

---

## 📝 PRÓXIMOS PASOS

1. Corregir problemas críticos identificados
2. Agregar logging mejorado para debug
3. Implementar paginación correcta en todas las páginas
4. Probar todas las funcionalidades después de correcciones

---

**Estado:** 🔴 PROBLEMAS IDENTIFICADOS - Soluciones documentadas





