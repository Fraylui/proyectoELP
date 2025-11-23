'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Modal from '@/components/ui/Modal'
import Input from '@/components/ui/Input'
import Badge from '@/components/ui/Badge'
import rrhhService from '@/lib/api/rrhhService'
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
  const [selectedTramite, setSelectedTramite] = useState<Tramite | null>(null)
  const [respuesta, setRespuesta] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/rrhh/dashboard', icon: '🏠' }]
    },
    {
      title: 'Gestión',
      items: [
        { name: 'Documentos', href: '/rrhh/documentos', icon: '📄' },
        { name: 'Trámites', href: '/rrhh/tramites', icon: '📋' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('RRHH')) {
      router.push('/login')
      return
    }
    loadTramites()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadTramites = async () => {
    try {
      setLoading(true)
      const data = await rrhhService.obtenerTramites()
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

  const handleAtender = async (tramite: Tramite) => {
    try {
      await rrhhService.atenderTramite(tramite.id)
      toast.success('Trámite atendido exitosamente')
      loadTramites()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al atender trámite')
    }
  }

  const handleResponder = (tramite: Tramite) => {
    setSelectedTramite(tramite)
    setRespuesta('')
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!selectedTramite || !respuesta.trim()) {
      toast.error('La respuesta es requerida')
      return
    }

    try {
      setSubmitting(true)
      await rrhhService.responderTramite(selectedTramite.id, respuesta)
      toast.success('Trámite respondido exitosamente')
      setShowModal(false)
      loadTramites()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al responder trámite')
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
        <div className="flex gap-2">
          {item.estado === 'PENDIENTE' && (
            <Button
              variant="primary"
              size="sm"
              onClick={() => handleAtender(item)}
            >
              Atender
            </Button>
          )}
          <Button
            variant="secondary"
            size="sm"
            onClick={() => handleResponder(item)}
          >
            Responder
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
          title="Responder Trámite"
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting}>
                Responder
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
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Respuesta
                </label>
                <textarea
                  value={respuesta}
                  onChange={(e) => setRespuesta(e.target.value)}
                  placeholder="Escribe tu respuesta aquí..."
                  required
                  rows={4}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
            </div>
          )}
        </Modal>
      </div>
    </Layout>
  )
}

