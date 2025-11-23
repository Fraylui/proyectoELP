'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Badge from '@/components/ui/Badge'
import ConfirmDialog from '@/components/ui/ConfirmDialog'
import adminService from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

interface Respaldo {
  nombre: string
  fechaCreacion: string
  tamaño: number
  tipo?: string
}

export default function RespaldosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [respaldos, setRespaldos] = useState<Respaldo[]>([])
  const [loading, setLoading] = useState(true)
  const [showConfirmDialog, setShowConfirmDialog] = useState(false)
  const [selectedRespaldo, setSelectedRespaldo] = useState<Respaldo | null>(null)
  const [creating, setCreating] = useState(false)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/admin/dashboard', icon: '🏠' }]
    },
    {
      title: 'Gestión',
      items: [
        { name: 'Documentos', href: '/admin/documentos', icon: '📄' },
        { name: 'Respaldos', href: '/admin/respaldos', icon: '💾' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('ADMINISTRACION')) {
      router.push('/login')
      return
    }
    loadRespaldos()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadRespaldos = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerRespaldos()
      setRespaldos(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar respaldos')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleCrearRespaldo = async () => {
    try {
      setCreating(true)
      await adminService.crearRespaldo()
      toast.success('Respaldo creado exitosamente')
      loadRespaldos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al crear respaldo')
    } finally {
      setCreating(false)
    }
  }

  const handleDescargar = async (respaldo: Respaldo) => {
    try {
      const blob = await adminService.descargarRespaldo(respaldo.nombre)
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = respaldo.nombre
      document.body.appendChild(a)
      a.click()
      window.URL.revokeObjectURL(url)
      document.body.removeChild(a)
      toast.success('Respaldo descargado exitosamente')
    } catch (error) {
      toast.error('Error al descargar respaldo')
    }
  }

  const handleEliminar = (respaldo: Respaldo) => {
    setSelectedRespaldo(respaldo)
    setShowConfirmDialog(true)
  }

  const handleConfirmEliminar = async () => {
    if (!selectedRespaldo) return

    try {
      await adminService.eliminarRespaldo(selectedRespaldo.nombre)
      toast.success('Respaldo eliminado exitosamente')
      setShowConfirmDialog(false)
      loadRespaldos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al eliminar respaldo')
    }
  }

  const formatFileSize = (bytes: number): string => {
    if (bytes === 0) return '0 Bytes'
    const k = 1024
    const sizes = ['Bytes', 'KB', 'MB', 'GB']
    const i = Math.floor(Math.log(bytes) / Math.log(k))
    return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i]
  }

  const columns = useMemo(() => [
    {
      key: 'nombre',
      header: 'Nombre',
      render: (item: Respaldo) => <span className="font-medium">{item.nombre}</span>
    },
    {
      key: 'fechaCreacion',
      header: 'Fecha de Creación',
      render: (item: Respaldo) => (
        <span>{item.fechaCreacion ? format(new Date(item.fechaCreacion), 'dd/MM/yyyy HH:mm') : '-'}</span>
      )
    },
    {
      key: 'tamaño',
      header: 'Tamaño',
      render: (item: Respaldo) => <span>{formatFileSize(item.tamaño || 0)}</span>
    },
    {
      key: 'tipo',
      header: 'Tipo',
      render: (item: Respaldo) => <span>{item.tipo || 'SQL'}</span>
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: Respaldo) => (
        <div className="flex gap-2">
          <Button
            variant="primary"
            size="sm"
            onClick={() => handleDescargar(item)}
          >
            Descargar
          </Button>
          <Button
            variant="danger"
            size="sm"
            onClick={() => handleEliminar(item)}
          >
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
        <div className="mb-6 flex justify-between items-center">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">Respaldos</h1>
            <p className="text-gray-600 mt-1">Gestión de respaldos de la base de datos</p>
          </div>
          <Button onClick={handleCrearRespaldo} isLoading={creating}>
            + Crear Respaldo
          </Button>
        </div>

        <Card>
          <Table
            data={respaldos}
            columns={columns}
            keyExtractor={(item) => item.nombre}
            loading={loading}
            emptyMessage="No hay respaldos disponibles"
          />
        </Card>

        <ConfirmDialog
          isOpen={showConfirmDialog}
          onClose={() => setShowConfirmDialog(false)}
          onConfirm={handleConfirmEliminar}
          title="Eliminar Respaldo"
          message={`¿Está seguro de eliminar el respaldo "${selectedRespaldo?.nombre}"? Esta acción no se puede deshacer.`}
          confirmText="Eliminar"
          cancelText="Cancelar"
          variant="danger"
        />
      </div>
    </Layout>
  )
}
