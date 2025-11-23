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

export default function PermisosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [permisos, setPermisos] = useState<any[]>([])
  const [loading, setLoading] = useState(true)
  const [currentPage, setCurrentPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [showModal, setShowModal] = useState(false)
  const [selectedPermiso, setSelectedPermiso] = useState<any | null>(null)
  const [formData, setFormData] = useState({
    estado: 'PENDIENTE',
    observaciones: ''
  })
  const [filters, setFilters] = useState({
    estado: '',
    fechaInicio: '',
    fechaFin: ''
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
    loadPermisos()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage, filters])

  const loadPermisos = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerPermisos(currentPage, 20, {
        estado: filters.estado || undefined,
        fechaInicio: filters.fechaInicio || undefined,
        fechaFin: filters.fechaFin || undefined
      })
      setPermisos(data.content || [])
      setTotalPages(data.totalPages || 0)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar permisos')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleCambiarEstado = (permiso: any) => {
    setSelectedPermiso(permiso)
    setFormData({
      estado: permiso.estado || 'PENDIENTE',
      observaciones: ''
    })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!selectedPermiso) return

    try {
      setSubmitting(true)
      await adminService.cambiarEstadoPermiso(selectedPermiso.id, formData.estado, formData.observaciones || undefined)
      toast.success('Estado del permiso actualizado exitosamente')
      setShowModal(false)
      loadPermisos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al actualizar permiso')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'docenteNombre',
      header: 'Docente',
      render: (item: any) => <span className="font-medium">{item.docenteNombre || '-'}</span>
    },
    {
      key: 'fechaInicio',
      header: 'Fecha Inicio',
      render: (item: any) => (
        <span>{item.fechaInicio ? format(new Date(item.fechaInicio), 'dd/MM/yyyy') : '-'}</span>
      )
    },
    {
      key: 'fechaFin',
      header: 'Fecha Fin',
      render: (item: any) => (
        <span>{item.fechaFin ? format(new Date(item.fechaFin), 'dd/MM/yyyy') : '-'}</span>
      )
    },
    {
      key: 'motivo',
      header: 'Motivo',
      render: (item: any) => <span className="max-w-xs truncate">{item.motivo || '-'}</span>
    },
    {
      key: 'estado',
      header: 'Estado',
      render: (item: any) => {
        const variants: Record<string, 'success' | 'warning' | 'error'> = {
          'APROBADO': 'success',
          'PENDIENTE': 'warning',
          'RECHAZADO': 'error'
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
          onClick={() => handleCambiarEstado(item)}
        >
          Cambiar Estado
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
          <h1 className="text-3xl font-bold text-gray-900">Permisos</h1>
          <p className="text-gray-600 mt-1">Gestión de permisos</p>
        </div>

        <Card className="mb-6">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <Select
              label="Estado"
              value={filters.estado}
              onChange={(e) => setFilters({ ...filters, estado: e.target.value })}
              options={[
                { value: '', label: 'Todos' },
                { value: 'PENDIENTE', label: 'Pendiente' },
                { value: 'APROBADO', label: 'Aprobado' },
                { value: 'RECHAZADO', label: 'Rechazado' }
              ]}
            />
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
          </div>
        </Card>

        <Card>
          <Table
            data={permisos}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay permisos registrados"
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
          title="Cambiar Estado del Permiso"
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
          {selectedPermiso && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 mb-1">Docente</p>
                <p className="text-gray-900 font-medium">{selectedPermiso.docenteNombre}</p>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <p className="text-sm text-gray-600 mb-1">Fecha Inicio</p>
                  <p className="text-gray-900">{format(new Date(selectedPermiso.fechaInicio), 'dd/MM/yyyy')}</p>
                </div>
                <div>
                  <p className="text-sm text-gray-600 mb-1">Fecha Fin</p>
                  <p className="text-gray-900">{format(new Date(selectedPermiso.fechaFin), 'dd/MM/yyyy')}</p>
                </div>
              </div>
              <div>
                <p className="text-sm text-gray-600 mb-1">Motivo</p>
                <p className="text-gray-900">{selectedPermiso.motivo}</p>
              </div>
              <Select
                label="Estado"
                value={formData.estado}
                onChange={(e) => setFormData({ ...formData, estado: e.target.value })}
                options={[
                  { value: 'PENDIENTE', label: 'Pendiente' },
                  { value: 'APROBADO', label: 'Aprobado' },
                  { value: 'RECHAZADO', label: 'Rechazado' }
                ]}
                required
              />
              <Input
                label="Observaciones (opcional)"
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
