'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Badge from '@/components/ui/Badge'
import Input from '@/components/ui/Input'
import Pagination from '@/components/ui/Pagination'
import adminService from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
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
  const [horarios, setHorarios] = useState<any[]>([])
  const [loading, setLoading] = useState(true)
  const [currentPage, setCurrentPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [filters, setFilters] = useState({
    periodoId: '',
    cursoId: '',
    docenteId: ''
  })

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/admin/dashboard', icon: '🏠' }]
    },
    {
      title: 'Académico',
      items: [
        { name: 'Horarios', href: '/admin/horarios', icon: '📅' },
        { name: 'Asignaciones', href: '/admin/asignaciones', icon: '📋' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('ADMINISTRACION')) {
      router.push('/login')
      return
    }
    loadHorarios()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage, filters])

  const loadHorarios = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerHorarios(
        currentPage,
        20,
        filters.periodoId ? parseInt(filters.periodoId) : undefined,
        filters.cursoId ? parseInt(filters.cursoId) : undefined,
        filters.docenteId ? parseInt(filters.docenteId) : undefined
      )
      setHorarios(data.content || [])
      setTotalPages(data.totalPages || 0)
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

  const handleEliminar = async (id: number) => {
    if (!confirm('¿Está seguro de eliminar este horario?')) return

    try {
      await adminService.eliminarHorario(id)
      toast.success('Horario eliminado exitosamente')
      loadHorarios()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al eliminar horario')
    }
  }

  const columns = useMemo(() => [
    {
      key: 'diaSemana',
      header: 'Día',
      render: (item: any) => (
        <span className="font-medium">{DIAS_SEMANA[item.diaSemana] || item.diaSemana}</span>
      )
    },
    {
      key: 'horaInicio',
      header: 'Hora Inicio',
      render: (item: any) => <span>{item.horaInicio || '-'}</span>
    },
    {
      key: 'horaFin',
      header: 'Hora Fin',
      render: (item: any) => <span>{item.horaFin || '-'}</span>
    },
    {
      key: 'cursoNombre',
      header: 'Curso',
      render: (item: any) => <span>{item.cursoNombre || '-'}</span>
    },
    {
      key: 'docenteNombre',
      header: 'Docente',
      render: (item: any) => <span>{item.docenteNombre || '-'}</span>
    },
    {
      key: 'aulaNombre',
      header: 'Aula',
      render: (item: any) => <span>{item.aulaNombre || '-'}</span>
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: any) => (
        <Button
          variant="danger"
          size="sm"
          onClick={() => handleEliminar(item.id)}
        >
          Eliminar
        </Button>
      )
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
          <p className="text-gray-600 mt-1">Gestión de horarios</p>
        </div>

        <Card className="mb-6">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <Input
              label="ID Periodo"
              type="number"
              value={filters.periodoId}
              onChange={(e) => setFilters({ ...filters, periodoId: e.target.value })}
              placeholder="Filtrar por periodo..."
            />
            <Input
              label="ID Curso"
              type="number"
              value={filters.cursoId}
              onChange={(e) => setFilters({ ...filters, cursoId: e.target.value })}
              placeholder="Filtrar por curso..."
            />
            <Input
              label="ID Docente"
              type="number"
              value={filters.docenteId}
              onChange={(e) => setFilters({ ...filters, docenteId: e.target.value })}
              placeholder="Filtrar por docente..."
            />
          </div>
        </Card>

        <Card>
          <Table
            data={horarios}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay horarios registrados"
          />
          {totalPages > 1 && (
            <div className="mt-4">
              <Pagination
                currentPage={currentPage + 1}
                totalPages={totalPages}
                onPageChange={(page) => setCurrentPage(page - 1)}
              />
            </div>
          )}
        </Card>
      </div>
    </Layout>
  )
}
