'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Badge from '@/components/ui/Badge'
import docenteService from '@/lib/api/docenteService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Horario } from '@/types'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

const DIAS_SEMANA: Record<string, string> = {
  'MONDAY': 'Lunes',
  'TUESDAY': 'Martes',
  'WEDNESDAY': 'Miércoles',
  'THURSDAY': 'Jueves',
  'FRIDAY': 'Viernes',
  'SATURDAY': 'Sábado',
  'SUNDAY': 'Domingo'
}

export default function HorariosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [horarios, setHorarios] = useState<Horario[]>([])
  const [horariosHoy, setHorariosHoy] = useState<Horario[]>([])
  const [loading, setLoading] = useState(true)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/docente/dashboard', icon: '🏠' }]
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
    if (!isAuthenticated || !hasRole('DOCENTE')) {
      router.push('/login')
      return
    }
    loadHorarios()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadHorarios = async () => {
    try {
      setLoading(true)
      const [horariosData, hoyData] = await Promise.all([
        docenteService.obtenerHorarios(),
        docenteService.obtenerHorariosHoy()
      ])
      setHorarios(horariosData)
      setHorariosHoy(hoyData)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar horarios')
      }
    } finally {
      setLoading(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'diaSemana',
      header: 'Día',
      render: (item: Horario) => (
        <span className="font-medium">{DIAS_SEMANA[item.diaSemana] || item.diaSemana}</span>
      )
    },
    {
      key: 'horaInicio',
      header: 'Hora Inicio',
      render: (item: Horario) => <span>{item.horaInicio || '-'}</span>
    },
    {
      key: 'horaFin',
      header: 'Hora Fin',
      render: (item: Horario) => <span>{item.horaFin || '-'}</span>
    },
    {
      key: 'cursoNombre',
      header: 'Curso',
      render: (item: Horario) => <span>{item.cursoNombre || '-'}</span>
    },
    {
      key: 'aulaNombre',
      header: 'Aula',
      render: (item: Horario) => <span>{item.aulaNombre || '-'}</span>
    }
  ], [])

  if (authLoading || loading) {
    return (
      <Layout menuItems={menuItems}>
        <div className="flex items-center justify-center min-h-[60vh]">
          <div className="animate-spin rounded-full h-12 w-12 border-b-4 border-blue-600"></div>
        </div>
      </Layout>
    )
  }

  return (
    <Layout menuItems={menuItems}>
      <div className="max-w-7xl mx-auto">
        <div className="mb-6">
          <h1 className="text-3xl font-bold text-gray-900">Horarios</h1>
          <p className="text-gray-600 mt-1">Mis horarios de clases</p>
        </div>

        {horariosHoy.length > 0 && (
          <Card className="mb-6" shadow="lg">
            <div className="mb-4 pb-4 border-b border-gray-200">
              <h2 className="text-xl font-bold text-gray-900">Horarios de Hoy</h2>
            </div>
            <Table
              data={horariosHoy}
              columns={columns}
              keyExtractor={(item) => item.id}
              emptyMessage="No tienes clases hoy"
            />
          </Card>
        )}

        <Card shadow="lg">
          <div className="mb-4 pb-4 border-b border-gray-200">
            <h2 className="text-xl font-bold text-gray-900">Todos los Horarios</h2>
          </div>
          <Table
            data={horarios}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No tienes horarios asignados"
          />
        </Card>
      </div>
    </Layout>
  )
}
