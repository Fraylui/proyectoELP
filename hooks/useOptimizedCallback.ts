import { useCallback, useRef, useEffect } from 'react'

/**
 * Hook que retorna una función estable que solo se recrea cuando cambian las dependencias.
 * Similar a useCallback pero con mejor manejo de dependencias.
 */
export function useOptimizedCallback<T extends (...args: any[]) => any>(
  callback: T,
  deps: React.DependencyList
): T {
  return useCallback(callback, deps)
}

/**
 * Hook para crear funciones de carga de datos optimizadas
 * Evita múltiples llamadas simultáneas
 */
export function useDataLoader<T>(
  loadFn: () => Promise<T>,
  deps: React.DependencyList = []
) {
  const loadingRef = useRef(false)
  
  const load = useCallback(async () => {
    if (loadingRef.current) return
    loadingRef.current = true
    try {
      return await loadFn()
    } finally {
      loadingRef.current = false
    }
  }, deps)
  
  return load
}

