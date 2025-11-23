'use client'

import { useState, useEffect } from 'react'
import { useRouter } from 'next/navigation'
import Link from 'next/link'
import { useAuth } from '@/contexts/AuthContext'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import { validateEmail, validateRequired } from '@/lib/utils/validators'
import { extractErrorMessage } from '@/lib/utils/errorHandler'

export default function LoginPage() {
  const { login, isAuthenticated, loading: authLoading, user } = useAuth()
  const router = useRouter()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  // Si ya está autenticado, redirigir al dashboard según su rol
  useEffect(() => {
    if (!authLoading && isAuthenticated && user && user.roles && user.roles.length > 0) {
      const roles = user.roles
      const rolPrincipal = roles[0]
      
      // Mapeo de roles a rutas
      const dashboardRoutes: Record<string, string> = {
        'DOCENTE': '/docente/dashboard',
        'ACADEMICA': '/academica/dashboard',
        'RRHH': '/rrhh/dashboard',
        'CONTABILIDAD': '/contabilidad/dashboard',
        'ADMINISTRACION': '/admin/dashboard'
      }
      
      const route = dashboardRoutes[rolPrincipal] || '/admin/dashboard'
      router.replace(route)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated, authLoading, user?.roles])

  // Mostrar loading mientras se verifica autenticación
  if (authLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-gray-50 via-blue-50/30 to-purple-50/20">
        <div className="text-center">
          <div className="animate-spin rounded-full h-16 w-16 border-b-4 border-blue-600 mx-auto mb-4"></div>
          <p className="text-gray-600 font-medium">Verificando sesión...</p>
        </div>
      </div>
    )
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError('')
    
    // Validaciones del lado del cliente
    const emailValidation = validateEmail(email)
    if (!emailValidation.isValid) {
      setError(emailValidation.error || 'Email inválido')
      return
    }
    
    const passwordValidation = validateRequired(password, 'Contraseña')
    if (!passwordValidation.isValid) {
      setError(passwordValidation.error || 'Contraseña requerida')
      return
    }
    
    setLoading(true)

    try {
      await login(email, password)
      // El login() ya maneja la redirección
    } catch (err: any) {
      const errorMessage = extractErrorMessage(err)
      setError(errorMessage)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-gray-50 via-blue-50/30 to-purple-50/20 py-12 px-4 sm:px-6 lg:px-8">
      <div className="max-w-md w-full space-y-8">
        <div className="text-center">
          <div className="mx-auto h-16 w-16 bg-blue-600 rounded-full flex items-center justify-center mb-4">
            <span className="text-3xl text-white">📚</span>
          </div>
          <h2 className="text-4xl font-extrabold text-gray-900">
            Sistema de Gestión Académica
          </h2>
          <p className="mt-2 text-gray-600">
            Escuela Pontificia
          </p>
        </div>
        
        <div className="bg-white rounded-xl shadow-lg p-8 border border-gray-200">
          <form className="space-y-6" onSubmit={handleSubmit}>
            {error && (
              <div className="bg-red-50 border-l-4 border-red-400 p-4 rounded">
                <div className="flex">
                  <div className="flex-shrink-0">
                    <span className="text-red-400 text-xl">⚠️</span>
                  </div>
                  <div className="ml-3">
                    <p className="text-sm text-red-700 whitespace-pre-line">{error}</p>
                  </div>
                </div>
              </div>
            )}
            
            <div className="space-y-4">
              <Input
                id="email"
                name="email"
                type="email"
                autoComplete="email"
                required
                label="Correo electrónico"
                placeholder="tu@email.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                disabled={loading}
              />
              
              <Input
                id="password"
                name="password"
                type="password"
                autoComplete="current-password"
                required
                label="Contraseña"
                placeholder="••••••••"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                disabled={loading}
              />
            </div>

            <div>
              <Button
                type="submit"
                disabled={loading}
                isLoading={loading}
                className="w-full"
                size="lg"
              >
                Iniciar sesión
              </Button>
            </div>

            <div className="text-center">
              <Link
                href="/forgot-password"
                className="text-sm text-blue-600 hover:text-blue-700 font-medium transition-colors"
              >
                ¿Olvidaste tu contraseña?
              </Link>
            </div>
          </form>
          
          <div className="mt-6 pt-6 border-t border-gray-200">
            <p className="text-center text-xs text-gray-500">
              Usuarios por defecto: contraseña <strong className="text-gray-700">123456</strong>
            </p>
          </div>
        </div>
      </div>
    </div>
  )
}
