# 🔧 UTILIDAD: Función para parsear fechas sin problemas de zona horaria

**Problema:** `new Date("2025-11-20")` causa desplazamiento por zona horaria
**Solución:** Función helper para parsear fechas correctamente

```typescript
// Función helper para parsear fechas del backend sin problemas de zona horaria
function parseFechaBackend(fecha: string | Date): Date {
  if (fecha instanceof Date) {
    return fecha
  }
  
  try {
    // Si viene como string "YYYY-MM-DD", crear Date en UTC para evitar problemas de zona horaria
    const fechaStr = fecha.split('T')[0] // Remover tiempo si existe
    const [year, month, day] = fechaStr.split('-').map(Number)
    
    // Crear fecha en UTC mediodía para evitar desplazamiento por zona horaria
    // month - 1 porque los meses en Date van de 0-11
    const fechaUTC = new Date(Date.UTC(year, month - 1, day, 12, 0, 0))
    
    // Validar que la fecha sea válida
    if (isNaN(fechaUTC.getTime())) {
      // Si falla, intentar con parseISO como fallback
      return parseISO(fecha)
    }
    
    return fechaUTC
  } catch (error) {
    console.error('Error al parsear fecha:', fecha, error)
    return new Date()
  }
}
```

**Uso:**
```typescript
// Antes (Incorrecto):
const fecha = new Date(asistencia.fecha) // Puede causar desplazamiento

// Después (Correcto):
const fecha = parseFechaBackend(asistencia.fecha) // Siempre correcta
```





