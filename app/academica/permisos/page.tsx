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
import academicaService from '@/lib/api/academicaService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Permiso } from '@/types'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function PermisosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [permisos, setPermisos] = useState<Permiso[]>([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [selectedPermiso, setSelectedPermiso] = useState<Permiso | null>(null)
  const [accion, setAccion] = useState<'aprobar' | 'rechazar'>('aprobar')
  const [observaciones, setObservaciones] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/academica/dashboard', icon: '🏠' }]
    },
    {
      title: 'Gestión Académica',
      items: [
        { name: 'Asistencias', href: '/academica/asistencias', icon: '⏰' },
        { name: 'Permisos', href: '/academica/permisos', icon: '📝' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('ACADEMICA')) {
      router.push('/login')
      return
    }
    loadPermisos()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadPermisos = async () => {
    try {
      setLoading(true)
      const data = await academicaService.obtenerPermisosPendientes()
      setPermisos(data)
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

  const handleAprobar = (permiso: Permiso) => {
    setSelectedPermiso(permiso)
    setAccion('aprobar')
    setObservaciones('')
    setShowModal(true)
  }

  const handleRechazar = (permiso: Permiso) => {
    setSelectedPermiso(permiso)
    setAccion('rechazar')
    setObservaciones('')
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!selectedPermiso) return

    try {
      setSubmitting(true)
      if (accion === 'aprobar') {
        await academicaService.aprobarPermiso(selectedPermiso.id, observaciones || undefined)
        toast.success('Permiso aprobado exitosamente')
      } else {
        if (!observaciones.trim()) {
          toast.error('El motivo es requerido para rechazar')
          return
        }
        await academicaService.rechazarPermiso(selectedPermiso.id, observaciones)
        toast.success('Permiso rechazado')
      }
      setShowModal(false)
      loadPermisos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al procesar permiso')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'docenteNombre',
      header: 'Docente',
      render: (item: Permiso) => <span className="font-medium">{item.docenteNombre || '-'}</span>
    },
    {
      key: 'fechaInicio',
      header: 'Fecha Inicio',
      render: (item: Permiso) => (
        <span>{format(new Date(item.fechaInicio), 'dd/MM/yyyy')}</span>
      )
    },
    {
      key: 'fechaFin',
      header: 'Fecha Fin',
      render: (item: Permiso) => (
        <span>{format(new Date(item.fechaFin), 'dd/MM/yyyy')}</span>
      )
    },
    {
      key: 'motivo',
      header: 'Motivo',
      render: (item: Permiso) => <span className="max-w-xs truncate">{item.motivo}</span>
    },
    {
      key: 'estado',
      header: 'Estado',
      render: (item: Permiso) => {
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
      render: (item: Permiso) => (
        <div className="flex gap-2">
          <Button
            variant="primary"
            size="sm"
            onClick={() => handleAprobar(item)}
          >
            Aprobar
          </Button>
          <Button
            variant="error"
            size="sm"
            onClick={() => handleRechazar(item)}
          >
            Rechazar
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
          <h1 className="text-3xl font-bold text-gray-900">Permisos Pendientes</h1>
          <p className="text-gray-600 mt-1">Aprobación de permisos</p>
        </div>

        <Card>
          <Table
            data={permisos}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay permisos pendientes"
          />
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title={accion === 'aprobar' ? 'Aprobar Permiso' : 'Rechazar Permiso'}
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button 
                onClick={handleSubmit} 
                isLoading={submitting}
                variant={accion === 'aprobar' ? 'primary' : 'error'}
              >
                {accion === 'aprobar' ? 'Aprobar' : 'Rechazar'}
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
              <Input
                label={accion === 'aprobar' ? 'Observaciones (opcional)' : 'Motivo de rechazo (requerido)'}
                value={observaciones}
                onChange={(e) => setObservaciones(e.target.value)}
                required={accion === 'rechazar'}
              />
            </div>
          )}
        </Modal>
      </div>
    </Layout>
  )
}
