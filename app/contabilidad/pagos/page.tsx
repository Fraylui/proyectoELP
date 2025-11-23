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
import ConfirmDialog from '@/components/ui/ConfirmDialog'
import contabilidadService from '@/lib/api/contabilidadService'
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
  const [showModal, setShowModal] = useState(false)
  const [showConfirmDialog, setShowConfirmDialog] = useState(false)
  const [selectedPago, setSelectedPago] = useState<Pago | null>(null)
  const [accion, setAccion] = useState<'aprobar' | 'rechazar' | 'marcar-pagado' | 'ajustar'>('aprobar')
  const [motivo, setMotivo] = useState('')
  const [referenciaBancaria, setReferenciaBancaria] = useState('')
  const [montoAjuste, setMontoAjuste] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/contabilidad/dashboard', icon: '🏠' }]
    },
    {
      title: 'Gestión',
      items: [
        { name: 'Pagos', href: '/contabilidad/pagos', icon: '💰' },
        { name: 'Cortes', href: '/contabilidad/cortes', icon: '📊' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('CONTABILIDAD')) {
      router.push('/login')
      return
    }
    loadPagos()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadPagos = async () => {
    try {
      setLoading(true)
      const data = await contabilidadService.obtenerPagos()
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

  const handleAprobar = (pago: Pago) => {
    setSelectedPago(pago)
    setAccion('aprobar')
    setShowConfirmDialog(true)
  }

  const handleRechazar = (pago: Pago) => {
    setSelectedPago(pago)
    setAccion('rechazar')
    setMotivo('')
    setShowModal(true)
  }

  const handleMarcarPagado = (pago: Pago) => {
    setSelectedPago(pago)
    setAccion('marcar-pagado')
    setReferenciaBancaria('')
    setShowModal(true)
  }

  const handleAjustar = (pago: Pago) => {
    setSelectedPago(pago)
    setAccion('ajustar')
    setMontoAjuste('')
    setMotivo('')
    setShowModal(true)
  }

  const handleConfirm = async () => {
    if (!selectedPago) return

    try {
      setSubmitting(true)
      await contabilidadService.aprobarPago(selectedPago.id)
      toast.success('Pago aprobado exitosamente')
      setShowConfirmDialog(false)
      loadPagos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al aprobar pago')
    } finally {
      setSubmitting(false)
    }
  }

  const handleSubmit = async () => {
    if (!selectedPago) return

    try {
      setSubmitting(true)
      switch (accion) {
        case 'rechazar':
          if (!motivo.trim()) {
            toast.error('El motivo es requerido')
            return
          }
          await contabilidadService.rechazarPago(selectedPago.id, motivo)
          toast.success('Pago rechazado')
          break
        case 'marcar-pagado':
          await contabilidadService.marcarComoPagado(selectedPago.id, referenciaBancaria || undefined)
          toast.success('Pago marcado como pagado')
          break
        case 'ajustar':
          if (!montoAjuste || !motivo.trim()) {
            toast.error('Complete todos los campos requeridos')
            return
          }
          await contabilidadService.aplicarAjuste(selectedPago.id, {
            montoAjuste: parseFloat(montoAjuste),
            motivo
          })
          toast.success('Ajuste aplicado exitosamente')
          break
      }
      setShowModal(false)
      loadPagos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al procesar pago')
    } finally {
      setSubmitting(false)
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
      key: 'docenteNombre',
      header: 'Docente',
      render: (item: Pago) => <span>{item.docenteNombre || '-'}</span>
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
          'CANCELADO': 'error',
          'APROBADO': 'info'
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
        <div className="flex gap-2 flex-wrap">
          {item.estado === 'PENDIENTE' && (
            <>
              <Button
                variant="primary"
                size="sm"
                onClick={() => handleAprobar(item)}
              >
                Aprobar
              </Button>
              <Button
                variant="error"
                size="sm"
                onClick={() => handleRechazar(item)}
              >
                Rechazar
              </Button>
            </>
          )}
          {item.estado === 'APROBADO' && (
            <Button
              variant="success"
              size="sm"
              onClick={() => handleMarcarPagado(item)}
            >
              Marcar Pagado
            </Button>
          )}
          <Button
            variant="secondary"
            size="sm"
            onClick={() => handleAjustar(item)}
          >
            Ajustar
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
        <div className="mb-6">
          <h1 className="text-3xl font-bold text-gray-900">Pagos</h1>
          <p className="text-gray-600 mt-1">Gestión de pagos</p>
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
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title={
            accion === 'rechazar' ? 'Rechazar Pago' :
            accion === 'marcar-pagado' ? 'Marcar como Pagado' :
            'Aplicar Ajuste'
          }
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button
                onClick={handleSubmit}
                isLoading={submitting}
                variant={accion === 'rechazar' ? 'error' : 'primary'}
              >
                {accion === 'rechazar' ? 'Rechazar' :
                 accion === 'marcar-pagado' ? 'Marcar Pagado' :
                 'Aplicar Ajuste'}
              </Button>
            </>
          }
        >
          {selectedPago && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 mb-1">Concepto</p>
                <p className="text-gray-900 font-medium">{selectedPago.concepto}</p>
              </div>
              <div>
                <p className="text-sm text-gray-600 mb-1">Monto</p>
                <p className="text-gray-900 font-semibold text-lg">${selectedPago.monto.toFixed(2)}</p>
              </div>
              {accion === 'rechazar' && (
                <Input
                  label="Motivo de rechazo"
                  value={motivo}
                  onChange={(e) => setMotivo(e.target.value)}
                  required
                />
              )}
              {accion === 'marcar-pagado' && (
                <Input
                  label="Referencia Bancaria (opcional)"
                  value={referenciaBancaria}
                  onChange={(e) => setReferenciaBancaria(e.target.value)}
                />
              )}
              {accion === 'ajustar' && (
                <>
                  <Input
                    label="Monto de Ajuste"
                    type="number"
                    step="0.01"
                    value={montoAjuste}
                    onChange={(e) => setMontoAjuste(e.target.value)}
                    required
                  />
                  <Input
                    label="Motivo del Ajuste"
                    value={motivo}
                    onChange={(e) => setMotivo(e.target.value)}
                    required
                  />
                </>
              )}
            </div>
          )}
        </Modal>

        <ConfirmDialog
          isOpen={showConfirmDialog}
          onClose={() => setShowConfirmDialog(false)}
          onConfirm={handleConfirm}
          title="Aprobar Pago"
          message={`¿Está seguro de aprobar el pago de $${selectedPago?.monto.toFixed(2)}?`}
          confirmText="Aprobar"
          cancelText="Cancelar"
          isLoading={submitting}
        />
      </div>
    </Layout>
  )
}

