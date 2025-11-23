'use client'

import { useEffect, useState, useMemo, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Modal from '@/components/ui/Modal'
import Input from '@/components/ui/Input'
import Badge from '@/components/ui/Badge'
import adminService from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Configuracion } from '@/types'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function ConfiguracionPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [configuraciones, setConfiguraciones] = useState<Configuracion[]>([])
  const [historial, setHistorial] = useState<any[]>([])
  const [loading, setLoading] = useState(true)
  const [loadingHistorial, setLoadingHistorial] = useState(false)
  const [showModal, setShowModal] = useState(false)
  const [showHistorialModal, setShowHistorialModal] = useState(false)
  const [selectedConfig, setSelectedConfig] = useState<Configuracion | null>(null)
  const [formData, setFormData] = useState({ valor: '', motivo: '' })
  const [submitting, setSubmitting] = useState(false)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/admin/dashboard', icon: '🏠' }]
    },
    {
      title: 'Sistema',
      items: [
        { name: 'Configuración', href: '/admin/configuracion', icon: '⚙️' },
        { name: 'Auditoría', href: '/admin/auditoria', icon: '📋' }
      ]
    }
  ], [])

  const loadConfiguraciones = useCallback(async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerConfiguraciones()
      setConfiguraciones(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar configuraciones')
      }
    } finally {
      setLoading(false)
    }
  }, [router, toast])

  const loadHistorial = useCallback(async (clave: string) => {
    try {
      setLoadingHistorial(true)
      const data = await adminService.obtenerHistorialConfiguracion(clave)
      setHistorial(data)
    } catch (error: any) {
      toast.error('Error al cargar historial')
      setHistorial([])
    } finally {
      setLoadingHistorial(false)
    }
  }, [toast])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('ADMINISTRACION')) {
      router.push('/login')
      return
    }
    loadConfiguraciones()
  }, [authLoading, isAuthenticated, hasRole, router, loadConfiguraciones])

  const handleEdit = (config: Configuracion) => {
    setSelectedConfig(config)
    setFormData({ valor: config.valor, motivo: '' })
    setShowModal(true)
  }

  const handleViewHistorial = (config: Configuracion) => {
    setSelectedConfig(config)
    setShowHistorialModal(true)
    loadHistorial(config.clave)
  }

  const handleSubmit = async () => {
    if (!selectedConfig || !formData.valor.trim()) {
      toast.error('El valor es requerido')
      return
    }

    try {
      setSubmitting(true)
      await adminService.actualizarConfiguracion(
        selectedConfig.clave,
        formData.valor.trim(),
        formData.motivo.trim() || undefined
      )
      toast.success('Configuración actualizada exitosamente')
      setShowModal(false)
      loadConfiguraciones()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al actualizar configuración')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'clave',
      header: 'Clave',
      render: (item: Configuracion) => <span className="font-medium">{item.clave}</span>
    },
    {
      key: 'descripcion',
      header: 'Descripción',
      render: (item: Configuracion) => <span>{item.descripcion || '-'}</span>
    },
    {
      key: 'valor',
      header: 'Valor Actual',
      render: (item: Configuracion) => (
        <span className="font-mono text-sm bg-gray-100 px-2 py-1 rounded">
          {item.valor}
        </span>
      )
    },
    {
      key: 'tipo',
      header: 'Tipo',
      render: (item: Configuracion) => (
        <Badge variant="info" size="sm">{item.tipo || 'STRING'}</Badge>
      )
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: Configuracion) => (
        <div className="flex gap-2">
          <Button variant="secondary" size="sm" onClick={() => handleEdit(item)}>
            Editar
          </Button>
          <Button variant="outline" size="sm" onClick={() => handleViewHistorial(item)}>
            Historial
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
          <h1 className="text-3xl font-bold text-gray-900">Configuración del Sistema</h1>
          <p className="text-gray-600 mt-1">Gestión de parámetros de configuración</p>
        </div>

        <Card>
          <Table
            data={configuraciones}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay configuraciones"
          />
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title={`Editar: ${selectedConfig?.clave}`}
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting} disabled={!formData.valor.trim()}>
                Guardar
              </Button>
            </>
          }
        >
          {selectedConfig && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 mb-2">{selectedConfig.descripcion || 'Sin descripción'}</p>
                <p className="text-xs text-gray-500">Valor actual: <span className="font-mono">{selectedConfig.valor}</span></p>
              </div>
              <Input
                label="Nuevo Valor"
                value={formData.valor}
                onChange={(e) => setFormData({ ...formData, valor: e.target.value })}
                required
              />
              <Input
                label="Motivo del cambio (opcional)"
                value={formData.motivo}
                onChange={(e) => setFormData({ ...formData, motivo: e.target.value })}
                placeholder="Explique el motivo del cambio"
              />
            </div>
          )}
        </Modal>

        <Modal
          isOpen={showHistorialModal}
          onClose={() => setShowHistorialModal(false)}
          title={`Historial: ${selectedConfig?.clave}`}
          size="lg"
        >
          {loadingHistorial ? (
            <div className="flex justify-center py-8">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
            </div>
          ) : historial.length === 0 ? (
            <p className="text-gray-500 text-center py-8">No hay historial disponible</p>
          ) : (
            <div className="space-y-2">
              {historial.map((item, index) => (
                <div key={index} className="border-b border-gray-200 pb-3">
                  <div className="flex justify-between items-start">
                    <div>
                      <p className="font-mono text-sm">{item.valorAnterior || '-'} → {item.valorNuevo || '-'}</p>
                      {item.motivo && <p className="text-xs text-gray-500 mt-1">{item.motivo}</p>}
                    </div>
                    <div className="text-right">
                      <p className="text-xs text-gray-500">{item.usuarioEmail || '-'}</p>
                      <p className="text-xs text-gray-400">
                        {item.fechaCambio ? format(new Date(item.fechaCambio), 'dd/MM/yyyy HH:mm') : '-'}
                      </p>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </Modal>
      </div>
    </Layout>
  )
}
