'use client'

import { createContext, useContext, useState, useEffect, useMemo, useCallback, ReactNode } from 'react'
import { useRouter } from 'next/navigation'
import axiosInstance from '@/lib/api/axiosInstance'
import { User, AuthResponse, ApiResponse } from '@/types'

interface AuthContextType {
  user: User | null
  loading: boolean
  login: (email: string, password: string) => Promise<void>
  logout: () => void
  isAuthenticated: boolean
  hasRole: (role: string) => boolean
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)
  const router = useRouter()

  useEffect(() => {
    // Verificar si hay token guardado
    const checkAuth = async () => {
      if (typeof window !== 'undefined') {
        const token = sessionStorage.getItem('accessToken')
        const userId = sessionStorage.getItem('userId')
        const rolesStr = sessionStorage.getItem('roles')
        const email = sessionStorage.getItem('email') || ''

        if (token && userId && rolesStr) {
          try {
            const roles = JSON.parse(rolesStr)
            // Normalizar roles al cargar desde sessionStorage
            let rolesArray = Array.isArray(roles) 
              ? roles.map((r: string) => {
                  let rolStr = String(r).trim()
                  if (rolStr.startsWith('ROLE_')) {
                    rolStr = rolStr.substring(5)
                  }
                  return rolStr.toUpperCase()
                })
              : []
            
            // Filtrar solo roles válidos
            const rolesValidos = ['DOCENTE', 'ACADEMICA', 'RRHH', 'CONTABILIDAD', 'ADMINISTRACION']
            rolesArray = rolesArray.filter(rol => rolesValidos.includes(rol))
            
            if (rolesArray.length > 0) {
              setUser({
                id: parseInt(userId),
                email: email || '',
                roles: rolesArray
              })
            } else {
              // Si no hay roles válidos, limpiar y requerir login
              sessionStorage.clear()
              setUser(null)
            }
          } catch (error) {
            // Error parsing user data - limpiar sesión
            sessionStorage.clear()
            setUser(null)
          }
        } else {
          // No hay datos de autenticación
          setUser(null)
        }
      }
      setLoading(false)
    }

    checkAuth()
  }, [])

  const loginMemo = useCallback(async (email: string, password: string) => {
    try {
      const response = await axiosInstance.post<ApiResponse<AuthResponse>>('/auth/login', {
        email,
        password
      })

      // El backend retorna ApiResponse<AuthResponse>
      const responseData = response.data?.data || response.data
      
      if (!responseData) {
        throw new Error('Respuesta inválida del servidor')
      }

      const accessToken = responseData.accessToken
      const refreshToken = responseData.refreshToken
      const roles = responseData.roles
      const id = responseData.id

      if (!accessToken || !id) {
        throw new Error('No se recibió token de autenticación')
      }

      // Convertir roles a Array - el backend retorna Set<String> que se serializa como array
      let rolesArray: string[] = []
      
      // El backend retorna Set<String> que Jackson serializa como array JSON
      if (Array.isArray(roles)) {
        rolesArray = roles
      } else if (roles && typeof roles === 'object') {
        // Si es un objeto (puede ser Set serializado de forma extraña)
        try {
          // Intentar convertir Set a Array
          if (roles instanceof Set) {
            rolesArray = Array.from(roles)
          } else if (typeof (roles as any)[Symbol.iterator] === 'function') {
            rolesArray = Array.from(roles as Iterable<string>)
          } else {
            // Si es un objeto plano, tomar los valores
            rolesArray = Object.values(roles) as string[]
          }
        } catch (e) {
          // Si falla, intentar como array directo
          rolesArray = []
        }
      } else if (typeof roles === 'string') {
        rolesArray = [roles]
      }

      // Normalizar nombres de roles
      rolesArray = rolesArray
        .map(rol => {
          let rolStr = String(rol).trim()
          // Remover prefijo ROLE_ si existe
          if (rolStr.startsWith('ROLE_')) {
            rolStr = rolStr.substring(5)
          }
          return rolStr.toUpperCase()
        })
        .filter(rol => {
          const rolesValidos = ['DOCENTE', 'ACADEMICA', 'RRHH', 'CONTABILIDAD', 'ADMINISTRACION']
          return rol.length > 0 && rolesValidos.includes(rol)
        })

      if (rolesArray.length === 0) {
        throw new Error('Usuario sin roles válidos. Contacte al administrador.')
      }

      // Guardar en sessionStorage
      if (typeof window !== 'undefined') {
        sessionStorage.setItem('accessToken', accessToken)
        if (refreshToken) {
          sessionStorage.setItem('refreshToken', refreshToken)
        }
        sessionStorage.setItem('userId', id.toString())
        sessionStorage.setItem('email', email)
        sessionStorage.setItem('roles', JSON.stringify(rolesArray))
      }

      // Actualizar estado del usuario
      setUser({
        id,
        email,
        roles: rolesArray,
        nombre: responseData.nombre
      })

      // Redirigir según rol con validación
      const rolPrincipal = rolesArray[0]
      const dashboardRoutes: Record<string, string> = {
        'DOCENTE': '/docente/dashboard',
        'ACADEMICA': '/academica/dashboard',
        'RRHH': '/rrhh/dashboard',
        'CONTABILIDAD': '/contabilidad/dashboard',
        'ADMINISTRACION': '/admin/dashboard'
      }
      
      // Validar que el rol existe en el mapeo
      if (!rolPrincipal || !dashboardRoutes[rolPrincipal]) {
        // Si no hay rol válido, limpiar sesión y redirigir a login
        if (typeof window !== 'undefined') {
          sessionStorage.clear()
        }
        setUser(null)
        router.push('/login')
        throw new Error('Rol no válido. Contacte al administrador.')
      }
      
      const route = dashboardRoutes[rolPrincipal]
      
      // Usar push para navegación (sin delay innecesario)
      router.push(route)
    } catch (error: any) {
      if (typeof window !== 'undefined') {
        sessionStorage.clear()
      }
      setUser(null)
      
      const errorMessage = error.response?.data?.error?.message || 
                          error.response?.data?.message || 
                          error.message || 
                          'Error al iniciar sesión'
      throw new Error(errorMessage)
    }
  }, [router])

  const logout = useCallback(() => {
    if (typeof window !== 'undefined') {
      sessionStorage.clear()
    }
    setUser(null)
    router.replace('/login')
  }, [router])

  const hasRole = useCallback((role: string) => {
    return user?.roles.includes(role) || false
  }, [user])

  // Memoizar valores del contexto para evitar re-renders innecesarios
  const contextValue = useMemo(() => ({
    user,
    loading,
    login: loginMemo,
    logout,
    isAuthenticated: !!user,
    hasRole
  }), [user, loading, loginMemo, logout, hasRole])

  return (
    <AuthContext.Provider value={contextValue}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}
