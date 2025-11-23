'use client'

import { useEffect, useState } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import Badge from '@/components/ui/Badge'
import docenteService from '@/lib/api/docenteService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Docente } from '@/types'
import { MenuSection } from '@/components/layout/Sidebar'

export default function PerfilPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [docente, setDocente] = useState<Docente | null>(null)
  const [loading, setLoading] = useState(true)
  const [editing, setEditing] = useState(false)
  const [formData, setFormData] = useState({
    telefono: '',
    direccion: ''
  })
  const [submitting, setSubmitting] = useState(false)

  const menuItems: MenuSection[] = [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/docente/dashboard', icon: '🏠' }]
    },
    {
      title: 'Mi Cuenta',
      items: [
        { name: 'Perfil', href: '/docente/perfil', icon: '👤' }
      ]
    }
  ]

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('DOCENTE')) {
      router.push('/login')
      return
    }
    loadPerfil()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadPerfil = async () => {
    try {
      setLoading(true)
      const data = await docenteService.obtenerPerfil()
      setDocente(data)
      setFormData({
        telefono: data.telefono || '',
        direccion: data.direccion || ''
      })
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar perfil')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleSubmit = async () => {
    try {
      setSubmitting(true)
      await docenteService.actualizarPerfil(formData)
      toast.success('Perfil actualizado exitosamente')
      setEditing(false)
      loadPerfil()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al actualizar perfil')
    } finally {
      setSubmitting(false)
    }
  }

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
      <div className="max-w-4xl mx-auto">
        <div className="mb-6">
          <h1 className="text-3xl font-bold text-gray-900">Mi Perfil</h1>
          <p className="text-gray-600 mt-1">Información personal</p>
        </div>

        <Card shadow="lg" padding="lg">
          {docente && (
            <div className="space-y-6">
              <div className="flex justify-between items-start">
                <div>
                  <h2 className="text-2xl font-bold text-gray-900">{docente.nombreCompleto}</h2>
                  <p className="text-gray-600 mt-1">{docente.email}</p>
                </div>
                <Badge variant={docente.activo ? 'success' : 'error'}>
                  {docente.activo ? 'Activo' : 'Inactivo'}
                </Badge>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-6 pt-6 border-t border-gray-200">
                <div>
                  <p className="text-sm text-gray-600 mb-1">DNI</p>
                  <p className="text-gray-900 font-medium">{docente.dni || '-'}</p>
                </div>
                <div>
                  <p className="text-sm text-gray-600 mb-1">Email</p>
                  <p className="text-gray-900">{docente.email}</p>
                </div>
                {editing ? (
                  <>
                    <Input
                      label="Teléfono"
                      value={formData.telefono}
                      onChange={(e) => setFormData({ ...formData, telefono: e.target.value })}
                    />
                    <Input
                      label="Dirección"
                      value={formData.direccion}
                      onChange={(e) => setFormData({ ...formData, direccion: e.target.value })}
                    />
                  </>
                ) : (
                  <>
                    <div>
                      <p className="text-sm text-gray-600 mb-1">Teléfono</p>
                      <p className="text-gray-900">{docente.telefono || '-'}</p>
                    </div>
                    <div>
                      <p className="text-sm text-gray-600 mb-1">Dirección</p>
                      <p className="text-gray-900">{docente.direccion || '-'}</p>
                    </div>
                  </>
                )}
              </div>

              <div className="flex gap-3 pt-6 border-t border-gray-200">
                {editing ? (
                  <>
                    <Button variant="secondary" onClick={() => {
                      setEditing(false)
                      loadPerfil()
                    }}>
                      Cancelar
                    </Button>
                    <Button onClick={handleSubmit} isLoading={submitting}>
                      Guardar
                    </Button>
                  </>
                ) : (
                  <Button onClick={() => setEditing(true)}>
                    Editar Perfil
                  </Button>
                )}
              </div>
            </div>
          )}
        </Card>
      </div>
    </Layout>
  )
}

