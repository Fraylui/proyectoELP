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
import docenteService, { MarcarAsistenciaRequest } from '@/lib/api/docenteService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Asistencia, Horario } from '@/types'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function AsistenciasPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [asistencias, setAsistencias] = useState<Asistencia[]>([])
  const [horariosHoy, setHorariosHoy] = useState<Horario[]>([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [formData, setFormData] = useState<MarcarAsistenciaRequest>({
    cursoId: 0,
    fecha: new Date().toISOString().split('T')[0]
  })
  const [submitting, setSubmitting] = useState(false)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/docente/dashboard', icon: '🏠' }]
    },
    {
      title: 'Actividades',
      items: [
        { name: 'Horarios', href: '/docente/horarios', icon: '📅' },
        { name: 'Asistencias', href: '/docente/asistencias', icon: '⏰' }
      ]
    },
    {
      title: 'Documentos y Pagos',
      items: [
        { name: 'Documentos', href: '/docente/documentos', icon: '📄' },
        { name: 'Pagos', href: '/docente/pagos', icon: '💰' }
      ]
    },
    {
      title: 'Solicitudes',
      items: [
        { name: 'Permisos', href: '/docente/permisos', icon: '📝' },
        { name: 'Trámites', href: '/docente/tramites', icon: '📋' }
      ]
    },
    {
      title: 'Mi Cuenta',
      items: [
        { name: 'Perfil', href: '/docente/perfil', icon: '👤' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('DOCENTE')) {
      router.push('/login')
      return
    }
    loadData()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadData = async () => {
    try {
      setLoading(true)
      const [asistenciasData, horariosData] = await Promise.all([
        docenteService.obtenerAsistencias(),
        docenteService.obtenerHorariosHoy()
      ])
      setAsistencias(asistenciasData)
      setHorariosHoy(horariosData)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar datos')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleMarcarAsistencia = () => {
    const horariosDisponibles = horariosHoy.filter(h => h.cursoId)
    if (horariosDisponibles.length === 0) {
      toast.error('No tienes clases programadas para hoy')
      return
    }
    setFormData({
      cursoId: horariosDisponibles[0].cursoId!,
      fecha: new Date().toISOString().split('T')[0]
    })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!formData.cursoId) {
      toast.error('Selecciona un curso')
      return
    }

    try {
      setSubmitting(true)
      await docenteService.marcarAsistencia(formData)
      toast.success('Asistencia marcada exitosamente')
      setShowModal(false)
      loadData()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al marcar asistencia')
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
      key: 'horaInicioProgramada',
      header: 'Hora Inicio',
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
            <h1 className="text-3xl font-bold text-gray-900">Asistencias</h1>
            <p className="text-gray-600 mt-1">Registro de asistencias</p>
          </div>
          <Button onClick={handleMarcarAsistencia}>+ Marcar Asistencia</Button>
        </div>

        <Card>
          <Table
            data={asistencias}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay asistencias registradas"
          />
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title="Marcar Asistencia"
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting}>
                Marcar
              </Button>
            </>
          }
        >
          <div className="space-y-4">
            <Select
              label="Curso"
              value={formData.cursoId.toString()}
              onChange={(e) => setFormData({ ...formData, cursoId: parseInt(e.target.value) || 0 })}
              options={[
                { value: '0', label: 'Seleccione un curso' },
                ...horariosHoy
                  .filter(h => h.cursoId)
                  .map(h => ({
                    value: h.cursoId!.toString(),
                    label: h.cursoNombre || `Curso ${h.cursoId}`
                  }))
              ]}
              required
            />
            <Input
              label="Fecha"
              type="date"
              value={formData.fecha}
              onChange={(e) => setFormData({ ...formData, fecha: e.target.value })}
              required
            />
            <Input
              label="Hora Inicio (opcional)"
              type="time"
              value={formData.horaInicio || ''}
              onChange={(e) => setFormData({ ...formData, horaInicio: e.target.value })}
            />
            <Input
              label="Hora Fin (opcional)"
              type="time"
              value={formData.horaFin || ''}
              onChange={(e) => setFormData({ ...formData, horaFin: e.target.value })}
            />
          </div>
        </Modal>
      </div>
    </Layout>
  )
}
