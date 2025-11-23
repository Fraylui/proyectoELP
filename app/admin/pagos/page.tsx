'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Badge from '@/components/ui/Badge'
import Pagination from '@/components/ui/Pagination'
import adminService, { PageResponse } from '@/lib/api/adminService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Pago } from '@/types'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function PagosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [pagos, setPagos] = useState<PageResponse<Pago>>({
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

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/admin/dashboard', icon: '🏠' }]
    },
    {
      title: 'Finanzas',
      items: [
        { name: 'Pagos', href: '/admin/pagos', icon: '💰' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('ADMINISTRACION')) {
      router.push('/login')
      return
    }
    loadPagos()
  }, [authLoading, isAuthenticated, hasRole, router, currentPage])

  const loadPagos = async () => {
    try {
      setLoading(true)
      const data = await adminService.obtenerPagos(currentPage, 20)
      setPagos(data)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar pagos')
      }
    } finally {
      setLoading(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'docenteNombre',
      header: 'Docente',
      render: (item: Pago) => <span className="font-medium">{item.docenteNombre || '-'}</span>
    },
    {
      key: 'concepto',
      header: 'Concepto',
      render: (item: Pago) => <span>{item.concepto}</span>
    },
    {
      key: 'monto',
      header: 'Monto',
      render: (item: Pago) => (
        <span className="font-semibold">${item.monto.toFixed(2)}</span>
      )
    },
    {
      key: 'fecha',
      header: 'Fecha',
      render: (item: Pago) => (
        <span>{item.fecha ? format(new Date(item.fecha), 'dd/MM/yyyy') : '-'}</span>
      )
    },
    {
      key: 'estado',
      header: 'Estado',
      render: (item: Pago) => {
        const variants: Record<string, 'success' | 'warning' | 'error' | 'default'> = {
          'PAGADO': 'success',
          'PENDIENTE': 'warning',
          'CANCELADO': 'error'
        }
        return (
          <Badge variant={variants[item.estado] || 'default'} size="sm">
            {item.estado}
          </Badge>
        )
      }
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
          <h1 className="text-3xl font-bold text-gray-900">Pagos</h1>
          <p className="text-gray-600 mt-1">Visualización de pagos del sistema</p>
        </div>

        <Card>
          <Table
            data={pagos.content}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay pagos registrados"
          />
          {pagos.totalPages > 1 && (
            <div className="mt-4 flex justify-center">
              <Pagination
                currentPage={pagos.currentPage + 1}
                totalPages={pagos.totalPages}
                onPageChange={(page) => setCurrentPage(page - 1)}
              />
            </div>
          )}
        </Card>
      </div>
    </Layout>
  )
}
