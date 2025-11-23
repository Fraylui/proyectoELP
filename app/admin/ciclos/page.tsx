'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Modal from '@/components/ui/Modal'
import Input from '@/components/ui/Input'
import ConfirmDialog from '@/components/ui/ConfirmDialog'
import adminService from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Ciclo } from '@/types'
import { MenuSection } from '@/components/layout/Sidebar'

export default function CiclosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [ciclos, setCiclos] = useState<Ciclo[]>([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [showDeleteDialog, setShowDeleteDialog] = useState(false)
  const [selectedCiclo, setSelectedCiclo] = useState<Ciclo | null>(null)
  const [formData, setFormData] = useState({ descripcion: '' })
  const [submitting, setSubmitting] = useState(false)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/admin/dashboard', icon: '🏠' }]
    },
    {
      title: 'Configuración',
      items: [
        { name: 'Periodos', href: '/admin/periodos', icon: '📅' },
        { name: 'Ciclos', href: '/admin/ciclos', icon: '🔄' },
        { name: 'Aulas', href: '/admin/aulas', icon: '🏫' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('ADMINISTRACION')) {
      router.push('/login')
      return
    }
    loadCiclos()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadCiclos = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerCiclos()
      setCiclos(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar ciclos')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleEdit = (ciclo: Ciclo) => {
    setSelectedCiclo(ciclo)
    setFormData({ descripcion: ciclo.descripcion || '' })
    setShowModal(true)
  }

  const handleDelete = (ciclo: Ciclo) => {
    setSelectedCiclo(ciclo)
    setShowDeleteDialog(true)
  }

  const handleSubmit = async () => {
    if (!selectedCiclo) return
    try {
      setSubmitting(true)
      await adminService.actualizarCiclo(selectedCiclo.id, formData)
      toast.success('Ciclo actualizado exitosamente')
      setShowModal(false)
      loadCiclos()
    } catch (error: any) {
      toast.error('Error al actualizar ciclo')
    } finally {
      setSubmitting(false)
    }
  }

  const handleConfirmDelete = async () => {
    if (!selectedCiclo) return
    try {
      await adminService.eliminarCiclo(selectedCiclo.id)
      toast.success('Ciclo eliminado exitosamente')
      setShowDeleteDialog(false)
      loadCiclos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al eliminar ciclo')
    }
  }

  const columns = useMemo(() => [
    {
      key: 'numero',
      header: 'Número',
      render: (item: Ciclo) => <span className="font-medium">{item.numero || '-'}</span>
    },
    {
      key: 'carreraNombre',
      header: 'Carrera',
      render: (item: Ciclo) => <span>{item.carreraNombre || '-'}</span>
    },
    {
      key: 'descripcion',
      header: 'Descripción',
      render: (item: Ciclo) => <span>{item.descripcion || '-'}</span>
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: Ciclo) => (
        <div className="flex gap-2">
          <Button variant="secondary" size="sm" onClick={() => handleEdit(item)}>
            Editar
          </Button>
          <Button variant="danger" size="sm" onClick={() => handleDelete(item)}>
            Eliminar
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
          <h1 className="text-3xl font-bold text-gray-900">Ciclos</h1>
          <p className="text-gray-600 mt-1">Gestión de ciclos académicos (se crean automáticamente al crear carreras)</p>
        </div>

        <Card>
          <Table
            data={ciclos}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay ciclos registrados"
          />
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title="Editar Ciclo"
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting}>
                Actualizar
              </Button>
            </>
          }
        >
          <div className="space-y-4">
            <Input
              label="Descripción"
              value={formData.descripcion}
              onChange={(e) => setFormData({ ...formData, descripcion: e.target.value })}
            />
          </div>
        </Modal>

        <ConfirmDialog
          isOpen={showDeleteDialog}
          onClose={() => setShowDeleteDialog(false)}
          onConfirm={handleConfirmDelete}
          title="Eliminar Ciclo"
          message={`¿Estás seguro de que deseas eliminar el ciclo ${selectedCiclo?.numero}?`}
          variant="danger"
        />
      </div>
    </Layout>
  )
}
