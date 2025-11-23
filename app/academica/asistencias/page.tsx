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
import academicaService from '@/lib/api/academicaService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Asistencia } from '@/types'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function AsistenciasPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [asistencias, setAsistencias] = useState<Asistencia[]>([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [selectedAsistencia, setSelectedAsistencia] = useState<Asistencia | null>(null)
  const [formData, setFormData] = useState({
    estado: 'PRESENTE',
    observaciones: ''
  })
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
    loadAsistencias()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadAsistencias = async () => {
    try {
      setLoading(true)
      const data = await academicaService.obtenerAsistenciasPendientes()
      setAsistencias(data)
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

  const handleValidar = (asistencia: Asistencia) => {
    setSelectedAsistencia(asistencia)
    setFormData({
      estado: asistencia.estado,
      observaciones: ''
    })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!selectedAsistencia) return

    try {
      setSubmitting(true)
      await academicaService.validarAsistencia(selectedAsistencia.id, formData)
      toast.success('Asistencia validada exitosamente')
      setShowModal(false)
      loadAsistencias()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al validar asistencia')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'fecha',
      header: 'Fecha',
      render: (item: Asistencia) => (
        <span>{format(new Date(item.fecha), 'dd/MM/yyyy')}</span>
      )
    },
    {
      key: 'cursoNombre',
      header: 'Curso',
      render: (item: Asistencia) => <span className="font-medium">{item.cursoNombre || '-'}</span>
    },
    {
      key: 'docenteNombre',
      header: 'Docente',
      render: (item: Asistencia) => <span>{item.docenteNombre || '-'}</span>
    },
    {
      key: 'horaInicioProgramada',
      header: 'Hora Programada',
      render: (item: Asistencia) => <span>{item.horaInicioProgramada || '-'}</span>
    },
    {
      key: 'horaInicioReal',
      header: 'Hora Real',
      render: (item: Asistencia) => <span>{item.horaInicioReal || '-'}</span>
    },
    {
      key: 'estado',
      header: 'Estado',
      render: (item: Asistencia) => {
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
      render: (item: Asistencia) => (
        <Button
          variant="primary"
          size="sm"
          onClick={() => handleValidar(item)}
        >
          Validar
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
          <h1 className="text-3xl font-bold text-gray-900">Asistencias Pendientes</h1>
          <p className="text-gray-600 mt-1">Validación de asistencias</p>
        </div>

        <Card>
          <Table
            data={asistencias}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay asistencias pendientes"
          />
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title="Validar Asistencia"
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting}>
                Validar
              </Button>
            </>
          }
        >
          {selectedAsistencia && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 mb-1">Curso</p>
                <p className="text-gray-900 font-medium">{selectedAsistencia.cursoNombre}</p>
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
