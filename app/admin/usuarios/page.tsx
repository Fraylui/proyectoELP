'use client'

import { useEffect, useState, useMemo, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Modal from '@/components/ui/Modal'
import Input from '@/components/ui/Input'
import Select from '@/components/ui/Select'
import Badge from '@/components/ui/Badge'
import ConfirmDialog from '@/components/ui/ConfirmDialog'
import adminService, { CrearUsuarioRequest } from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Usuario } from '@/types'
import { MenuSection } from '@/components/layout/Sidebar'
import { validateEmail, validatePassword, validateFields } from '@/lib/utils/validators'
import { extractErrorMessage } from '@/lib/utils/errorHandler'

export default function UsuariosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [usuarios, setUsuarios] = useState<Usuario[]>([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [showDeleteDialog, setShowDeleteDialog] = useState(false)
  const [selectedUsuario, setSelectedUsuario] = useState<Usuario | null>(null)
  const [formData, setFormData] = useState<CrearUsuarioRequest>({
    email: '',
    password: '',
    roles: []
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
    loadUsuarios()
  }, [authLoading, isAuthenticated, hasRole, router, loadUsuarios])

  const loadUsuarios = useCallback(async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerUsuarios()
      setUsuarios(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        const errorMessage = extractErrorMessage(error)
        toast.error(errorMessage)
      }
    } finally {
      setLoading(false)
    }
  }, [router, toast])

  const handleCreate = () => {
    setSelectedUsuario(null)
    setFormData({ email: '', password: '', roles: [] })
    setShowModal(true)
  }

  const handleEdit = (usuario: Usuario) => {
    setSelectedUsuario(usuario)
    setFormData({
      email: usuario.email,
      password: '',
      roles: usuario.roles || []
    })
    setShowModal(true)
  }

  const handleDelete = (usuario: Usuario) => {
    setSelectedUsuario(usuario)
    setShowDeleteDialog(true)
  }

  const handleSubmit = async () => {
    if (!formData.email || !formData.roles.length) {
      toast.error('Complete todos los campos requeridos')
      return
    }
    if (!selectedUsuario && !formData.password) {
      toast.error('La contraseña es requerida')
      return
    }

    try {
      setSubmitting(true)
      if (selectedUsuario) {
        await adminService.actualizarUsuario(selectedUsuario.id, {
          email: formData.email,
          activo: undefined
        })
        toast.success('Usuario actualizado exitosamente')
      } else {
        await adminService.crearUsuario(formData)
        toast.success('Usuario creado exitosamente')
      }
      setShowModal(false)
      loadUsuarios()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al guardar usuario')
    } finally {
      setSubmitting(false)
    }
  }

  const handleConfirmDelete = async () => {
    if (!selectedUsuario) return
    try {
      await adminService.eliminarUsuario(selectedUsuario.id)
      toast.success('Usuario desactivado exitosamente')
      setShowDeleteDialog(false)
      loadUsuarios()
    } catch (error: any) {
      toast.error('Error al desactivar usuario')
    }
  }

  const columns = useMemo(() => [
    {
      key: 'email',
      header: 'Email',
      render: (item: Usuario) => <span className="font-medium">{item.email}</span>
    },
    {
      key: 'roles',
      header: 'Roles',
      render: (item: Usuario) => (
        <div className="flex gap-1 flex-wrap">
          {item.roles?.map(rol => (
            <Badge key={rol} variant="info" size="sm">{rol}</Badge>
          ))}
        </div>
      )
    },
    {
      key: 'activo',
      header: 'Estado',
      render: (item: Usuario) => (
        <Badge variant={item.activo ? 'success' : 'error'} size="sm">
          {item.activo ? 'Activo' : 'Inactivo'}
        </Badge>
      )
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: Usuario) => (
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
            onClick={() => handleDelete(item)}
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
            <h1 className="text-3xl font-bold text-gray-900">Usuarios</h1>
            <p className="text-gray-600 mt-1">Gestión de usuarios del sistema</p>
          </div>
          <Button onClick={handleCreate}>+ Nuevo Usuario</Button>
        </div>

        <Card>
          <Table
            data={usuarios}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay usuarios registrados"
          />
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title={selectedUsuario ? 'Editar Usuario' : 'Nuevo Usuario'}
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting}>
                {selectedUsuario ? 'Actualizar' : 'Crear'}
              </Button>
            </>
          }
        >
          <div className="space-y-4">
            <Input
              label="Email"
              type="email"
              value={formData.email}
              onChange={(e) => setFormData({ ...formData, email: e.target.value })}
              required
            />
            {!selectedUsuario && (
              <Input
                label="Contraseña"
                type="password"
                value={formData.password}
                onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                required
                helperText="Mínimo 6 caracteres"
              />
            )}
            <Select
              label="Rol"
              value={formData.roles[0] || ''}
              onChange={(e) => setFormData({ ...formData, roles: [e.target.value] })}
              options={[
                { value: '', label: 'Seleccione un rol' },
                { value: 'ADMINISTRACION', label: 'Administración' },
                { value: 'DOCENTE', label: 'Docente' },
                { value: 'ACADEMICA', label: 'Académica' },
                { value: 'RRHH', label: 'Recursos Humanos' },
                { value: 'CONTABILIDAD', label: 'Contabilidad' }
              ]}
              required
            />
          </div>
        </Modal>

        <ConfirmDialog
          isOpen={showDeleteDialog}
          onClose={() => setShowDeleteDialog(false)}
          onConfirm={handleConfirmDelete}
          title="Desactivar Usuario"
          message={`¿Estás seguro de que deseas desactivar al usuario ${selectedUsuario?.email}?`}
          confirmText="Desactivar"
          variant="danger"
        />
      </div>
    </Layout>
  )
}
