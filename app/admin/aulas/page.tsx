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
import Pagination from '@/components/ui/Pagination'
import adminService, { PageResponse } from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Aula } from '@/types'
import { MenuSection } from '@/components/layout/Sidebar'

export default function AulasPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [aulas, setAulas] = useState<PageResponse<Aula>>({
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
    tipo: 'TEORIA',
    capacidad: '',
    equipamiento: '',
    edificio: '',
    piso: ''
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
    loadAulas()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage])

  const loadAulas = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerAulas(currentPage, 50)
      setAulas(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar aulas')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleCreate = () => {
    setFormData({
      codigo: '',
      nombre: '',
      tipo: 'TEORIA',
      capacidad: '',
      equipamiento: '',
      edificio: '',
      piso: ''
    })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!formData.codigo || !formData.nombre) {
      toast.error('Complete todos los campos requeridos')
      return
    }

    try {
      setSubmitting(true)
      await adminService.crearAula({
        ...formData,
        capacidad: formData.capacidad ? parseInt(formData.capacidad) : null,
        piso: formData.piso ? parseInt(formData.piso) : null
      })
      toast.success('Aula creada exitosamente')
      setShowModal(false)
      loadAulas()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al crear aula')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'codigo',
      header: 'Código',
      render: (item: Aula) => <span className="font-medium">{item.codigo || '-'}</span>
    },
    {
      key: 'nombre',
      header: 'Nombre',
      render: (item: Aula) => <span>{item.nombre}</span>
    },
    {
      key: 'capacidad',
      header: 'Capacidad',
      render: (item: Aula) => <span>{item.capacidad || '-'}</span>
    },
    {
      key: 'ubicacion',
      header: 'Ubicación',
      render: (item: Aula) => <span>{item.ubicacion || '-'}</span>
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
            <h1 className="text-3xl font-bold text-gray-900">Aulas</h1>
            <p className="text-gray-600 mt-1">Gestión de aulas</p>
          </div>
          <Button onClick={handleCreate}>+ Nueva Aula</Button>
        </div>

        <Card>
          <Table
            data={aulas.content}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay aulas registradas"
          />
          {aulas.totalPages > 1 && (
            <div className="mt-4 flex justify-center">
              <Pagination
                currentPage={aulas.currentPage + 1}
                totalPages={aulas.totalPages}
                onPageChange={(page) => setCurrentPage(page - 1)}
              />
            </div>
          )}
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title="Nueva Aula"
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
            <Select
              label="Tipo"
              value={formData.tipo}
              onChange={(e) => setFormData({ ...formData, tipo: e.target.value })}
              options={[
                { value: 'TEORIA', label: 'Teoría' },
                { value: 'LABORATORIO', label: 'Laboratorio' },
                { value: 'TALLER', label: 'Taller' }
              ]}
            />
            <Input
              label="Capacidad"
              type="number"
              value={formData.capacidad}
              onChange={(e) => setFormData({ ...formData, capacidad: e.target.value })}
            />
            <Input
              label="Edificio"
              value={formData.edificio}
              onChange={(e) => setFormData({ ...formData, edificio: e.target.value })}
            />
            <Input
              label="Piso"
              type="number"
              value={formData.piso}
              onChange={(e) => setFormData({ ...formData, piso: e.target.value })}
            />
          </div>
        </Modal>
      </div>
    </Layout>
  )
}
