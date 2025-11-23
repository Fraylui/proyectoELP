import { useRef, useCallback } from 'react'

/**
 * Hook que retorna una función estable que siempre llama a la última versión
 * de la función pasada, sin causar re-renders cuando cambia.
 * Útil para pasar callbacks a componentes memoizados.
 */
export function useCallbackRef<T extends (...args: any[]) => any>(
  callback: T
): T {
  const callbackRef = useRef(callback)
  
  // Actualizar la referencia en cada render
  callbackRef.current = callback
  
  // Retornar una función estable que llama a la última versión
  return useCallback(
    ((...args: Parameters<T>) => {
      return callbackRef.current(...args)
    }) as T,
    []
  )
}

