import { useState, useCallback, useEffect } from 'react'

interface UseAsyncOptions<T> {
  asyncFunction: () => Promise<T>
  immediate?: boolean
  onSuccess?: (data: T) => void
  onError?: (error: Error) => void
}

interface UseAsyncReturn<T> {
  execute: () => Promise<void>
  loading: boolean
  error: Error | null
  data: T | null
  reset: () => void
}

/**
 * Hook para manejar operaciones asíncronas con estados de loading, error y data
 */
export function useAsync<T>({
  asyncFunction,
  immediate = false,
  onSuccess,
  onError
}: UseAsyncOptions<T>): UseAsyncReturn<T> {
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)
  const [data, setData] = useState<T | null>(null)

  const execute = useCallback(async () => {
    setLoading(true)
    setError(null)
    
    try {
      const result = await asyncFunction()
      setData(result)
      onSuccess?.(result)
    } catch (err) {
      const error = err instanceof Error ? err : new Error('Unknown error')
      setError(error)
      onError?.(error)
    } finally {
      setLoading(false)
    }
  }, [asyncFunction, onSuccess, onError])

  const reset = useCallback(() => {
    setLoading(false)
    setError(null)
    setData(null)
  }, [])

  useEffect(() => {
    if (immediate) {
      execute()
    }
  }, [immediate, execute])

  return {
    execute,
    loading,
    error,
    data,
    reset
  }
}

