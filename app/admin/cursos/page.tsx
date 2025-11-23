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
import Pagination from '@/components/ui/Pagination'
import adminService, { CrearCursoRequest, ActualizarCursoRequest, PageResponse } from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Curso } from '@/types'
import { MenuSection } from '@/components/layout/Sidebar'

export default function CursosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [cursos, setCursos] = useState<PageResponse<Curso>>({
    content: [],
    totalElements: 0,
    totalPages: 0,
    currentPage: 0,
    pageSize: 20,
    hasNext: false,
    hasPrevious: false
  })
  const [loading, setLoading] = useState(true)
  const [currentPage, setCurrentPage] = useState(0)
  const [showModal, setShowModal] = useState(false)
  const [selectedCurso, setSelectedCurso] = useState<Curso | null>(null)
  const [formData, setFormData] = useState<CrearCursoRequest>({
    codigo: '',
    nombre: '',
    carreraId: 0,
    cicloId: 0,
    periodoId: 0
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
    loadCursos()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage])

  const loadCursos = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerCursos(currentPage, 20)
      setCursos(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar cursos')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleCreate = () => {
    setSelectedCurso(null)
    setFormData({
      codigo: '',
      nombre: '',
      carreraId: 0,
      cicloId: 0,
      periodoId: 0
    })
    setShowModal(true)
  }

  const handleEdit = (curso: Curso) => {
    setSelectedCurso(curso)
    setFormData({
      codigo: curso.codigo || '',
      nombre: curso.nombre,
      carreraId: curso.carreraId || 0,
      cicloId: 0,
      periodoId: 0
    })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!formData.codigo || !formData.nombre || !formData.carreraId) {
      toast.error('Complete todos los campos requeridos')
      return
    }

    try {
      setSubmitting(true)
      if (selectedCurso) {
        const updateData: ActualizarCursoRequest = {
          codigo: formData.codigo,
          nombre: formData.nombre,
          carreraId: formData.carreraId
        }
        await adminService.actualizarCurso(selectedCurso.id, updateData)
        toast.success('Curso actualizado exitosamente')
      } else {
        await adminService.crearCurso(formData)
        toast.success('Curso creado exitosamente')
      }
      setShowModal(false)
      loadCursos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al guardar curso')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'codigo',
      header: 'Código',
      render: (item: Curso) => <span className="font-medium">{item.codigo}</span>
    },
    {
      key: 'nombre',
      header: 'Nombre',
      render: (item: Curso) => <span>{item.nombre}</span>
    },
    {
      key: 'carreraNombre',
      header: 'Carrera',
      render: (item: Curso) => <span>{item.carreraNombre || '-'}</span>
    },
    {
      key: 'activo',
      header: 'Estado',
      render: (item: Curso) => (
        <Badge variant={item.activo ? 'success' : 'error'} size="sm">
          {item.activo ? 'Activo' : 'Inactivo'}
        </Badge>
      )
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: Curso) => (
        <div className="flex gap-2">
          <Button
            variant="secondary"
            size="sm"
            onClick={() => handleEdit(item)}
          >
            Editar
          </Button>
          <Button
            variant="danger"
            size="sm"
            onClick={async () => {
              try {
                await adminService.desactivarCurso(item.id)
                toast.success('Curso desactivado')
                loadCursos()
              } catch {
                toast.error('Error al desactivar curso')
              }
            }}
            disabled={!item.activo}
          >
            Desactivar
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
        <div className="mb-6 flex justify-between items-center">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">Cursos</h1>
            <p className="text-gray-600 mt-1">Gestión de cursos</p>
          </div>
          <Button onClick={handleCreate}>+ Nuevo Curso</Button>
        </div>

        <Card>
          <Table
            data={cursos.content}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay cursos registrados"
          />
          {cursos.totalPages > 1 && (
            <div className="mt-4 flex justify-center">
              <Pagination
                currentPage={cursos.currentPage + 1}
                totalPages={cursos.totalPages}
                onPageChange={(page) => setCurrentPage(page - 1)}
              />
            </div>
          )}
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title={selectedCurso ? 'Editar Curso' : 'Nuevo Curso'}
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting}>
                {selectedCurso ? 'Actualizar' : 'Crear'}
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
              label="Créditos"
              type="number"
              value={formData.creditos?.toString() || ''}
              onChange={(e) => setFormData({ ...formData, creditos: parseInt(e.target.value) || 0 })}
            />
            <Input
              label="Carrera ID"
              type="number"
              value={formData.carreraId.toString()}
              onChange={(e) => setFormData({ ...formData, carreraId: parseInt(e.target.value) || 0 })}
              required
            />
          </div>
        </Modal>
      </div>
    </Layout>
  )
}
