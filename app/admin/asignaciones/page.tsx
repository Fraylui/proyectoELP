'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Badge from '@/components/ui/Badge'
import Input from '@/components/ui/Input'
import Select from '@/components/ui/Select'
import Pagination from '@/components/ui/Pagination'
import ConfirmDialog from '@/components/ui/ConfirmDialog'
import adminService from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function AsignacionesPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [asignaciones, setAsignaciones] = useState<any[]>([])
  const [loading, setLoading] = useState(true)
  const [currentPage, setCurrentPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [showConfirmDialog, setShowConfirmDialog] = useState(false)
  const [selectedAsignacion, setSelectedAsignacion] = useState<any | null>(null)
  const [filters, setFilters] = useState({
    periodoId: '',
    docenteId: '',
    estado: ''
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
    loadAsignaciones()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage, filters])

  const loadAsignaciones = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerAsignaciones(
        currentPage,
        20,
        filters.periodoId ? parseInt(filters.periodoId) : undefined,
        filters.docenteId ? parseInt(filters.docenteId) : undefined,
        filters.estado || undefined
      )
      setAsignaciones(data.content || [])
      setTotalPages(data.totalPages || 0)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar asignaciones')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleCancelar = (asignacion: any) => {
    setSelectedAsignacion(asignacion)
    setShowConfirmDialog(true)
  }

  const handleConfirmCancelar = async () => {
    if (!selectedAsignacion) return

    try {
      await adminService.cancelarAsignacion(selectedAsignacion.id)
      toast.success('Asignación cancelada exitosamente')
      setShowConfirmDialog(false)
      loadAsignaciones()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al cancelar asignación')
    }
  }

  const columns = useMemo(() => [
    {
      key: 'periodoNombre',
      header: 'Periodo',
      render: (item: any) => <span className="font-medium">{item.periodoNombre || '-'}</span>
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
      key: 'fechaAsignacion',
      header: 'Fecha Asignación',
      render: (item: any) => (
        <span>{item.fechaAsignacion ? format(new Date(item.fechaAsignacion), 'dd/MM/yyyy') : '-'}</span>
      )
    },
    {
      key: 'estado',
      header: 'Estado',
      render: (item: any) => {
        const variants: Record<string, 'success' | 'warning' | 'error' | 'default'> = {
          'ACTIVA': 'success',
          'CANCELADA': 'error',
          'FINALIZADA': 'default'
        }
        return (
          <Badge variant={variants[item.estado] || 'default'} size="sm">
            {item.estado}
          </Badge>
        )
      }
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: any) => (
        item.estado === 'ACTIVA' ? (
          <Button
            variant="danger"
            size="sm"
            onClick={() => handleCancelar(item)}
          >
            Cancelar
          </Button>
        ) : null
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
          <h1 className="text-3xl font-bold text-gray-900">Asignaciones</h1>
          <p className="text-gray-600 mt-1">Gestión de asignaciones de cursos</p>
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
              label="ID Docente"
              type="number"
              value={filters.docenteId}
              onChange={(e) => setFilters({ ...filters, docenteId: e.target.value })}
              placeholder="Filtrar por docente..."
            />
            <Select
              label="Estado"
              value={filters.estado}
              onChange={(e) => setFilters({ ...filters, estado: e.target.value })}
              options={[
                { value: '', label: 'Todos' },
                { value: 'ACTIVA', label: 'Activa' },
                { value: 'CANCELADA', label: 'Cancelada' },
                { value: 'FINALIZADA', label: 'Finalizada' }
              ]}
            />
          </div>
        </Card>

        <Card>
          <Table
            data={asignaciones}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay asignaciones registradas"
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

        <ConfirmDialog
          isOpen={showConfirmDialog}
          onClose={() => setShowConfirmDialog(false)}
          onConfirm={handleConfirmCancelar}
          title="Cancelar Asignación"
          message={`¿Está seguro de cancelar la asignación del curso "${selectedAsignacion?.cursoNombre}" al docente "${selectedAsignacion?.docenteNombre}"?`}
          confirmText="Cancelar Asignación"
          cancelText="No Cancelar"
          variant="danger"
        />
      </div>
    </Layout>
  )
}
