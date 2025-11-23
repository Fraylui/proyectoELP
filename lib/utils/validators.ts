/**
 * Utilidades de validación para formularios
 */

export interface ValidationResult {
  isValid: boolean
  error?: string
}

/**
 * Valida formato de email
 */
export function validateEmail(email: string): ValidationResult {
  if (!email || email.trim() === '') {
    return { isValid: false, error: 'El email es requerido' }
  }
  
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(email)) {
    return { isValid: false, error: 'El formato del email no es válido' }
  }
  
  return { isValid: true }
}

/**
 * Valida contraseña (mínimo 6 caracteres)
 */
export function validatePassword(password: string, isRequired: boolean = true): ValidationResult {
  if (!password || password.trim() === '') {
    if (isRequired) {
      return { isValid: false, error: 'La contraseña es requerida' }
    }
    return { isValid: true } // Opcional
  }
  
  if (password.length < 6) {
    return { isValid: false, error: 'La contraseña debe tener al menos 6 caracteres' }
  }
  
  return { isValid: true }
}

/**
 * Valida DNI (8 dígitos)
 */
export function validateDNI(dni: string): ValidationResult {
  if (!dni || dni.trim() === '') {
    return { isValid: false, error: 'El DNI es requerido' }
  }
  
  const dniRegex = /^\d{8}$/
  if (!dniRegex.test(dni.trim())) {
    return { isValid: false, error: 'El DNI debe tener 8 dígitos' }
  }
  
  return { isValid: true }
}

/**
 * Valida campo requerido
 */
export function validateRequired(value: string, fieldName: string): ValidationResult {
  if (!value || value.trim() === '') {
    return { isValid: false, error: `${fieldName} es requerido` }
  }
  
  return { isValid: true }
}

/**
 * Valida longitud mínima
 */
export function validateMinLength(value: string, minLength: number, fieldName: string): ValidationResult {
  if (!value || value.trim() === '') {
    return { isValid: false, error: `${fieldName} es requerido` }
  }
  
  if (value.trim().length < minLength) {
    return { isValid: false, error: `${fieldName} debe tener al menos ${minLength} caracteres` }
  }
  
  return { isValid: true }
}

/**
 * Valida longitud máxima
 */
export function validateMaxLength(value: string, maxLength: number, fieldName: string): ValidationResult {
  if (value && value.length > maxLength) {
    return { isValid: false, error: `${fieldName} no puede exceder ${maxLength} caracteres` }
  }
  
  return { isValid: true }
}

/**
 * Valida número
 */
export function validateNumber(value: string, fieldName: string, min?: number, max?: number): ValidationResult {
  if (!value || value.trim() === '') {
    return { isValid: false, error: `${fieldName} es requerido` }
  }
  
  const num = parseFloat(value)
  if (isNaN(num)) {
    return { isValid: false, error: `${fieldName} debe ser un número válido` }
  }
  
  if (min !== undefined && num < min) {
    return { isValid: false, error: `${fieldName} debe ser mayor o igual a ${min}` }
  }
  
  if (max !== undefined && num > max) {
    return { isValid: false, error: `${fieldName} debe ser menor o igual a ${max}` }
  }
  
  return { isValid: true }
}

/**
 * Valida fecha
 */
export function validateDate(date: string, fieldName: string): ValidationResult {
  if (!date || date.trim() === '') {
    return { isValid: false, error: `${fieldName} es requerido` }
  }
  
  const dateObj = new Date(date)
  if (isNaN(dateObj.getTime())) {
    return { isValid: false, error: `${fieldName} debe ser una fecha válida` }
  }
  
  return { isValid: true }
}

/**
 * Valida que la fecha no sea futura
 */
export function validateDateNotFuture(date: string, fieldName: string): ValidationResult {
  const dateResult = validateDate(date, fieldName)
  if (!dateResult.isValid) {
    return dateResult
  }
  
  const dateObj = new Date(date)
  const today = new Date()
  today.setHours(23, 59, 59, 999)
  
  if (dateObj > today) {
    return { isValid: false, error: `${fieldName} no puede ser una fecha futura` }
  }
  
  return { isValid: true }
}

/**
 * Valida que la fecha no sea pasada
 */
export function validateDateNotPast(date: string, fieldName: string): ValidationResult {
  const dateResult = validateDate(date, fieldName)
  if (!dateResult.isValid) {
    return dateResult
  }
  
  const dateObj = new Date(date)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  
  if (dateObj < today) {
    return { isValid: false, error: `${fieldName} no puede ser una fecha pasada` }
  }
  
  return { isValid: true }
}

/**
 * Valida múltiples campos
 */
export function validateFields(fields: Record<string, ValidationResult>): ValidationResult {
  for (const [field, result] of Object.entries(fields)) {
    if (!result.isValid) {
      return result
    }
  }
  
  return { isValid: true }
}

