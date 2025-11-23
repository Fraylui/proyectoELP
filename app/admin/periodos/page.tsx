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
import Pagination from '@/components/ui/Pagination'
import adminService, { PageResponse } from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Periodo } from '@/types'
import { MenuSection } from '@/components/layout/Sidebar'

export default function PeriodosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [periodos, setPeriodos] = useState<PageResponse<Periodo>>({
    content: [],
    totalElements: 0,
    totalPages: 0,
    currentPage: 0,
    pageSize: 50,
    hasNext: false,
    hasPrevious: false
  })
  const [loading, setLoading] = useState(true)
  const [currentPage, setCurrentPage] = useState(0)
  const [showModal, setShowModal] = useState(false)
  const [formData, setFormData] = useState({
    codigo: '',
    nombre: '',
    fechaInicio: '',
    fechaFin: '',
    fechaInicioMatricula: '',
    fechaFinMatricula: '',
    fechaExamenes: ''
  })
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
    loadPeriodos()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage])

  const loadPeriodos = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerPeriodos(currentPage, 50)
      setPeriodos(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar periodos')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleCreate = () => {
    setFormData({
      codigo: '',
      nombre: '',
      fechaInicio: '',
      fechaFin: '',
      fechaInicioMatricula: '',
      fechaFinMatricula: '',
      fechaExamenes: ''
    })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!formData.codigo || !formData.nombre || !formData.fechaInicio || !formData.fechaFin) {
      toast.error('Complete todos los campos requeridos')
      return
    }

    try {
      setSubmitting(true)
      await adminService.crearPeriodo(formData)
      toast.success('Periodo creado exitosamente')
      setShowModal(false)
      loadPeriodos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al crear periodo')
    } finally {
      setSubmitting(false)
    }
  }

  const handleActivar = async (id: number) => {
    try {
      await adminService.activarPeriodo(id)
      toast.success('Periodo activado exitosamente')
      loadPeriodos()
    } catch (error: any) {
      toast.error('Error al activar periodo')
    }
  }

  const columns = useMemo(() => [
    {
      key: 'codigo',
      header: 'Código',
      render: (item: Periodo) => <span className="font-medium">{item.codigo || '-'}</span>
    },
    {
      key: 'nombre',
      header: 'Nombre',
      render: (item: Periodo) => <span>{item.nombre}</span>
    },
    {
      key: 'fechaInicio',
      header: 'Fecha Inicio',
      render: (item: Periodo) => <span>{item.fechaInicio}</span>
    },
    {
      key: 'fechaFin',
      header: 'Fecha Fin',
      render: (item: Periodo) => <span>{item.fechaFin}</span>
    },
    {
      key: 'activo',
      header: 'Estado',
      render: (item: Periodo) => (
        <Badge variant={item.activo ? 'success' : 'default'} size="sm">
          {item.activo ? 'Activo' : 'Inactivo'}
        </Badge>
      )
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: Periodo) => (
        <Button
          variant="primary"
          size="sm"
          onClick={() => handleActivar(item.id)}
          disabled={item.activo}
        >
          {item.activo ? 'Activo' : 'Activar'}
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
            <h1 className="text-3xl font-bold text-gray-900">Periodos</h1>
            <p className="text-gray-600 mt-1">Gestión de periodos académicos</p>
          </div>
          <Button onClick={handleCreate}>+ Nuevo Periodo</Button>
        </div>

        <Card>
          <Table
            data={periodos.content}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay periodos registrados"
          />
          {periodos.totalPages > 1 && (
            <div className="mt-4 flex justify-center">
              <Pagination
                currentPage={periodos.currentPage + 1}
                totalPages={periodos.totalPages}
                onPageChange={(page) => setCurrentPage(page - 1)}
              />
            </div>
          )}
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title="Nuevo Periodo"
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
              label="Código"
              value={formData.codigo}
              onChange={(e) => setFormData({ ...formData, codigo: e.target.value })}
              required
            />
            <Input
              label="Nombre"
              value={formData.nombre}
              onChange={(e) => setFormData({ ...formData, nombre: e.target.value })}
              required
            />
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
              label="Inicio Matrícula"
              type="date"
              value={formData.fechaInicioMatricula}
              onChange={(e) => setFormData({ ...formData, fechaInicioMatricula: e.target.value })}
            />
            <Input
              label="Fin Matrícula"
              type="date"
              value={formData.fechaFinMatricula}
              onChange={(e) => setFormData({ ...formData, fechaFinMatricula: e.target.value })}
            />
            <Input
              label="Fecha Exámenes"
              type="date"
              value={formData.fechaExamenes}
              onChange={(e) => setFormData({ ...formData, fechaExamenes: e.target.value })}
            />
          </div>
        </Modal>
      </div>
    </Layout>
  )
}
