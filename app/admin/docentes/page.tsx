'use client'

import { useEffect, useState, useMemo, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Modal from '@/components/ui/Modal'
import Input from '@/components/ui/Input'
import Badge from '@/components/ui/Badge'
import adminService, { CrearDocenteRequest } from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Docente } from '@/types'
import { MenuSection } from '@/components/layout/Sidebar'
import { validateDNI, validateEmail, validatePassword, validateRequired, validateFields } from '@/lib/utils/validators'
import { extractErrorMessage } from '@/lib/utils/errorHandler'

export default function DocentesPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [docentes, setDocentes] = useState<Docente[]>([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [selectedDocente, setSelectedDocente] = useState<Docente | null>(null)
  const [formData, setFormData] = useState<CrearDocenteRequest>({
    dni: '',
    nombres: '',
    apellidos: '',
    email: '',
    password: '',
    activo: true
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
    loadDocentes()
  }, [authLoading, isAuthenticated, hasRole, router, loadDocentes])

  const loadDocentes = useCallback(async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerDocentes()
      setDocentes(data)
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
    setSelectedDocente(null)
    setFormData({
      dni: '',
      nombres: '',
      apellidos: '',
      email: '',
      password: '',
      activo: true
    })
    setShowModal(true)
  }

  const handleEdit = (docente: Docente) => {
    setSelectedDocente(docente)
    setFormData({
      dni: docente.dni || '',
      nombres: docente.nombreCompleto?.split(' ')[0] || '',
      apellidos: docente.nombreCompleto?.split(' ').slice(1).join(' ') || '',
      email: docente.email || '',
      password: '',
      telefono: docente.telefono,
      direccion: docente.direccion,
      activo: docente.activo
    })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    // Validaciones
    const validations = {
      dni: validateDNI(formData.dni),
      nombres: validateRequired(formData.nombres, 'Nombres'),
      apellidos: validateRequired(formData.apellidos, 'Apellidos'),
      email: validateEmail(formData.email)
    }
    
    const validationResult = validateFields(validations)
    if (!validationResult.isValid) {
      toast.error(validationResult.error || 'Complete todos los campos requeridos')
      return
    }
    
    if (!selectedDocente) {
      const passwordValidation = validatePassword(formData.password, true)
      if (!passwordValidation.isValid) {
        toast.error(passwordValidation.error || 'Contraseña inválida')
        return
      }
    }

    try {
      setSubmitting(true)
      if (selectedDocente) {
        await adminService.actualizarDocente(selectedDocente.id, formData)
        toast.success('Docente actualizado exitosamente')
      } else {
        await adminService.crearDocente(formData)
        toast.success('Docente creado exitosamente')
      }
      setShowModal(false)
      loadDocentes()
    } catch (error: any) {
      const errorMessage = extractErrorMessage(error)
      toast.error(errorMessage)
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'nombreCompleto',
      header: 'Nombre',
      render: (item: Docente) => <span className="font-medium">{item.nombreCompleto}</span>
    },
    {
      key: 'email',
      header: 'Email',
      render: (item: Docente) => <span>{item.email}</span>
    },
    {
      key: 'activo',
      header: 'Estado',
      render: (item: Docente) => (
        <Badge variant={item.activo ? 'success' : 'error'} size="sm">
          {item.activo ? 'Activo' : 'Inactivo'}
        </Badge>
      )
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: Docente) => (
        <Button
          variant="secondary"
          size="sm"
          onClick={() => handleEdit(item)}
        >
          Editar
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
            <h1 className="text-3xl font-bold text-gray-900">Docentes</h1>
            <p className="text-gray-600 mt-1">Gestión de docentes</p>
          </div>
          <Button onClick={handleCreate}>+ Nuevo Docente</Button>
        </div>

        <Card>
          <Table
            data={docentes}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay docentes registrados"
          />
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title={selectedDocente ? 'Editar Docente' : 'Nuevo Docente'}
          size="lg"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting}>
                {selectedDocente ? 'Actualizar' : 'Crear'}
              </Button>
            </>
          }
        >
          <div className="grid grid-cols-2 gap-4">
            <Input
              label="DNI"
              value={formData.dni}
              onChange={(e) => setFormData({ ...formData, dni: e.target.value })}
              required
            />
            <Input
              label="Email"
              type="email"
              value={formData.email}
              onChange={(e) => setFormData({ ...formData, email: e.target.value })}
              required
            />
            <Input
              label="Nombres"
              value={formData.nombres}
              onChange={(e) => setFormData({ ...formData, nombres: e.target.value })}
              required
            />
            <Input
              label="Apellidos"
              value={formData.apellidos}
              onChange={(e) => setFormData({ ...formData, apellidos: e.target.value })}
              required
            />
            {!selectedDocente && (
              <Input
                label="Contraseña"
                type="password"
                value={formData.password}
                onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                required
                helperText="Mínimo 6 caracteres"
              />
            )}
            <Input
              label="Teléfono"
              value={formData.telefono || ''}
              onChange={(e) => setFormData({ ...formData, telefono: e.target.value })}
            />
            <Input
              label="Dirección"
              value={formData.direccion || ''}
              onChange={(e) => setFormData({ ...formData, direccion: e.target.value })}
            />
            <Input
              label="Especialidad"
              value={formData.especialidad || ''}
              onChange={(e) => setFormData({ ...formData, especialidad: e.target.value })}
            />
          </div>
        </Modal>
      </div>
    </Layout>
  )
}
