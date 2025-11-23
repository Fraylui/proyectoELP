// Utilidades para formatear datos

import { format, parseISO } from 'date-fns'

/**
 * Formatea una fecha a formato legible
 */
export function formatDate(date: string | Date, formatStr: string = 'dd/MM/yyyy'): string {
  if (!date) return '-'
  try {
    const dateObj = typeof date === 'string' ? parseISO(date) : date
    return format(dateObj, formatStr)
  } catch {
    return '-'
  }
}

/**
 * Formatea una fecha con hora
 */
export function formatDateTime(date: string | Date): string {
  return formatDate(date, 'dd/MM/yyyy HH:mm')
}

/**
 * Formatea un monto a formato de moneda
 */
export function formatCurrency(amount: number, currency: string = 'USD'): string {
  return new Intl.NumberFormat('es-PE', {
    style: 'currency',
    currency: currency === 'USD' ? 'USD' : 'PEN',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  }).format(amount)
}

/**
 * Formatea un número con separadores de miles
 */
export function formatNumber(value: number): string {
  return new Intl.NumberFormat('es-PE').format(value)
}

/**
 * Trunca un texto a una longitud máxima
 */
export function truncateText(text: string, maxLength: number = 50): string {
  if (!text) return '-'
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

/**
 * Capitaliza la primera letra de un texto
 */
export function capitalize(text: string): string {
  if (!text) return ''
  return text.charAt(0).toUpperCase() + text.slice(1).toLowerCase()
}

/**
 * Formatea un nombre completo
 */
export function formatFullName(nombres?: string, apellidos?: string): string {
  const parts = [nombres, apellidos].filter(Boolean)
  return parts.length > 0 ? parts.join(' ') : '-'
}

