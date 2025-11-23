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
  const [formData, setFormData] = useState({
    fechaInicio: '',
    fechaFin: '',
    motivo: '',
    detalles: ''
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
    loadPermisos()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadPermisos = async () => {
    try {
      setLoading(true)
      const data = await docenteService.obtenerPermisos()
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

  const handleCreate = () => {
    setFormData({
      fechaInicio: '',
      fechaFin: '',
      motivo: '',
      detalles: ''
    })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!formData.fechaInicio || !formData.fechaFin || !formData.motivo) {
      toast.error('Complete todos los campos requeridos')
      return
    }

    try {
      setSubmitting(true)
      await docenteService.crearPermiso(formData)
      toast.success('Permiso solicitado exitosamente')
      setShowModal(false)
      loadPermisos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al crear permiso')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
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
      key: 'tipoPermiso',
      header: 'Tipo',
      render: (item: Permiso) => <span>{item.tipoPermiso}</span>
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
        const variants: Record<string, 'success' | 'warning' | 'error' | 'default'> = {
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
            <h1 className="text-3xl font-bold text-gray-900">Permisos</h1>
            <p className="text-gray-600 mt-1">Solicitud de permisos</p>
          </div>
          <Button onClick={handleCreate}>+ Solicitar Permiso</Button>
        </div>

        <Card>
          <Table
            data={permisos}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay permisos solicitados"
          />
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title="Solicitar Permiso"
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting}>
                Solicitar
              </Button>
            </>
          }
        >
          <div className="space-y-4">
            <Input
              label="Fecha Inicio"
              type="date"
              value={formData.fechaInicio}
              onChange={(e) => setFormData({ ...formData, fechaInicio: e.target.value })}
              required
            />
            <Input
              label="Fecha Fin"
              type="date"
              value={formData.fechaFin}
              onChange={(e) => setFormData({ ...formData, fechaFin: e.target.value })}
              required
            />
            <Input
              label="Motivo"
              value={formData.motivo}
              onChange={(e) => setFormData({ ...formData, motivo: e.target.value })}
              placeholder="Describe el motivo del permiso (mínimo 30 caracteres)"
              required
            />
            <Input
              label="Detalles adicionales (opcional)"
              value={formData.detalles}
              onChange={(e) => setFormData({ ...formData, detalles: e.target.value })}
            />
          </div>
        </Modal>
      </div>
    </Layout>
  )
}
