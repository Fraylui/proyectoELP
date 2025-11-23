'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Badge from '@/components/ui/Badge'
import Modal from '@/components/ui/Modal'
import docenteService from '@/lib/api/docenteService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Pago } from '@/types'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function PagosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [pagos, setPagos] = useState<Pago[]>([])
  const [loading, setLoading] = useState(true)
  const [showDetalleModal, setShowDetalleModal] = useState(false)
  const [selectedPago, setSelectedPago] = useState<Pago | null>(null)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/docente/dashboard', icon: '🏠' }]
    },
    {
      title: 'Documentos y Pagos',
      items: [
        { name: 'Documentos', href: '/docente/documentos', icon: '📄' },
        { name: 'Pagos', href: '/docente/pagos', icon: '💰' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('DOCENTE')) {
      router.push('/login')
      return
    }
    loadPagos()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadPagos = async () => {
    try {
      setLoading(true)
      const data = await docenteService.obtenerPagos()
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

  const handleViewDetalle = async (pago: Pago) => {
    try {
      const detalle = await docenteService.obtenerDetallePago(pago.id)
      setSelectedPago(detalle)
      setShowDetalleModal(true)
    } catch (error) {
      toast.error('Error al cargar detalle del pago')
    }
  }

  const columns = useMemo(() => [
    {
      key: 'fecha',
      header: 'Fecha',
      render: (item: Pago) => (
        <span>{item.fecha ? format(new Date(item.fecha), 'dd/MM/yyyy') : '-'}</span>
      )
    },
    {
      key: 'concepto',
      header: 'Concepto',
      render: (item: Pago) => <span className="font-medium">{item.concepto}</span>
    },
    {
      key: 'monto',
      header: 'Monto',
      render: (item: Pago) => (
        <span className="font-semibold text-green-600">${item.monto.toFixed(2)}</span>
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
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: Pago) => (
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
          <h1 className="text-3xl font-bold text-gray-900">Pagos</h1>
          <p className="text-gray-600 mt-1">Historial de pagos</p>
        </div>

        <Card>
          <Table
            data={pagos}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay pagos registrados"
          />
        </Card>

        <Modal
          isOpen={showDetalleModal}
          onClose={() => setShowDetalleModal(false)}
          title={`Detalle del Pago: ${selectedPago?.concepto}`}
          size="md"
        >
          {selectedPago && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 mb-1">Monto</p>
                <p className="text-2xl font-bold text-green-600">${selectedPago.monto.toFixed(2)}</p>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <p className="text-sm text-gray-600 mb-1">Fecha</p>
                  <p className="text-gray-900">
                    {selectedPago.fecha ? format(new Date(selectedPago.fecha), 'dd/MM/yyyy') : '-'}
                  </p>
                </div>
                <div>
                  <p className="text-sm text-gray-600 mb-1">Estado</p>
                  <Badge variant={selectedPago.estado === 'PAGADO' ? 'success' : 'warning'}>
                    {selectedPago.estado}
                  </Badge>
                </div>
                {selectedPago.referenciaBancaria && (
                  <div>
                    <p className="text-sm text-gray-600 mb-1">Referencia Bancaria</p>
                    <p className="text-gray-900 font-mono">{selectedPago.referenciaBancaria}</p>
                  </div>
                )}
                {selectedPago.periodoNombre && (
                  <div>
                    <p className="text-sm text-gray-600 mb-1">Periodo</p>
                    <p className="text-gray-900">{selectedPago.periodoNombre}</p>
                  </div>
                )}
              </div>
            </div>
          )}
        </Modal>
      </div>
    </Layout>
  )
}
