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

export default function TramitesPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [tramites, setTramites] = useState<any[]>([])
  const [loading, setLoading] = useState(true)
  const [currentPage, setCurrentPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [showModal, setShowModal] = useState(false)
  const [showDetalleModal, setShowDetalleModal] = useState(false)
  const [selectedTramite, setSelectedTramite] = useState<any | null>(null)
  const [formData, setFormData] = useState({
    estado: 'PENDIENTE',
    observaciones: ''
  })
  const [filters, setFilters] = useState({
    estado: '',
    tipoTramite: ''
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
    loadTramites()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage, filters])

  const loadTramites = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerTramites(currentPage, 20, {
        estado: filters.estado || undefined,
        tipoTramite: filters.tipoTramite || undefined
      })
      setTramites(data.content || [])
      setTotalPages(data.totalPages || 0)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar trámites')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleViewDetalle = async (tramite: any) => {
    try {
      const detalle = await adminService.obtenerTramite(tramite.id)
      setSelectedTramite(detalle)
      setShowDetalleModal(true)
    } catch (error) {
      toast.error('Error al cargar detalle del trámite')
    }
  }

  const handleCambiarEstado = (tramite: any) => {
    setSelectedTramite(tramite)
    setFormData({
      estado: tramite.estado || 'PENDIENTE',
      observaciones: ''
    })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!selectedTramite) return

    try {
      setSubmitting(true)
      await adminService.cambiarEstadoTramite(selectedTramite.id, formData.estado, formData.observaciones || undefined)
      toast.success('Estado del trámite actualizado exitosamente')
      setShowModal(false)
      loadTramites()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al actualizar trámite')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'tipoTramite',
      header: 'Tipo',
      render: (item: any) => <span className="font-medium">{item.tipoTramite}</span>
    },
    {
      key: 'descripcion',
      header: 'Descripción',
      render: (item: any) => <span className="max-w-xs truncate">{item.descripcion}</span>
    },
    {
      key: 'prioridad',
      header: 'Prioridad',
      render: (item: any) => {
        const variants: Record<string, 'success' | 'warning' | 'error'> = {
          'ALTA': 'error',
          'MEDIA': 'warning',
          'BAJA': 'success'
        }
        return (
          <Badge variant={variants[item.prioridad] || 'default'} size="sm">
            {item.prioridad}
          </Badge>
        )
      }
    },
    {
      key: 'estado',
      header: 'Estado',
      render: (item: any) => {
        const variants: Record<string, 'success' | 'warning' | 'error' | 'default'> = {
          'COMPLETADO': 'success',
          'EN_PROCESO': 'warning',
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
      key: 'fechaCreacion',
      header: 'Fecha',
      render: (item: any) => (
        <span>{item.fechaCreacion ? format(new Date(item.fechaCreacion), 'dd/MM/yyyy') : '-'}</span>
      )
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: any) => (
        <div className="flex gap-2">
          <Button
            variant="secondary"
            size="sm"
            onClick={() => handleViewDetalle(item)}
          >
            Ver Detalle
          </Button>
          <Button
            variant="primary"
            size="sm"
            onClick={() => handleCambiarEstado(item)}
          >
            Cambiar Estado
          </Button>
        </div>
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
          <h1 className="text-3xl font-bold text-gray-900">Trámites</h1>
          <p className="text-gray-600 mt-1">Gestión de trámites</p>
        </div>

        <Card className="mb-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <Select
              label="Estado"
              value={filters.estado}
              onChange={(e) => setFilters({ ...filters, estado: e.target.value })}
              options={[
                { value: '', label: 'Todos' },
                { value: 'PENDIENTE', label: 'Pendiente' },
                { value: 'EN_PROCESO', label: 'En Proceso' },
                { value: 'COMPLETADO', label: 'Completado' },
                { value: 'RECHAZADO', label: 'Rechazado' }
              ]}
            />
            <Input
              label="Tipo de Trámite"
              value={filters.tipoTramite}
              onChange={(e) => setFilters({ ...filters, tipoTramite: e.target.value })}
              placeholder="Filtrar por tipo..."
            />
          </div>
        </Card>

        <Card>
          <Table
            data={tramites}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay trámites registrados"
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
          title="Cambiar Estado del Trámite"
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
          {selectedTramite && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 mb-1">Tipo de Trámite</p>
                <p className="text-gray-900 font-medium">{selectedTramite.tipoTramite}</p>
              </div>
              <div>
                <p className="text-sm text-gray-600 mb-1">Descripción</p>
                <p className="text-gray-900">{selectedTramite.descripcion}</p>
              </div>
              <Select
                label="Estado"
                value={formData.estado}
                onChange={(e) => setFormData({ ...formData, estado: e.target.value })}
                options={[
                  { value: 'PENDIENTE', label: 'Pendiente' },
                  { value: 'EN_PROCESO', label: 'En Proceso' },
                  { value: 'COMPLETADO', label: 'Completado' },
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

        <Modal
          isOpen={showDetalleModal}
          onClose={() => setShowDetalleModal(false)}
          title={`Detalle del Trámite: ${selectedTramite?.tipoTramite}`}
          size="lg"
        >
          {selectedTramite && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 mb-1">Descripción</p>
                <p className="text-gray-900">{selectedTramite.descripcion}</p>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <p className="text-sm text-gray-600 mb-1">Estado</p>
                  <Badge variant={selectedTramite.estado === 'COMPLETADO' ? 'success' : 'warning'}>
                    {selectedTramite.estado}
                  </Badge>
                </div>
                <div>
                  <p className="text-sm text-gray-600 mb-1">Prioridad</p>
                  <Badge variant={selectedTramite.prioridad === 'ALTA' ? 'error' : 'warning'}>
                    {selectedTramite.prioridad}
                  </Badge>
                </div>
                <div>
                  <p className="text-sm text-gray-600 mb-1">Fecha de Creación</p>
                  <p className="text-gray-900">
                    {selectedTramite.fechaCreacion ? format(new Date(selectedTramite.fechaCreacion), 'dd/MM/yyyy HH:mm') : '-'}
                  </p>
                </div>
                {selectedTramite.fechaActualizacion && (
                  <div>
                    <p className="text-sm text-gray-600 mb-1">Última Actualización</p>
                    <p className="text-gray-900">
                      {format(new Date(selectedTramite.fechaActualizacion), 'dd/MM/yyyy HH:mm')}
                    </p>
                  </div>
                )}
              </div>
            </div>
          )}
        </Modal>
      </div>
    </Layout>
  )
}
