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
import docenteService from '@/lib/api/docenteService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Tramite } from '@/types'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function TramitesPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [tramites, setTramites] = useState<Tramite[]>([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [showDetalleModal, setShowDetalleModal] = useState(false)
  const [selectedTramite, setSelectedTramite] = useState<Tramite | null>(null)
  const [formData, setFormData] = useState({
    tipoTramite: '',
    descripcion: '',
    prioridad: 'MEDIA'
  })
  const [submitting, setSubmitting] = useState(false)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/docente/dashboard', icon: '🏠' }]
    },
    {
      title: 'Solicitudes',
      items: [
        { name: 'Permisos', href: '/docente/permisos', icon: '📝' },
        { name: 'Trámites', href: '/docente/tramites', icon: '📋' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('DOCENTE')) {
      router.push('/login')
      return
    }
    loadTramites()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadTramites = async () => {
    try {
      setLoading(true)
      const data = await docenteService.obtenerTramites()
      setTramites(data)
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

  const handleCreate = () => {
    setFormData({
      tipoTramite: '',
      descripcion: '',
      prioridad: 'MEDIA'
    })
    setShowModal(true)
  }

  const handleViewDetalle = async (tramite: Tramite) => {
    try {
      const detalle = await docenteService.obtenerDetalleTramite(tramite.id)
      setSelectedTramite(detalle)
      setShowDetalleModal(true)
    } catch (error) {
      toast.error('Error al cargar detalle del trámite')
    }
  }

  const handleSubmit = async () => {
    if (!formData.tipoTramite || !formData.descripcion.trim()) {
      toast.error('Complete todos los campos requeridos')
      return
    }

    try {
      setSubmitting(true)
      await docenteService.crearTramite(formData)
      toast.success('Trámite creado exitosamente')
      setShowModal(false)
      loadTramites()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al crear trámite')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'tipoTramite',
      header: 'Tipo',
      render: (item: Tramite) => <span className="font-medium">{item.tipoTramite}</span>
    },
    {
      key: 'descripcion',
      header: 'Descripción',
      render: (item: Tramite) => <span className="max-w-xs truncate">{item.descripcion}</span>
    },
    {
      key: 'prioridad',
      header: 'Prioridad',
      render: (item: Tramite) => {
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
      render: (item: Tramite) => {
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
      render: (item: Tramite) => (
        <span>{item.fechaCreacion ? format(new Date(item.fechaCreacion), 'dd/MM/yyyy') : '-'}</span>
      )
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: Tramite) => (
        <Button
          variant="secondary"
          size="sm"
          onClick={() => handleViewDetalle(item)}
        >
          Ver Detalle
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
        <div className="mb-6 flex justify-between items-center">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">Trámites</h1>
            <p className="text-gray-600 mt-1">Solicitud de trámites</p>
          </div>
          <Button onClick={handleCreate}>+ Nuevo Trámite</Button>
        </div>

        <Card>
          <Table
            data={tramites}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay trámites registrados"
          />
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title="Nuevo Trámite"
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting}>
                Crear
              </Button>
            </>
          }
        >
          <div className="space-y-4">
            <Input
              label="Tipo de Trámite"
              value={formData.tipoTramite}
              onChange={(e) => setFormData({ ...formData, tipoTramite: e.target.value })}
              placeholder="Ej: Certificado, Constancia, etc."
              required
            />
            <Select
              label="Prioridad"
              value={formData.prioridad}
              onChange={(e) => setFormData({ ...formData, prioridad: e.target.value })}
              options={[
                { value: 'BAJA', label: 'Baja' },
                { value: 'MEDIA', label: 'Media' },
                { value: 'ALTA', label: 'Alta' }
              ]}
            />
            <Input
              label="Descripción"
              value={formData.descripcion}
              onChange={(e) => setFormData({ ...formData, descripcion: e.target.value })}
              placeholder="Describe el trámite que necesitas"
              required
            />
          </div>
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
