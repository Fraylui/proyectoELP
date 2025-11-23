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
import adminService, { CrearCarreraRequest, PageResponse } from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Carrera } from '@/types'
import { MenuSection } from '@/components/layout/Sidebar'

export default function CarrerasPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [carreras, setCarreras] = useState<PageResponse<Carrera>>({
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
  const [formData, setFormData] = useState<CrearCarreraRequest>({
    codigo: '',
    nombre: ''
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
        { name: 'Usuarios', href: '/admin/usuarios', icon: '👥' },
        { name: 'Docentes', href: '/admin/docentes', icon: '👨‍🏫' },
        { name: 'Cursos', href: '/admin/cursos', icon: '📚' },
        { name: 'Carreras', href: '/admin/carreras', icon: '🎓' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('ADMINISTRACION')) {
      router.push('/login')
      return
    }
    loadCarreras()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage])

  const loadCarreras = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerCarreras(currentPage, 50)
      setCarreras(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar carreras')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleCreate = () => {
    setFormData({ codigo: '', nombre: '' })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!formData.codigo || !formData.nombre) {
      toast.error('Complete todos los campos requeridos')
      return
    }

    try {
      setSubmitting(true)
      await adminService.crearCarrera(formData)
      toast.success('Carrera creada exitosamente')
      setShowModal(false)
      loadCarreras()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al crear carrera')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'codigo',
      header: 'Código',
      render: (item: Carrera) => <span className="font-medium">{item.codigo}</span>
    },
    {
      key: 'nombre',
      header: 'Nombre',
      render: (item: Carrera) => <span>{item.nombre}</span>
    },
    {
      key: 'activo',
      header: 'Estado',
      render: (item: Carrera) => (
        <Badge variant={item.activo ? 'success' : 'error'} size="sm">
          {item.activo ? 'Activa' : 'Inactiva'}
        </Badge>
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
            <h1 className="text-3xl font-bold text-gray-900">Carreras</h1>
            <p className="text-gray-600 mt-1">Gestión de carreras</p>
          </div>
          <Button onClick={handleCreate}>+ Nueva Carrera</Button>
        </div>

        <Card>
          <Table
            data={carreras.content}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay carreras registradas"
          />
          {carreras.totalPages > 1 && (
            <div className="mt-4 flex justify-center">
              <Pagination
                currentPage={carreras.currentPage + 1}
                totalPages={carreras.totalPages}
                onPageChange={(page) => setCurrentPage(page - 1)}
              />
            </div>
          )}
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title="Nueva Carrera"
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
              label="Duración (ciclos)"
              type="number"
              value={formData.duracionCiclos?.toString() || ''}
              onChange={(e) => setFormData({ ...formData, duracionCiclos: parseInt(e.target.value) || undefined })}
            />
            <Input
              label="Descripción"
              value={formData.descripcion || ''}
              onChange={(e) => setFormData({ ...formData, descripcion: e.target.value })}
            />
          </div>
        </Modal>
      </div>
    </Layout>
  )
}
