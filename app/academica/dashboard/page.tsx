'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Badge from '@/components/ui/Badge'
import { BarChartComponent, PieChartComponent } from '@/components/ui/Charts'
import academicaService from '@/lib/api/academicaService'
import { useAuth } from '@/contexts/AuthContext'
import { MenuSection } from '@/components/layout/Sidebar'

export default function AcademicaDashboard() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, user, hasRole } = useAuth()
  const [estadisticas, setEstadisticas] = useState<Record<string, any>>({})
  const [loading, setLoading] = useState(true)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [
        { name: 'Dashboard', href: '/academica/dashboard', icon: '🏠' }
      ]
    },
    {
      title: 'Gestión Académica',
      items: [
        { name: 'Asistencias', href: '/academica/asistencias', icon: '⏰' },
        { name: 'Permisos', href: '/academica/permisos', icon: '📝' },
        { name: 'Horarios', href: '/academica/horarios', icon: '📅' },
        { name: 'Asignaciones', href: '/academica/asignaciones', icon: '📋' }
      ]
    },
    {
      title: 'Catálogos',
      items: [
        { name: 'Cursos', href: '/academica/cursos', icon: '📚' },
        { name: 'Carreras', href: '/academica/carreras', icon: '🎓' },
        { name: 'Periodos', href: '/academica/periodos', icon: '📆' },
        { name: 'Aulas', href: '/academica/aulas', icon: '🏫' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated) {
      router.push('/login')
      return
    }
    if (user && !hasRole('ACADEMICA')) {
      const roles = user.roles || []
      const rolPrincipal = roles[0]
      const dashboardRoutes: Record<string, string> = {
        'DOCENTE': '/docente/dashboard',
        'RRHH': '/rrhh/dashboard',
        'CONTABILIDAD': '/contabilidad/dashboard',
        'ADMINISTRACION': '/admin/dashboard'
      }
      const route = dashboardRoutes[rolPrincipal] || '/login'
      router.push(route)
      return
    }
    if (isAuthenticated && hasRole('ACADEMICA')) {
      loadDashboard()
    }
  }, [authLoading, isAuthenticated, user, hasRole, router])

  const loadDashboard = async () => {
    try {
      setLoading(true)
      const data = await academicaService.obtenerDashboard()
      setEstadisticas(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      }
    } finally {
      setLoading(false)
    }
  }

  if (authLoading || loading) {
    return (
      <Layout menuItems={menuItems}>
        <div className="flex items-center justify-center min-h-[60vh]">
          <div className="text-center">
            <div className="animate-spin rounded-full h-16 w-16 border-b-4 border-blue-600 mx-auto mb-4"></div>
            <p className="text-gray-600 font-medium">
              {authLoading ? 'Verificando autenticación...' : 'Cargando dashboard...'}
            </p>
          </div>
        </div>
      </Layout>
    )
  }

  const chartData = useMemo(() => {
    return [
      { name: 'Asistencias Pendientes', value: estadisticas.totalAsistenciasPendientes || 0 },
      { name: 'Permisos Pendientes', value: estadisticas.totalPermisosPendientes || 0 },
      { name: 'Cursos Activos', value: estadisticas.totalCursosActivos || 0 },
      { name: 'Horarios', value: estadisticas.totalHorarios || 0 },
      { name: 'Asignaciones Activas', value: estadisticas.totalAsignacionesActivas || 0 }
    ].filter(item => item.value > 0)
  }, [estadisticas])

  return (
    <Layout menuItems={menuItems}>
      <div className="max-w-7xl mx-auto">
        <div className="mb-8">
          <h1 className="text-4xl font-bold text-gray-900 mb-2">
            Dashboard Académico 📚
          </h1>
          <p className="text-gray-600 text-lg">Resumen de la gestión académica</p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-6 mb-8">
          <Card className="bg-gradient-to-br from-blue-500 to-blue-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-blue-100 text-sm font-medium mb-1">Asistencias Pendientes</p>
                <p className="text-4xl font-bold">{estadisticas.totalAsistenciasPendientes || 0}</p>
              </div>
              <span className="text-3xl">⏰</span>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-orange-500 to-orange-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-orange-100 text-sm font-medium mb-1">Permisos Pendientes</p>
                <p className="text-4xl font-bold">{estadisticas.totalPermisosPendientes || 0}</p>
              </div>
              <span className="text-3xl">📝</span>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-green-500 to-green-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-green-100 text-sm font-medium mb-1">Cursos Activos</p>
                <p className="text-4xl font-bold">{estadisticas.totalCursosActivos || 0}</p>
              </div>
              <span className="text-3xl">📚</span>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-purple-500 to-purple-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-purple-100 text-sm font-medium mb-1">Horarios</p>
                <p className="text-4xl font-bold">{estadisticas.totalHorarios || 0}</p>
              </div>
              <span className="text-3xl">📅</span>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-indigo-500 to-indigo-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-indigo-100 text-sm font-medium mb-1">Asignaciones Activas</p>
                <p className="text-4xl font-bold">{estadisticas.totalAsignacionesActivas || 0}</p>
              </div>
              <span className="text-3xl">📋</span>
            </div>
          </Card>
        </div>

        {chartData.length > 0 && (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <Card shadow="lg">
              <div className="mb-6 pb-4 border-b border-gray-200">
                <h3 className="text-xl font-bold text-gray-900">Resumen General</h3>
              </div>
              <PieChartComponent data={chartData} dataKey="value" />
            </Card>
            <Card shadow="lg">
              <div className="mb-6 pb-4 border-b border-gray-200">
                <h3 className="text-xl font-bold text-gray-900">Distribución</h3>
              </div>
              <BarChartComponent data={chartData} dataKey="value" color="#3B82F6" />
            </Card>
          </div>
        )}

        {Object.keys(estadisticas).length === 0 && (
          <Card className="text-center py-16">
            <div className="w-24 h-24 bg-gradient-to-br from-blue-100 to-purple-100 rounded-full flex items-center justify-center mx-auto mb-6">
              <span className="text-5xl">📊</span>
            </div>
            <h3 className="text-2xl font-bold text-gray-900 mb-3">
              No hay datos disponibles
            </h3>
            <p className="text-gray-500 text-lg">
              Las estadísticas aparecerán aquí cuando haya información disponible
            </p>
          </Card>
        )}
      </div>
    </Layout>
  )
}
