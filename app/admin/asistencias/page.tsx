'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Modal from '@/components/ui/Modal'
import Input from '@/components/ui/Input'
import Select from '@/components/ui/Select'
import Badge from '@/components/ui/Badge'
import Pagination from '@/components/ui/Pagination'
import adminService from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function AsistenciasPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [asistencias, setAsistencias] = useState<any[]>([])
  const [loading, setLoading] = useState(true)
  const [currentPage, setCurrentPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [showModal, setShowModal] = useState(false)
  const [selectedAsistencia, setSelectedAsistencia] = useState<any | null>(null)
  const [formData, setFormData] = useState({
    estado: 'PRESENTE',
    observaciones: ''
  })
  const [filters, setFilters] = useState({
    fechaInicio: '',
    fechaFin: '',
    estado: ''
  })
  const [submitting, setSubmitting] = useState(false)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/admin/dashboard', icon: '🏠' }]
    },
    {
      title: 'Gestión',
      items: [
        { name: 'Asistencias', href: '/admin/asistencias', icon: '⏰' },
        { name: 'Permisos', href: '/admin/permisos', icon: '📝' },
        { name: 'Trámites', href: '/admin/tramites', icon: '📋' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('ADMINISTRACION')) {
      router.push('/login')
      return
    }
    loadAsistencias()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage, filters])

  const loadAsistencias = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerAsistencias(currentPage, 20, {
        fechaInicio: filters.fechaInicio || undefined,
        fechaFin: filters.fechaFin || undefined,
        estado: filters.estado || undefined
      })
      setAsistencias(data.content || [])
      setTotalPages(data.totalPages || 0)
      setTotalElements(data.totalElements || 0)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar asistencias')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleAjustar = (asistencia: any) => {
    setSelectedAsistencia(asistencia)
    setFormData({
      estado: asistencia.estado || 'PRESENTE',
      observaciones: ''
    })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!selectedAsistencia) return

    try {
      setSubmitting(true)
      await adminService.ajustarAsistencia(selectedAsistencia.id, formData)
      toast.success('Asistencia ajustada exitosamente')
      setShowModal(false)
      loadAsistencias()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al ajustar asistencia')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'fecha',
      header: 'Fecha',
      render: (item: any) => (
        <span>{item.fecha ? format(new Date(item.fecha), 'dd/MM/yyyy') : '-'}</span>
      )
    },
    {
      key: 'docenteNombre',
      header: 'Docente',
      render: (item: any) => <span className="font-medium">{item.docenteNombre || '-'}</span>
    },
    {
      key: 'cursoNombre',
      header: 'Curso',
      render: (item: any) => <span>{item.cursoNombre || '-'}</span>
    },
    {
      key: 'horaInicioProgramada',
      header: 'Hora Programada',
      render: (item: any) => <span>{item.horaInicioProgramada || '-'}</span>
    },
    {
      key: 'horaInicioReal',
      header: 'Hora Real',
      render: (item: any) => <span>{item.horaInicioReal || '-'}</span>
    },
    {
      key: 'estado',
      header: 'Estado',
      render: (item: any) => {
        const variants: Record<string, 'success' | 'warning' | 'error' | 'default'> = {
          'PRESENTE': 'success',
          'TARDE': 'warning',
          'FALTA': 'error',
          'JUSTIFICADA': 'info'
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
        <Button
          variant="secondary"
          size="sm"
          onClick={() => handleAjustar(item)}
        >
          Ajustar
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
          <h1 className="text-3xl font-bold text-gray-900">Asistencias</h1>
          <p className="text-gray-600 mt-1">Gestión de asistencias</p>
        </div>

        <Card className="mb-6">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <Input
              label="Fecha Inicio"
              type="date"
              value={filters.fechaInicio}
              onChange={(e) => setFilters({ ...filters, fechaInicio: e.target.value })}
            />
            <Input
              label="Fecha Fin"
              type="date"
              value={filters.fechaFin}
              onChange={(e) => setFilters({ ...filters, fechaFin: e.target.value })}
            />
            <Select
              label="Estado"
              value={filters.estado}
              onChange={(e) => setFilters({ ...filters, estado: e.target.value })}
              options={[
                { value: '', label: 'Todos' },
                { value: 'PRESENTE', label: 'Presente' },
                { value: 'TARDE', label: 'Tarde' },
                { value: 'FALTA', label: 'Falta' },
                { value: 'JUSTIFICADA', label: 'Justificada' }
              ]}
            />
          </div>
        </Card>

        <Card>
          <Table
            data={asistencias}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay asistencias registradas"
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

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title="Ajustar Asistencia"
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting}>
                Guardar
              </Button>
            </>
          }
        >
          {selectedAsistencia && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 mb-1">Docente</p>
                <p className="text-gray-900 font-medium">{selectedAsistencia.docenteNombre}</p>
              </div>
              <div>
                <p className="text-sm text-gray-600 mb-1">Fecha</p>
                <p className="text-gray-900">{format(new Date(selectedAsistencia.fecha), 'dd/MM/yyyy')}</p>
              </div>
              <Select
                label="Estado"
                value={formData.estado}
                onChange={(e) => setFormData({ ...formData, estado: e.target.value })}
                options={[
                  { value: 'PRESENTE', label: 'Presente' },
                  { value: 'TARDE', label: 'Tarde' },
                  { value: 'FALTA', label: 'Falta' },
                  { value: 'JUSTIFICADA', label: 'Justificada' }
                ]}
                required
              />
              <Input
                label="Observaciones"
                value={formData.observaciones}
                onChange={(e) => setFormData({ ...formData, observaciones: e.target.value })}
              />
            </div>
          )}
        </Modal>
      </div>
    </Layout>
  )
}
