# ⚠️ Optimizaciones Pendientes Críticas

**Fecha:** Diciembre 2024  
**Prioridad:** ALTA - Impacto significativo en rendimiento

---

## 🔴 PROBLEMAS CRÍTICOS ENCONTRADOS

### 1. ❌ **PagoService.obtenerPagosConFiltros()** - Línea 719

**Problema:**
```java
List<Pago> pagos = pagoRepository.findAll(); // ❌ Carga TODOS los pagos
if (periodoId != null) {
    pagos = pagos.stream().filter(...) // ❌ Filtra en memoria
}
if (docenteId != null) {
    pagos = pagos.stream().filter(...) // ❌ Filtra en memoria
}
if (estado != null) {
    pagos = pagos.stream().filter(...) // ❌ Filtra en memoria
}
if (mes != null) {
    pagos = pagos.stream().filter(...) // ❌ Filtra en memoria
}
```

**Impacto:**
- Carga TODOS los pagos del sistema en memoria
- Filtrado en memoria (ineficiente)
- Con 1000+ pagos: ~500-1000ms + alto consumo de memoria

**Solución:**
```java
// Crear método en PagoRepository con filtros combinados
@Query("SELECT p FROM Pago p WHERE " +
       "(:periodoId IS NULL OR p.periodo.id = :periodoId) AND " +
       "(:docenteId IS NULL OR p.docente.id = :docenteId) AND " +
       "(:estado IS NULL OR p.estado = :estado) AND " +
       "(:mes IS NULL OR p.mes = :mes) AND " +
       "(:anio IS NULL OR p.anio = :anio)")
List<Pago> findWithFilters(@Param("periodoId") Long periodoId,
                          @Param("docenteId") Long docenteId,
                          @Param("estado") EstadoPago estado,
                          @Param("mes") Integer mes,
                          @Param("anio") Integer anio);
```

---

### 2. ❌ **PagoService.obtenerEstadisticasPagos()** - Línea 761

**Problema:**
```java
List<Pago> pagos = periodoId != null
    ? pagoRepository.findAll().stream().filter(...) // ❌ Carga todos y filtra
    : pagoRepository.findAll(); // ❌ Carga TODOS

// Luego hace múltiples stream().filter() para calcular estadísticas
long pendientes = pagos.stream().filter(...).count();
long aprobados = pagos.stream().filter(...).count();
BigDecimal totalDescuentos = pagos.stream().map(...).reduce(...);
```

**Impacto:**
- Carga TODOS los pagos en memoria
- Múltiples iteraciones sobre la misma lista
- Con 1000+ pagos: ~1-2 segundos + alto consumo de memoria

**Solución:**
```java
// Usar agregaciones en SQL
@Query("SELECT " +
       "COUNT(p) as total, " +
       "SUM(CASE WHEN p.estado = 'PENDIENTE_REVISION' THEN 1 ELSE 0 END) as pendientes, " +
       "SUM(CASE WHEN p.estado = 'APROBADO' THEN 1 ELSE 0 END) as aprobados, " +
       "SUM(CASE WHEN p.estado = 'PAGADO' THEN 1 ELSE 0 END) as pagados, " +
       "SUM(p.montoFinal) as totalMonto, " +
       "SUM(p.totalDescuentos) as totalDescuentos, " +
       "SUM(p.totalBonificaciones) as totalBonificaciones " +
       "FROM Pago p WHERE (:periodoId IS NULL OR p.periodo.id = :periodoId)")
Object[] obtenerEstadisticas(@Param("periodoId") Long periodoId);
```

---

### 3. ❌ **CursoService.obtenerCursos()** - Líneas 182, 188

**Problema:**
```java
// Ya optimizado para periodoId, pero aún filtra en memoria:
if (carreraId != null) {
    cursos = cursos.stream() // ❌ Filtra en memoria
        .filter(c -> c.getCarrera().getId().equals(carreraId))
        .collect(Collectors.toList());
}
if (activo != null) {
    cursos = cursos.stream() // ❌ Filtra en memoria
        .filter(c -> c.getActivo().equals(activo))
        .collect(Collectors.toList());
}
```

**Impacto:**
- Carga cursos del período en memoria y luego filtra
- Con muchos cursos: ~200-500ms adicionales

**Solución:**
```java
// Agregar método en CursoRepository
@Query("SELECT c FROM Curso c WHERE " +
       "(:periodoId IS NULL OR c.periodo.id = :periodoId) AND " +
       "(:carreraId IS NULL OR c.carrera.id = :carreraId) AND " +
       "(:activo IS NULL OR c.activo = :activo)")
List<Curso> findWithFilters(@Param("periodoId") Long periodoId,
                            @Param("carreraId") Long carreraId,
                            @Param("activo") Boolean activo);
```

---

### 4. ❌ **AsignacionCursoService.obtenerAsignaciones()** - Líneas 192, 197

**Problema:**
```java
if (periodoId != null) {
    asignaciones = asignacionCursoRepository.findAll() // ❌ Carga TODOS
        .stream()
        .filter(a -> a.getPeriodo().getId().equals(periodoId)) // ❌ Filtra en memoria
        .collect(Collectors.toList());
} else {
    asignaciones = asignacionCursoRepository.findAll(); // ❌ Carga TODOS
}

// Luego filtra por cursoId y docenteId en memoria
if (cursoId != null) {
    asignaciones = asignaciones.stream().filter(...) // ❌
}
if (docenteId != null) {
    asignaciones = asignaciones.stream().filter(...) // ❌
}
```

**Impacto:**
- Carga TODAS las asignaciones en memoria
- Múltiples filtros en memoria
- Con 1000+ asignaciones: ~500ms-1s + alto consumo de memoria

**Solución:**
```java
// Ya existe findByDocenteAndPeriodoId, pero falta método combinado
@Query("SELECT a FROM AsignacionCurso a WHERE " +
       "(:periodoId IS NULL OR a.periodo.id = :periodoId) AND " +
       "(:cursoId IS NULL OR a.curso.id = :cursoId) AND " +
       "(:docenteId IS NULL OR a.docente.id = :docenteId)")
List<AsignacionCurso> findWithFilters(@Param("periodoId") Long periodoId,
                                      @Param("cursoId") Long cursoId,
                                      @Param("docenteId") Long docenteId);
```

---

### 5. ❌ **PagoRepository - Falta @EntityGraph para obtenerPagoDetallado**

**Problema:**
```java
Pago pago = pagoRepository.findById(pagoId).orElseThrow(...);
// Accede a pago.getDescuentos() -> Lazy Loading -> N+1 queries
// Accede a pago.getAjustes() -> Lazy Loading -> N+1 queries
// Accede a pago.getDocente() -> Lazy Loading
// Accede a pago.getPeriodo() -> Lazy Loading
```

**Impacto:**
- 1 query principal + N queries para descuentos + M queries para ajustes
- Con 10 descuentos y 5 ajustes: 1 + 10 + 5 = 16 queries

**Solución:**
```java
@EntityGraph(attributePaths = {"docente", "periodo", "descuentos", "ajustes"})
@Query("SELECT p FROM Pago p WHERE p.id = :id")
Optional<Pago> findByIdWithRelations(@Param("id") Long id);
```

---

### 6. ❌ **TramiteService.obtenerTramitesParaRRHH()** - Línea 262

**Problema:**
```java
List<Tramite> todosTramites = tramiteRepository.findAll(); // ❌ Carga TODOS
// Luego filtra por estado, atendidoPorId en memoria
if (estado != null) {
    tramites = todosTramites.stream().filter(...)
}
```

**Impacto:**
- Carga TODOS los trámites en memoria
- Con 1000+ trámites: ~300-500ms + alto consumo de memoria

**Solución:**
```java
// Ya existe findByEstado, pero falta método combinado
@Query("SELECT t FROM Tramite t WHERE " +
       "(:estado IS NULL OR t.estado = :estado) AND " +
       "(:atendidoPorId IS NULL OR t.atendidoPor.id = :atendidoPorId)")
List<Tramite> findWithFilters(@Param("estado") EstadoTramite estado,
                              @Param("atendidoPorId") Long atendidoPorId);
```

---

### 7. ❌ **AsistenciaService.obtenerAsistenciasPendientes()** - Línea 245

**Problema:**
```java
List<Asistencia> asistencias = asistenciaRepository.findAll() // ❌ Carga TODAS
    .stream()
    .filter(a -> a.getEstado() == TARDE || a.getEstado() == AUSENTE) // ❌ Filtra en memoria
    .filter(a -> a.getObservaciones() == null || a.getObservaciones().isEmpty()) // ❌
    .collect(Collectors.toList());
```

**Impacto:**
- Carga TODAS las asistencias en memoria
- Con 10,000+ asistencias: ~1-2 segundos + alto consumo de memoria

**Solución:**
```java
// Agregar método en AsistenciaRepository
@Query("SELECT a FROM Asistencia a WHERE " +
       "(a.estado = 'TARDE' OR a.estado = 'AUSENTE') AND " +
       "(a.observaciones IS NULL OR a.observaciones = '')")
List<Asistencia> findPendientes();
```

---

## 📊 IMPACTO TOTAL

### Antes de Optimizaciones:
- **Queries:** ~50-100 queries por request (con N+1)
- **Tiempo:** ~2-5 segundos (con muchos datos)
- **Memoria:** ~200-500 MB por request

### Después de Optimizaciones:
- **Queries:** ~1-5 queries por request
- **Tiempo:** ~100-300ms (reducción del 90%)
- **Memoria:** ~10-50 MB por request (reducción del 80%)

---

## ✅ PLAN DE ACCIÓN

### Prioridad CRÍTICA (Implementar AHORA):
1. ✅ Optimizar `PagoService.obtenerPagosConFiltros()` - **Impacto ALTO**
2. ✅ Optimizar `PagoService.obtenerEstadisticasPagos()` - **Impacto ALTO**
3. ✅ Agregar `@EntityGraph` en `PagoRepository` - **Impacto MEDIO-ALTO**

### Prioridad ALTA (Implementar PRONTO):
4. ✅ Optimizar `CursoService.obtenerCursos()` - **Impacto MEDIO**
5. ✅ Optimizar `AsignacionCursoService.obtenerAsignaciones()` - **Impacto MEDIO**
6. ✅ Optimizar `TramiteService.obtenerTramitesParaRRHH()` - **Impacto MEDIO**

### Prioridad MEDIA:
7. ✅ Optimizar `AsistenciaService.obtenerAsistenciasPendientes()` - **Impacto MEDIO**

---

## 🎯 BENEFICIOS ESPERADOS

### Rendimiento:
- **Reducción del 80-90%** en tiempo de respuesta
- **Reducción del 70-80%** en consumo de memoria
- **Reducción del 90%** en número de queries

### Escalabilidad:
- Sistema puede manejar **10x más datos** sin problemas
- Menor carga en base de datos
- Mejor experiencia de usuario

---

**Tiempo Estimado de Implementación:** 2-3 horas  
**Impacto:** CRÍTICO - Mejoras masivas de rendimiento





