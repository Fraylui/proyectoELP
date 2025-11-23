'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Badge from '@/components/ui/Badge'
import Input from '@/components/ui/Input'
import Pagination from '@/components/ui/Pagination'
import adminService from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function DocumentosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [documentos, setDocumentos] = useState<any[]>([])
  const [loading, setLoading] = useState(true)
  const [currentPage, setCurrentPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [filters, setFilters] = useState({
    tipo: '',
    remitenteId: '',
    destinatarioId: ''
  })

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
    loadDocumentos()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage, filters])

  const loadDocumentos = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerDocumentos(currentPage, 20, {
        tipo: filters.tipo || undefined,
        remitenteId: filters.remitenteId ? parseInt(filters.remitenteId) : undefined,
        destinatarioId: filters.destinatarioId ? parseInt(filters.destinatarioId) : undefined
      })
      setDocumentos(data.content || [])
      setTotalPages(data.totalPages || 0)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar documentos')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleViewDetalle = async (documento: any) => {
    try {
      const detalle = await adminService.obtenerDocumento(documento.id)
      // Mostrar detalle en un modal o página separada
      toast.info(`Documento: ${detalle.nombre || detalle.titulo}`)
    } catch (error) {
      toast.error('Error al cargar detalle del documento')
    }
  }

  const columns = useMemo(() => [
    {
      key: 'nombre',
      header: 'Documento',
      render: (item: any) => <span className="font-medium">{item.nombre || item.titulo || '-'}</span>
    },
    {
      key: 'tipo',
      header: 'Tipo',
      render: (item: any) => <span>{item.tipo || item.tipoDocumento || '-'}</span>
    },
    {
      key: 'fechaSubida',
      header: 'Fecha',
      render: (item: any) => (
        <span>{item.fechaSubida ? format(new Date(item.fechaSubida), 'dd/MM/yyyy') : '-'}</span>
      )
    },
    {
      key: 'remitente',
      header: 'Remitente',
      render: (item: any) => <span>{item.remitenteNombre || '-'}</span>
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: any) => (
        <Button
          variant="secondary"
          size="sm"
          onClick={() => handleViewDetalle(item)}
        >
          Ver Detalle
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
        <div className="mb-6">
          <h1 className="text-3xl font-bold text-gray-900">Documentos</h1>
          <p className="text-gray-600 mt-1">Gestión de documentos del sistema</p>
        </div>

        <Card className="mb-6">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <Input
              label="Tipo de Documento"
              value={filters.tipo}
              onChange={(e) => setFilters({ ...filters, tipo: e.target.value })}
              placeholder="Filtrar por tipo..."
            />
            <Input
              label="ID Remitente"
              type="number"
              value={filters.remitenteId}
              onChange={(e) => setFilters({ ...filters, remitenteId: e.target.value })}
              placeholder="ID del remitente..."
            />
            <Input
              label="ID Destinatario"
              type="number"
              value={filters.destinatarioId}
              onChange={(e) => setFilters({ ...filters, destinatarioId: e.target.value })}
              placeholder="ID del destinatario..."
            />
          </div>
        </Card>

        <Card>
          <Table
            data={documentos}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay documentos registrados"
          />
          {totalPages > 1 && (
            <div className="mt-4">
              <Pagination
                currentPage={currentPage + 1}
                totalPages={totalPages}
                onPageChange={(page) => setCurrentPage(page - 1)}
              />
            </div>
          )}
        </Card>
      </div>
    </Layout>
  )
}
