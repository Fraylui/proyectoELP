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
import academicaService from '@/lib/api/academicaService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Permiso, Docente } from '@/types'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function PermisosPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [permisos, setPermisos] = useState<Permiso[]>([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [showReasignarModal, setShowReasignarModal] = useState(false)
  const [selectedPermiso, setSelectedPermiso] = useState<Permiso | null>(null)
  const [accion, setAccion] = useState<'aprobar' | 'rechazar'>('aprobar')
  const [observaciones, setObservaciones] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [filters, setFilters] = useState({
    tipo: 'pendientes', // pendientes | todas | aprobados | rechazados
    fechaDesde: '',
    fechaHasta: '',
    docenteNombre: '',
    estado: ''
  })
  const [docentes, setDocentes] = useState<Docente[]>([])
  const [docentesDisponibles, setDocentesDisponibles] = useState<Docente[]>([])
  const [reasignacionData, setReasignacionData] = useState({
    docenteDestinoId: ''
  })

  const menuItems: MenuSection[] = useMemo(() => [
    {
      title: 'Principal',
      items: [
        { name: 'Dashboard', href: '/academica/dashboard', icon: '🏠' }
      ]
    },
    {
      title: 'Gestión Académica',
      items: [
        { name: 'Asistencias', href: '/academica/asistencias', icon: '⏰' },
        { name: 'Permisos', href: '/academica/permisos', icon: '📝' },
        { name: 'Horarios', href: '/academica/horarios', icon: '📅' },
        { name: 'Asignaciones', href: '/academica/asignaciones', icon: '📋' }
      ]
    },
    {
      title: 'Catálogos',
      items: [
        { name: 'Cursos', href: '/academica/cursos', icon: '📚' },
        { name: 'Carreras', href: '/academica/carreras', icon: '🎓' },
        { name: 'Periodos', href: '/academica/periodos', icon: '📆' },
        { name: 'Aulas', href: '/academica/aulas', icon: '🏫' }
      ]
    }
  ], [])

  useEffect(() => {
    if (authLoading) return
    if (!isAuthenticated || !hasRole('ACADEMICA')) {
      router.push('/login')
      return
    }
    loadPermisos()
    loadSelectData()
  }, [authLoading, isAuthenticated, hasRole, router, filters])

  const loadSelectData = async () => {
    try {
      const docentesData = await academicaService.obtenerDocentes()
      setDocentes(docentesData || [])
    } catch (error) {
      console.error('Error loading select data:', error)
    }
  }

  const loadPermisos = async () => {
    try {
      setLoading(true)
      let data: Permiso[] = []
      
      // Por ahora solo tenemos el endpoint de pendientes
      // En el futuro se puede agregar un endpoint para todos los permisos
      data = await academicaService.obtenerPermisosPendientes()
      
      // Aplicar filtros
      let filteredData = data
      if (filters.tipo === 'aprobados') {
        filteredData = filteredData.filter(p => p.estado === 'APROBADO')
      } else if (filters.tipo === 'rechazados') {
        filteredData = filteredData.filter(p => p.estado === 'RECHAZADO')
      } else if (filters.tipo === 'pendientes') {
        filteredData = filteredData.filter(p => p.estado === 'PENDIENTE')
      }
      
      if (filters.fechaDesde) {
        filteredData = filteredData.filter(p => {
          const fecha = new Date(p.fechaInicio)
          return fecha >= new Date(filters.fechaDesde)
        })
      }
      if (filters.fechaHasta) {
        filteredData = filteredData.filter(p => {
          const fecha = new Date(p.fechaFin)
          return fecha <= new Date(filters.fechaHasta)
        })
      }
      if (filters.docenteNombre) {
        filteredData = filteredData.filter(p => 
          p.docenteNombre?.toLowerCase().includes(filters.docenteNombre.toLowerCase())
        )
      }
      if (filters.estado) {
        filteredData = filteredData.filter(p => p.estado === filters.estado)
      }
      
      setPermisos(filteredData)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar permisos')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleAprobar = (permiso: Permiso) => {
    setSelectedPermiso(permiso)
    setAccion('aprobar')
    setObservaciones('')
    setShowModal(true)
  }

  const handleRechazar = (permiso: Permiso) => {
    setSelectedPermiso(permiso)
    setAccion('rechazar')
    setObservaciones('')
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!selectedPermiso) return

    try {
      setSubmitting(true)
      if (accion === 'aprobar') {
        await academicaService.aprobarPermiso(selectedPermiso.id, observaciones || undefined)
        toast.success('Permiso aprobado exitosamente')
        setShowModal(false)
        // Si se aprueba, ofrecer reasignar
        setSelectedPermiso(selectedPermiso)
        setShowReasignarModal(true)
      } else {
        if (!observaciones.trim()) {
          toast.error('El motivo es requerido para rechazar')
          return
        }
        await academicaService.rechazarPermiso(selectedPermiso.id, observaciones)
        toast.success('Permiso rechazado')
        setShowModal(false)
      }
      loadPermisos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al procesar permiso')
    } finally {
      setSubmitting(false)
    }
  }

  const handleReasignar = async (permiso: Permiso) => {
    setSelectedPermiso(permiso)
    setReasignacionData({ docenteDestinoId: '' })
    // Cargar docentes disponibles para la fecha del permiso
    try {
      // Buscar asignaciones relacionadas al permiso para obtener horario
      const disponibles = await academicaService.obtenerDocentesDisponibles(0, permiso.fechaInicio)
      setDocentesDisponibles(disponibles || docentes || [])
    } catch (error) {
      setDocentesDisponibles(docentes || [])
    }
    setShowReasignarModal(true)
  }

  const handleConfirmReasignar = async () => {
    if (!selectedPermiso || !reasignacionData.docenteDestinoId) {
      toast.error('Seleccione un docente destino')
      return
    }

    try {
      setSubmitting(true)
      // Buscar la asignación relacionada al permiso
      // Nota: Esto requiere que el backend devuelva la asignaciónId en el permiso
      // Por ahora, usamos un enfoque alternativo
      toast.success('Funcionalidad de reasignación en desarrollo')
      setShowReasignarModal(false)
      loadPermisos()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al reasignar clase')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'docenteNombre',
      header: 'Docente',
      render: (item: Permiso) => <span className="font-medium">{item.docenteNombre || '-'}</span>
    },
    {
      key: 'fechaInicio',
      header: 'Fecha Inicio',
      render: (item: Permiso) => (
        <span>{format(new Date(item.fechaInicio), 'dd/MM/yyyy')}</span>
      )
    },
    {
      key: 'fechaFin',
      header: 'Fecha Fin',
      render: (item: Permiso) => (
        <span>{format(new Date(item.fechaFin), 'dd/MM/yyyy')}</span>
      )
    },
    {
      key: 'motivo',
      header: 'Motivo',
      render: (item: Permiso) => <span className="max-w-xs truncate">{item.motivo}</span>
    },
    {
      key: 'estado',
      header: 'Estado',
      render: (item: Permiso) => {
        const variants: Record<string, 'success' | 'warning' | 'error'> = {
          'APROBADO': 'success',
          'PENDIENTE': 'warning',
          'RECHAZADO': 'error'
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
      render: (item: Permiso) => (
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
              variant="secondary"
              size="sm"
              onClick={() => handleReasignar(item)}
            >
              Reasignar Clase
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
          <h1 className="text-3xl font-bold text-gray-900">Permisos Pendientes</h1>
          <p className="text-gray-600 mt-1">Aprobación de permisos</p>
        </div>

        <Card className="mb-6">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            <Select
              label="Tipo de Vista"
              value={filters.tipo}
              onChange={(e) => setFilters({ ...filters, tipo: e.target.value })}
              options={[
                { value: 'pendientes', label: 'Pendientes' },
                { value: 'aprobados', label: 'Aprobados' },
                { value: 'rechazados', label: 'Rechazados' },
                { value: 'todas', label: 'Todos los Permisos' }
              ]}
            />
            <Input
              label="Fecha Desde"
              type="date"
              value={filters.fechaDesde}
              onChange={(e) => setFilters({ ...filters, fechaDesde: e.target.value })}
            />
            <Input
              label="Fecha Hasta"
              type="date"
              value={filters.fechaHasta}
              onChange={(e) => setFilters({ ...filters, fechaHasta: e.target.value })}
            />
            <Input
              label="Buscar por Docente"
              placeholder="Nombre del docente..."
              value={filters.docenteNombre}
              onChange={(e) => setFilters({ ...filters, docenteNombre: e.target.value })}
            />
            <Select
              label="Estado"
              value={filters.estado}
              onChange={(e) => setFilters({ ...filters, estado: e.target.value })}
              options={[
                { value: '', label: 'Todos los estados' },
                { value: 'PENDIENTE', label: 'Pendiente' },
                { value: 'APROBADO', label: 'Aprobado' },
                { value: 'RECHAZADO', label: 'Rechazado' }
              ]}
            />
          </div>
          <div className="mt-4 flex gap-2">
            <Button 
              variant="primary" 
              onClick={loadPermisos}
              disabled={loading}
            >
              Aplicar Filtros
            </Button>
            <Button 
              variant="secondary" 
              onClick={() => {
                setFilters({
                  tipo: 'pendientes',
                  fechaDesde: '',
                  fechaHasta: '',
                  docenteNombre: '',
                  estado: ''
                })
              }}
            >
              Limpiar Filtros
            </Button>
          </div>
        </Card>

        <Card>
          <div className="mb-4 flex justify-between items-center">
            <div>
              <h2 className="text-xl font-semibold text-gray-900">
                {filters.tipo === 'pendientes' ? 'Permisos Pendientes' : 
                 filters.tipo === 'aprobados' ? 'Permisos Aprobados' : 
                 filters.tipo === 'rechazados' ? 'Permisos Rechazados' : 
                 'Todos los Permisos'}
              </h2>
              <p className="text-sm text-gray-600 mt-1">
                Total: {permisos.length} registro{permisos.length !== 1 ? 's' : ''}
              </p>
            </div>
          </div>
          <Table
            data={permisos}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay permisos que coincidan con los filtros"
          />
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title={accion === 'aprobar' ? 'Aprobar Permiso' : 'Rechazar Permiso'}
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button 
                onClick={handleSubmit} 
                isLoading={submitting}
                variant={accion === 'aprobar' ? 'primary' : 'error'}
              >
                {accion === 'aprobar' ? 'Aprobar' : 'Rechazar'}
              </Button>
            </>
          }
        >
          {selectedPermiso && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 mb-1">Docente</p>
                <p className="text-gray-900 font-medium">{selectedPermiso.docenteNombre}</p>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <p className="text-sm text-gray-600 mb-1">Fecha Inicio</p>
                  <p className="text-gray-900">{format(new Date(selectedPermiso.fechaInicio), 'dd/MM/yyyy')}</p>
                </div>
                <div>
                  <p className="text-sm text-gray-600 mb-1">Fecha Fin</p>
                  <p className="text-gray-900">{format(new Date(selectedPermiso.fechaFin), 'dd/MM/yyyy')}</p>
                </div>
              </div>
              <div>
                <p className="text-sm text-gray-600 mb-1">Motivo</p>
                <p className="text-gray-900">{selectedPermiso.motivo}</p>
              </div>
              <Input
                label={accion === 'aprobar' ? 'Observaciones (opcional)' : 'Motivo de rechazo (requerido)'}
                value={observaciones}
                onChange={(e) => setObservaciones(e.target.value)}
                required={accion === 'rechazar'}
              />
            </div>
          )}
        </Modal>

        <Modal
          isOpen={showReasignarModal}
          onClose={() => setShowReasignarModal(false)}
          title="Reasignar Clase"
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowReasignarModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleConfirmReasignar} isLoading={submitting}>
                Reasignar
              </Button>
            </>
          }
        >
          {selectedPermiso && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 mb-1">Docente con Permiso</p>
                <p className="text-gray-900 font-medium">{selectedPermiso.docenteNombre}</p>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <p className="text-sm text-gray-600 mb-1">Fecha Inicio</p>
                  <p className="text-gray-900">{format(new Date(selectedPermiso.fechaInicio), 'dd/MM/yyyy')}</p>
                </div>
                <div>
                  <p className="text-sm text-gray-600 mb-1">Fecha Fin</p>
                  <p className="text-gray-900">{format(new Date(selectedPermiso.fechaFin), 'dd/MM/yyyy')}</p>
                </div>
              </div>
              <Select
                label="Docente Destino (Disponible)"
                value={reasignacionData.docenteDestinoId}
                onChange={(e) => setReasignacionData({ ...reasignacionData, docenteDestinoId: e.target.value })}
                options={[
                  { value: '', label: 'Seleccione un docente' },
                  ...docentesDisponibles.filter(d => d.activo && d.id !== selectedPermiso.docenteId).map(d => ({ 
                    value: d.id.toString(), 
                    label: d.nombreCompleto 
                  }))
                ]}
                required
              />
              <p className="text-xs text-gray-500">
                Seleccione un docente disponible para reasignar las clases durante el periodo del permiso.
              </p>
            </div>
          )}
        </Modal>
      </div>
    </Layout>
  )
}
