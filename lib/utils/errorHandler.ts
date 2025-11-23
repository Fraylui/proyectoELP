/**
 * Utilidades para manejo de errores de API
 */

import { AxiosError } from 'axios'

export interface ApiError {
  message: string
  code?: string
  status?: number
  details?: any
}

/**
 * Extrae mensaje de error de una respuesta de API
 */
export function extractErrorMessage(error: unknown): string {
  if (error instanceof Error) {
    // Error de red o timeout
    if ('userMessage' in error && typeof (error as any).userMessage === 'string') {
      return (error as any).userMessage
    }
    
    // Error estándar
    if (error.message) {
      return error.message
    }
  }
  
  // Error de Axios
  if (typeof error === 'object' && error !== null && 'response' in error) {
    const axiosError = error as AxiosError<any>
    
    if (axiosError.response) {
      const data = axiosError.response.data
      
      // Intentar extraer mensaje de diferentes formatos
      if (data?.error?.message) {
        return data.error.message
      }
      
      if (data?.message) {
        return data.message
      }
      
      if (data?.error) {
        return typeof data.error === 'string' ? data.error : 'Error en la solicitud'
      }
      
      // Mensaje según código de estado
      switch (axiosError.response.status) {
        case 400:
          return 'Solicitud inválida. Verifique los datos ingresados.'
        case 401:
          return 'No autorizado. Por favor, inicie sesión nuevamente.'
        case 403:
          return 'No tiene permisos para realizar esta acción.'
        case 404:
          return 'Recurso no encontrado.'
        case 409:
          return 'Conflicto: El recurso ya existe o está en uso.'
        case 422:
          return 'Datos inválidos. Verifique la información ingresada.'
        case 500:
          return 'Error interno del servidor. Por favor, intente más tarde.'
        case 503:
          return 'Servicio no disponible. Por favor, intente más tarde.'
        default:
          return `Error ${axiosError.response.status}: ${axiosError.response.statusText || 'Error desconocido'}`
      }
    }
    
    // Error de red
    if (axiosError.code === 'ERR_NETWORK' || axiosError.message === 'Network Error') {
      return 'Error de conexión. Verifique su conexión a internet.'
    }
    
    if (axiosError.code === 'ECONNABORTED' || axiosError.message.includes('timeout')) {
      return 'La solicitud tardó demasiado tiempo. Por favor, intente nuevamente.'
    }
  }
  
  // Error desconocido
  return 'Ocurrió un error inesperado. Por favor, intente nuevamente.'
}

/**
 * Extrae información completa del error
 */
export function extractErrorInfo(error: unknown): ApiError {
  const message = extractErrorMessage(error)
  
  let code: string | undefined
  let status: number | undefined
  let details: any = undefined
  
  if (typeof error === 'object' && error !== null && 'response' in error) {
    const axiosError = error as AxiosError<any>
    
    if (axiosError.response) {
      status = axiosError.response.status
      const data = axiosError.response.data
      
      if (data?.error?.code) {
        code = data.error.code
      }
      
      if (data?.error?.details) {
        details = data.error.details
      } else if (data?.details) {
        details = data.details
      }
    }
  }
  
  return {
    message,
    code,
    status,
    details
  }
}

/**
 * Determina si el error es de autenticación
 */
export function isAuthError(error: unknown): boolean {
  if (typeof error === 'object' && error !== null && 'response' in error) {
    const axiosError = error as AxiosError
    return axiosError.response?.status === 401 || axiosError.response?.status === 403
  }
  return false
}

/**
 * Determina si el error es de validación
 */
export function isValidationError(error: unknown): boolean {
  if (typeof error === 'object' && error !== null && 'response' in error) {
    const axiosError = error as AxiosError
    return axiosError.response?.status === 400 || axiosError.response?.status === 422
  }
  return false
}

