'use client'

import { useEffect, useState, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import Layout from '@/components/layout/Layout'
import Card from '@/components/ui/Card'
import Table from '@/components/ui/Table'
import Button from '@/components/ui/Button'
import Modal from '@/components/ui/Modal'
import Input from '@/components/ui/Input'
import Badge from '@/components/ui/Badge'
import docenteService from '@/lib/api/docenteService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Documento } from '@/types'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function DocumentosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [documentos, setDocumentos] = useState<Documento[]>([])
  const [loading, setLoading] = useState(true)
  const [showFirmaModal, setShowFirmaModal] = useState(false)
  const [selectedDocumento, setSelectedDocumento] = useState<Documento | null>(null)
  const [password, setPassword] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [{ name: 'Dashboard', href: '/docente/dashboard', icon: '🏠' }]
    },
    {
      title: 'Actividades',
      items: [
        { name: 'Horarios', href: '/docente/horarios', icon: '📅' },
        { name: 'Asistencias', href: '/docente/asistencias', icon: '⏰' }
      ]
    },
    {
      title: 'Documentos y Pagos',
      items: [
        { name: 'Documentos', href: '/docente/documentos', icon: '📄' },
        { name: 'Pagos', href: '/docente/pagos', icon: '💰' }
      ]
    },
    {
      title: 'Solicitudes',
      items: [
        { name: 'Permisos', href: '/docente/permisos', icon: '📝' },
        { name: 'Trámites', href: '/docente/tramites', icon: '📋' }
      ]
    },
    {
      title: 'Mi Cuenta',
      items: [
        { name: 'Perfil', href: '/docente/perfil', icon: '👤' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('DOCENTE')) {
      router.push('/login')
      return
    }
    loadDocumentos()
  }, [authLoading, isAuthenticated, hasRole, router])

  const loadDocumentos = async () => {
    try {
      setLoading(true)
      const data = await docenteService.obtenerDocumentos()
      setDocumentos(data)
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

  const handleDescargar = async (id: number) => {
    try {
      const blob = await docenteService.descargarDocumento(id)
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `documento_${id}.pdf`
      document.body.appendChild(a)
      a.click()
      window.URL.revokeObjectURL(url)
      document.body.removeChild(a)
      toast.success('Documento descargado')
      await docenteService.marcarDocumentoVisto(id)
      loadDocumentos()
    } catch (error) {
      toast.error('Error al descargar documento')
    }
  }

  const handleFirmar = (documento: Documento) => {
    setSelectedDocumento(documento)
    setPassword('')
    setShowFirmaModal(true)
  }

  const handleSubmitFirma = async () => {
    if (!selectedDocumento || !password) {
      toast.error('La contraseña es requerida')
      return
    }

    try {
      setSubmitting(true)
      await docenteService.firmarDocumento(selectedDocumento.id, password)
      toast.success('Documento firmado exitosamente')
      setShowFirmaModal(false)
      loadDocumentos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al firmar documento')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'nombre',
      header: 'Documento',
      render: (item: Documento) => <span className="font-medium">{item.nombre}</span>
    },
    {
      key: 'tipo',
      header: 'Tipo',
      render: (item: Documento) => <span>{item.tipo}</span>
    },
    {
      key: 'fechaSubida',
      header: 'Fecha',
      render: (item: Documento) => (
        <span>{item.fechaSubida ? format(new Date(item.fechaSubida), 'dd/MM/yyyy') : '-'}</span>
      )
    },
    {
      key: 'actions',
      header: 'Acciones',
      render: (item: Documento) => (
        <div className="flex gap-2">
          <Button
            variant="secondary"
            size="sm"
            onClick={() => handleDescargar(item.id)}
          >
            Descargar
          </Button>
          {item.url && (
            <Button
              variant="primary"
              size="sm"
              onClick={() => handleFirmar(item)}
            >
              Firmar
            </Button>
          )}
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
          <h1 className="text-3xl font-bold text-gray-900">Documentos</h1>
          <p className="text-gray-600 mt-1">Documentos recibidos</p>
        </div>

        <Card>
          <Table
            data={documentos}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay documentos disponibles"
          />
        </Card>

        <Modal
          isOpen={showFirmaModal}
          onClose={() => setShowFirmaModal(false)}
          title="Firmar Documento"
          size="sm"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowFirmaModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmitFirma} isLoading={submitting}>
                Firmar
              </Button>
            </>
          }
        >
          <div className="space-y-4">
            <p className="text-sm text-gray-600">
              Para firmar el documento <strong>{selectedDocumento?.nombre}</strong>, ingresa tu contraseña:
            </p>
            <Input
              label="Contraseña"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>
        </Modal>
      </div>
    </Layout>
  )
}
