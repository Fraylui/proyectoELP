'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Badge from '@/components/ui/Badge'
import { BarChartComponent, PieChartComponent } from '@/components/ui/Charts'
import docenteService from '@/lib/api/docenteService'
import { Docente, Asistencia } from '@/types'
import { useAuth } from '@/contexts/AuthContext'
import { format, subDays } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function DocenteDashboard() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, user, hasRole } = useAuth()
  const [docente, setDocente] = useState<Docente | null>(null)
  const [asistenciasHoy, setAsistenciasHoy] = useState<Asistencia[]>([])
  const [asistenciasSemana, setAsistenciasSemana] = useState<Asistencia[]>([])
  const [loading, setLoading] = useState(true)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [
        { name: 'Dashboard', href: '/docente/dashboard', icon: '🏠' }
      ]
    },
    {
      title: 'Actividades',
      items: [
        { name: 'Horarios', href: '/docente/horarios', icon: '📅' },
        { name: 'Asistencias', href: '/docente/asistencias', icon: '⏰' }
      ]
    },
    {
      title: 'Documentos y Pagos',
      items: [
        { name: 'Documentos', href: '/docente/documentos', icon: '📄' },
        { name: 'Pagos', href: '/docente/pagos', icon: '💰' }
      ]
    },
    {
      title: 'Solicitudes',
      items: [
        { name: 'Permisos', href: '/docente/permisos', icon: '📝' },
        { name: 'Trámites', href: '/docente/tramites', icon: '📋' }
      ]
    },
    {
      title: 'Mi Cuenta',
      items: [
        { name: 'Perfil', href: '/docente/perfil', icon: '👤' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated) {
      router.push('/login')
      return
    }
    if (user && !hasRole('DOCENTE')) {
      const roles = user.roles || []
      const rolPrincipal = roles[0]
      const dashboardRoutes: Record<string, string> = {
        'ACADEMICA': '/academica/dashboard',
        'RRHH': '/rrhh/dashboard',
        'CONTABILIDAD': '/contabilidad/dashboard',
        'ADMINISTRACION': '/admin/dashboard'
      }
      const route = dashboardRoutes[rolPrincipal] || '/login'
      router.push(route)
      return
    }
    if (isAuthenticated && hasRole('DOCENTE')) {
      loadData()
    }
  }, [authLoading, isAuthenticated, user, hasRole, router])

  const loadData = async () => {
    try {
      setLoading(true)
      const perfil = await docenteService.obtenerPerfil()
      setDocente(perfil)

      const hoy = new Date().toISOString().split('T')[0]
      const hace7Dias = format(subDays(new Date(), 7), 'yyyy-MM-dd')
      
      const [asistenciasHoyData, asistenciasSemanaData] = await Promise.all([
        docenteService.obtenerAsistencias(hoy, hoy),
        docenteService.obtenerAsistencias(hace7Dias, hoy)
      ])
      
      setAsistenciasHoy(asistenciasHoyData || [])
      setAsistenciasSemana(asistenciasSemanaData || [])
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        setAsistenciasHoy([])
        setAsistenciasSemana([])
      }
    } finally {
      setLoading(false)
    }
  }

  const asistenciasPorEstado = useMemo(() => {
    return asistenciasSemana.reduce((acc, asistencia) => {
      const estado = asistencia.estado
      acc[estado] = (acc[estado] || 0) + 1
      return acc
    }, {} as Record<string, number>)
  }, [asistenciasSemana])

  const chartDataAsistencias = useMemo(() => {
    return Object.entries(asistenciasPorEstado).map(([name, value]) => ({
      name,
      value
    }))
  }, [asistenciasPorEstado])

  const asistenciasPorDia = useMemo(() => {
    return asistenciasSemana.reduce((acc, asistencia) => {
      const dia = format(new Date(asistencia.fecha), 'dd/MM')
      acc[dia] = (acc[dia] || 0) + 1
      return acc
    }, {} as Record<string, number>)
  }, [asistenciasSemana])

  const chartDataDiario = useMemo(() => {
    return Object.entries(asistenciasPorDia)
      .sort((a, b) => a[0].localeCompare(b[0]))
      .slice(-7)
      .map(([name, value]) => ({ name, value: value, asistencias: value }))
  }, [asistenciasPorDia])

  if (authLoading || loading) {
    return (
      <Layout menuItems={menuItems}>
        <div className="flex items-center justify-center min-h-[60vh]">
          <div className="text-center">
            <div className="animate-spin rounded-full h-16 w-16 border-b-4 border-blue-600 mx-auto mb-4"></div>
            <p className="text-gray-600 font-medium">
              {authLoading ? 'Verificando autenticación...' : 'Cargando tu dashboard...'}
            </p>
          </div>
        </div>
      </Layout>
    )
  }

  const totalPresentes = asistenciasSemana.filter(a => a.estado === 'PRESENTE').length
  const totalFaltas = asistenciasSemana.filter(a => a.estado === 'FALTA').length
  const totalTardes = asistenciasSemana.filter(a => a.estado === 'TARDE').length
  const porcentajeAsistencia = asistenciasSemana.length > 0 
    ? (totalPresentes / asistenciasSemana.length) * 100 
    : 0

  return (
    <Layout menuItems={menuItems}>
      <div className="max-w-7xl mx-auto">
        <div className="mb-8">
          <h1 className="text-4xl font-bold text-gray-900 mb-2">
            ¡Bienvenido, {docente?.nombreCompleto?.split(' ')[0] || 'Docente'}! 👋
          </h1>
          <p className="text-gray-600 text-lg">Aquí está el resumen de tu actividad académica</p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <Card className="bg-gradient-to-br from-blue-500 to-blue-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-blue-100 text-sm font-medium mb-1">Asistencias Hoy</p>
                <p className="text-4xl font-bold">{asistenciasHoy.length}</p>
              </div>
              <span className="text-3xl">📅</span>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-green-500 to-green-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-green-100 text-sm font-medium mb-1">Presentes</p>
                <p className="text-4xl font-bold">{totalPresentes}</p>
                {asistenciasSemana.length > 0 && (
                  <p className="text-green-100 text-xs mt-1">
                    {porcentajeAsistencia.toFixed(1)}% de asistencia
                  </p>
                )}
              </div>
              <span className="text-3xl">✓</span>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-purple-500 to-purple-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-purple-100 text-sm font-medium mb-1">Total Semana</p>
                <p className="text-4xl font-bold">{asistenciasSemana.length}</p>
              </div>
              <span className="text-3xl">📊</span>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-orange-500 to-orange-600 text-white border-0 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-orange-100 text-sm font-medium mb-1">Estado</p>
                <p className="text-2xl font-bold">
                  {asistenciasHoy.length > 0 ? 'Activo' : 'Sin clases'}
                </p>
              </div>
              <span className="text-3xl">⏰</span>
            </div>
          </Card>
        </div>

        {asistenciasHoy.length > 0 && (
          <Card className="mb-8" shadow="lg">
            <div className="mb-6 pb-4 border-b border-gray-200">
              <h2 className="text-2xl font-bold text-gray-900">Clases de Hoy</h2>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {asistenciasHoy.map((asistencia) => (
                <div 
                  key={asistencia.id} 
                  className={`p-5 rounded-xl border-2 ${
                    asistencia.estado === 'PRESENTE' 
                      ? 'bg-green-50 border-green-300' 
                      : asistencia.estado === 'TARDE'
                      ? 'bg-yellow-50 border-yellow-300'
                      : 'bg-red-50 border-red-300'
                  }`}
                >
                  <div className="flex items-start justify-between">
                    <div>
                      <h3 className="font-bold text-gray-900 text-lg mb-2">
                        {asistencia.cursoNombre}
                      </h3>
                      <p className="text-sm text-gray-600">
                        {format(new Date(asistencia.fecha), 'dd/MM/yyyy')}
                      </p>
                    </div>
                    <Badge 
                      variant={asistencia.estado === 'PRESENTE' ? 'success' : asistencia.estado === 'TARDE' ? 'warning' : 'error'}
                    >
                      {asistencia.estado}
                    </Badge>
                  </div>
                </div>
              ))}
            </div>
          </Card>
        )}

        {chartDataAsistencias.length > 0 && (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <Card shadow="lg">
              <div className="mb-6 pb-4 border-b border-gray-200">
                <h3 className="text-xl font-bold text-gray-900">Asistencias por Estado</h3>
              </div>
              <PieChartComponent data={chartDataAsistencias} dataKey="value" />
            </Card>
            <Card shadow="lg">
              <div className="mb-6 pb-4 border-b border-gray-200">
                <h3 className="text-xl font-bold text-gray-900">Asistencias Diarias</h3>
              </div>
              <BarChartComponent data={chartDataDiario} dataKey="asistencias" color="#10B981" />
            </Card>
          </div>
        )}

        {asistenciasHoy.length === 0 && asistenciasSemana.length === 0 && (
          <Card className="text-center py-16">
            <div className="w-24 h-24 bg-gradient-to-br from-blue-100 to-purple-100 rounded-full flex items-center justify-center mx-auto mb-6">
              <span className="text-5xl">📋</span>
            </div>
            <h3 className="text-2xl font-bold text-gray-900 mb-3">
              No hay asistencias registradas
            </h3>
            <p className="text-gray-500 text-lg">
              Tu actividad académica aparecerá aquí cuando tengas clases asignadas
            </p>
          </Card>
        )}
      </div>
    </Layout>
  )
}
