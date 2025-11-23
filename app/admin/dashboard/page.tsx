'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Badge from '@/components/ui/Badge'
import { BarChartComponent, PieChartComponent } from '@/components/ui/Charts'
import adminService, { DashboardStats } from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { MenuSection } from '@/components/layout/Sidebar'

export default function AdminDashboard() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, user, hasRole } = useAuth()
  const toast = useToast()
  const [stats, setStats] = useState<DashboardStats | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    if (authLoading) return

    if (!isAuthenticated) {
      router.push('/login')
      return
    }

    if (user && !hasRole('ADMINISTRACION')) {
      const roles = user.roles || []
      const rolPrincipal = roles[0]
      const dashboardRoutes: Record<string, string> = {
        'DOCENTE': '/docente/dashboard',
        'ACADEMICA': '/academica/dashboard',
        'RRHH': '/rrhh/dashboard',
        'CONTABILIDAD': '/contabilidad/dashboard',
      }
      const route = dashboardRoutes[rolPrincipal] || '/login'
      router.push(route)
      return
    }

    if (isAuthenticated && hasRole('ADMINISTRACION')) {
      loadDashboard()
    }
  }, [authLoading, isAuthenticated, user, hasRole, router])

  const loadDashboard = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerDashboard()
      setStats(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar el dashboard')
      }
    } finally {
      setLoading(false)
    }
  }

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [
        { name: 'Dashboard', href: '/admin/dashboard', icon: '🏠' }
      ]
    },
    {
      title: 'Gestión',
      items: [
        { name: 'Usuarios', href: '/admin/usuarios', icon: '👥' },
        { name: 'Docentes', href: '/admin/docentes', icon: '👨‍🏫' },
        { name: 'Cursos', href: '/admin/cursos', icon: '📚' },
        { name: 'Carreras', href: '/admin/carreras', icon: '🎓' }
      ]
    },
    {
      title: 'Académico',
      items: [
        { name: 'Asistencias', href: '/admin/asistencias', icon: '⏰' },
        { name: 'Permisos', href: '/admin/permisos', icon: '📝' },
        { name: 'Trámites', href: '/admin/tramites', icon: '📋' },
        { name: 'Horarios', href: '/admin/horarios', icon: '📅' },
        { name: 'Asignaciones', href: '/admin/asignaciones', icon: '📋' }
      ]
    },
    {
      title: 'Configuración',
      items: [
        { name: 'Periodos', href: '/admin/periodos', icon: '📅' },
        { name: 'Ciclos', href: '/admin/ciclos', icon: '🔄' },
        { name: 'Aulas', href: '/admin/aulas', icon: '🏫' },
        { name: 'Pagos', href: '/admin/pagos', icon: '💰' },
        { name: 'Configuración', href: '/admin/configuracion', icon: '⚙️' },
        { name: 'Auditoría', href: '/admin/auditoria', icon: '📊' }
      ]
    }
  ], [])

  const chartDataUsuariosPorRol = useMemo(() => {
    if (!stats?.usuariosPorRol) return []
    return Object.entries(stats.usuariosPorRol).map(([name, value]) => ({
      name,
      value: Number(value)
    }))
  }, [stats?.usuariosPorRol])

  const chartDataCursosPorCarrera = useMemo(() => {
    if (!stats?.cursosPorCarrera) return []
    return Object.entries(stats.cursosPorCarrera).map(([name, value]) => ({
      name,
      value: Number(value)
    }))
  }, [stats?.cursosPorCarrera])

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

  return (
    <Layout menuItems={menuItems}>
      <div className="max-w-7xl mx-auto">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-4xl font-bold text-gray-900 mb-2">
            Dashboard Administrativo
          </h1>
          <p className="text-gray-600 text-lg">
            Resumen general del sistema
          </p>
        </div>

        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <Card className="bg-gradient-to-br from-blue-500 to-blue-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-blue-100 text-sm font-medium mb-1">Total Usuarios</p>
                <p className="text-4xl font-bold">{stats?.totalUsuarios || 0}</p>
                <p className="text-blue-100 text-xs mt-1">
                  {stats?.usuariosActivos || 0} activos
                </p>
              </div>
              <div className="w-16 h-16 bg-white/20 rounded-full flex items-center justify-center backdrop-blur-sm">
                <span className="text-3xl">👥</span>
              </div>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-green-500 to-green-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-green-100 text-sm font-medium mb-1">Total Docentes</p>
                <p className="text-4xl font-bold">{stats?.totalDocentes || 0}</p>
                <p className="text-green-100 text-xs mt-1">
                  {stats?.docentesActivos || 0} activos
                </p>
              </div>
              <div className="w-16 h-16 bg-white/20 rounded-full flex items-center justify-center backdrop-blur-sm">
                <span className="text-3xl">👨‍🏫</span>
              </div>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-purple-500 to-purple-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-purple-100 text-sm font-medium mb-1">Total Cursos</p>
                <p className="text-4xl font-bold">{stats?.totalCursos || 0}</p>
                <p className="text-purple-100 text-xs mt-1">
                  {stats?.cursosActivos || 0} activos
                </p>
              </div>
              <div className="w-16 h-16 bg-white/20 rounded-full flex items-center justify-center backdrop-blur-sm">
                <span className="text-3xl">📚</span>
              </div>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-orange-500 to-orange-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-orange-100 text-sm font-medium mb-1">Total Carreras</p>
                <p className="text-4xl font-bold">{stats?.totalCarreras || 0}</p>
                <p className="text-orange-100 text-xs mt-1">
                  {stats?.carrerasActivas || 0} activas
                </p>
              </div>
              <div className="w-16 h-16 bg-white/20 rounded-full flex items-center justify-center backdrop-blur-sm">
                <span className="text-3xl">🎓</span>
              </div>
            </div>
          </Card>
        </div>

        {/* Charts */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {chartDataUsuariosPorRol.length > 0 && (
            <Card shadow="lg">
              <div className="mb-6 pb-4 border-b border-gray-200">
                <h3 className="text-xl font-bold text-gray-900">Usuarios por Rol</h3>
                <p className="text-sm text-gray-500">Distribución de usuarios en el sistema</p>
              </div>
              <PieChartComponent
                data={chartDataUsuariosPorRol}
                dataKey="value"
              />
            </Card>
          )}

          {chartDataCursosPorCarrera.length > 0 && (
            <Card shadow="lg">
              <div className="mb-6 pb-4 border-b border-gray-200">
                <h3 className="text-xl font-bold text-gray-900">Cursos por Carrera</h3>
                <p className="text-sm text-gray-500">Distribución de cursos</p>
              </div>
              <BarChartComponent
                data={chartDataCursosPorCarrera}
                dataKey="value"
                color="#8b5cf6"
              />
            </Card>
          )}
        </div>

        {/* Empty State */}
        {(!stats || (chartDataUsuariosPorRol.length === 0 && chartDataCursosPorCarrera.length === 0)) && (
          <Card className="text-center py-16">
            <div className="w-24 h-24 bg-gradient-to-br from-blue-100 to-purple-100 rounded-full flex items-center justify-center mx-auto mb-6">
              <span className="text-5xl">📊</span>
            </div>
            <h3 className="text-2xl font-bold text-gray-900 mb-3">
              No hay datos disponibles
            </h3>
            <p className="text-gray-500 text-lg">
              Los gráficos aparecerán cuando haya datos en el sistema
            </p>
          </Card>
        )}
      </div>
    </Layout>
  )
}
