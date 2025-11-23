'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Input from '@/components/ui/Input'
import Select from '@/components/ui/Select'
import Badge from '@/components/ui/Badge'
import Pagination from '@/components/ui/Pagination'
import adminService, { PageResponse } from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

interface AuditoriaItem {
  id: number
  timestamp: string
  usuarioEmail: string
  accion: string
  entidadAfectada: string
  entidadId: number
  exito: boolean
  ipAddress?: string
}

export default function AuditoriaPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [auditoria, setAuditoria] = useState<PageResponse<AuditoriaItem>>({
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
  const [filters, setFilters] = useState({
    fechaInicio: '',
    fechaFin: '',
    accion: '',
    entidadAfectada: ''
  })

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/admin/dashboard', icon: '🏠' }]
    },
    {
      title: 'Sistema',
      items: [
        { name: 'Configuración', href: '/admin/configuracion', icon: '⚙️' },
        { name: 'Auditoría', href: '/admin/auditoria', icon: '📋' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('ADMINISTRACION')) {
      router.push('/login')
      return
    }
    loadAuditoria()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage, filters])

  const loadAuditoria = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerAuditoria(currentPage, 50, {
        fechaInicio: filters.fechaInicio || undefined,
        fechaFin: filters.fechaFin || undefined,
        accion: filters.accion || undefined,
        entidadAfectada: filters.entidadAfectada || undefined
      })
      setAuditoria(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar auditoría')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleExportPDF = async () => {
    try {
      const blob = await adminService.exportarAuditoriaPDF({
        fechaInicio: filters.fechaInicio || undefined,
        fechaFin: filters.fechaFin || undefined,
        accion: filters.accion || undefined,
        entidadAfectada: filters.entidadAfectada || undefined
      })
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `auditoria_${format(new Date(), 'yyyyMMdd')}.pdf`
      document.body.appendChild(a)
      a.click()
      window.URL.revokeObjectURL(url)
      document.body.removeChild(a)
      toast.success('PDF exportado exitosamente')
    } catch (error) {
      toast.error('Error al exportar PDF')
    }
  }

  const columns = useMemo(() => [
    {
      key: 'timestamp',
      header: 'Fecha/Hora',
      render: (item: AuditoriaItem) => (
        <span>{item.timestamp ? format(new Date(item.timestamp), 'dd/MM/yyyy HH:mm') : '-'}</span>
      )
    },
    {
      key: 'usuarioEmail',
      header: 'Usuario',
      render: (item: AuditoriaItem) => <span>{item.usuarioEmail || '-'}</span>
    },
    {
      key: 'accion',
      header: 'Acción',
      render: (item: AuditoriaItem) => (
        <Badge variant="info" size="sm">{item.accion || '-'}</Badge>
      )
    },
    {
      key: 'entidadAfectada',
      header: 'Entidad',
      render: (item: AuditoriaItem) => <span>{item.entidadAfectada || '-'}</span>
    },
    {
      key: 'exito',
      header: 'Estado',
      render: (item: AuditoriaItem) => (
        <Badge variant={item.exito ? 'success' : 'error'} size="sm">
          {item.exito ? 'Éxito' : 'Error'}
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
            <h1 className="text-3xl font-bold text-gray-900">Auditoría</h1>
            <p className="text-gray-600 mt-1">Registro de actividades del sistema</p>
          </div>
          <Button onClick={handleExportPDF}>📄 Exportar PDF</Button>
        </div>

        <Card className="mb-6" padding="md">
          <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
            <Input
              label="Fecha Inicio"
              type="date"
              value={filters.fechaInicio}
              onChange={(e) => setFilters({ ...filters, fechaInicio: e.target.value })}
            />
            <Input
              label="Fecha Fin"
              type="date"
              value={filters.fechaFin}
              onChange={(e) => setFilters({ ...filters, fechaFin: e.target.value })}
            />
            <Select
              label="Acción"
              value={filters.accion}
              onChange={(e) => setFilters({ ...filters, accion: e.target.value })}
              options={[
                { value: '', label: 'Todas' },
                { value: 'CREAR', label: 'Crear' },
                { value: 'ACTUALIZAR', label: 'Actualizar' },
                { value: 'ELIMINAR', label: 'Eliminar' },
                { value: 'LOGIN', label: 'Login' },
                { value: 'LOGOUT', label: 'Logout' }
              ]}
            />
            <Input
              label="Entidad"
              value={filters.entidadAfectada}
              onChange={(e) => setFilters({ ...filters, entidadAfectada: e.target.value })}
              placeholder="Ej: Usuario, Docente"
            />
          </div>
        </Card>

        <Card>
          <Table
            data={auditoria.content}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay registros de auditoría"
          />
          {auditoria.totalPages > 1 && (
            <div className="mt-4 flex justify-center">
              <Pagination
                currentPage={auditoria.currentPage + 1}
                totalPages={auditoria.totalPages}
                onPageChange={(page) => setCurrentPage(page - 1)}
              />
            </div>
          )}
        </Card>
      </div>
    </Layout>
  )
}
