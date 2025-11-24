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
import academicaService from '@/lib/api/academicaService'
import { useAuth } from '@/contexts/AuthContext'
import { useToast } from '@/hooks/useToast'
import { Asistencia, Docente, Curso } from '@/types'
import { format } from 'date-fns'
import { MenuSection } from '@/components/layout/Sidebar'

export default function AsistenciasPage() {
  const router = useRouter()
  const { isAuthenticated, loading: authLoading, hasRole } = useAuth()
  const toast = useToast()
  const [asistencias, setAsistencias] = useState<Asistencia[]>([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [selectedAsistencia, setSelectedAsistencia] = useState<Asistencia | null>(null)
  const [formData, setFormData] = useState({
    estado: 'PRESENTE',
    observaciones: ''
  })
  const [submitting, setSubmitting] = useState(false)
  const [filters, setFilters] = useState({
    tipo: 'pendientes', // pendientes | todas | validadas
    fechaDesde: '',
    fechaHasta: '',
    docenteNombre: '',
    cursoNombre: '',
    estado: ''
  })
  const [docentes, setDocentes] = useState<Docente[]>([])
  const [cursos, setCursos] = useState<Curso[]>([])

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
    loadAsistencias()
    loadSelectData()
  }, [authLoading, isAuthenticated, hasRole, router, filters])

  const loadSelectData = async () => {
    try {
      const [docentesData, cursosData] = await Promise.all([
        academicaService.obtenerDocentes(),
        academicaService.obtenerCursos()
      ])
      setDocentes(docentesData || [])
      setCursos(cursosData || [])
    } catch (error) {
      console.error('Error loading select data:', error)
    }
  }

  const loadAsistencias = async () => {
    try {
      setLoading(true)
      let data: Asistencia[] = []
      
      if (filters.tipo === 'pendientes') {
        data = await academicaService.obtenerAsistenciasPendientes()
      } else {
        // Para todas y validadas, usar el mismo endpoint pero filtrar después
        // Nota: Si el backend tiene un endpoint para todas las asistencias, usarlo aquí
        data = await academicaService.obtenerAsistenciasPendientes()
        if (filters.tipo === 'validadas') {
          data = data.filter(a => a.estado !== 'PENDIENTE')
        }
      }
      
      // Aplicar filtros adicionales
      let filteredData = data
      if (filters.fechaDesde) {
        filteredData = filteredData.filter(a => {
          const fecha = new Date(a.fecha)
          return fecha >= new Date(filters.fechaDesde)
        })
      }
      if (filters.fechaHasta) {
        filteredData = filteredData.filter(a => {
          const fecha = new Date(a.fecha)
          return fecha <= new Date(filters.fechaHasta)
        })
      }
      if (filters.docenteNombre) {
        filteredData = filteredData.filter(a => 
          a.docenteNombre?.toLowerCase().includes(filters.docenteNombre.toLowerCase())
        )
      }
      if (filters.cursoNombre) {
        filteredData = filteredData.filter(a => 
          a.cursoNombre?.toLowerCase().includes(filters.cursoNombre.toLowerCase())
        )
      }
      if (filters.estado) {
        filteredData = filteredData.filter(a => a.estado === filters.estado)
      }
      
      setAsistencias(filteredData)
    } catch (error: any) {
      if (error.response?.status === 401) {
        router.push('/login')
      } else {
        toast.error('Error al cargar asistencias')
      }
    } finally {
      setLoading(false)
    }
  }

  const handleValidar = (asistencia: Asistencia) => {
    setSelectedAsistencia(asistencia)
    setFormData({
      estado: asistencia.estado,
      observaciones: ''
    })
    setShowModal(true)
  }

  const handleSubmit = async () => {
    if (!selectedAsistencia) return

    try {
      setSubmitting(true)
      await academicaService.validarAsistencia(selectedAsistencia.id, formData)
      toast.success('Asistencia validada exitosamente')
      setShowModal(false)
      loadAsistencias()
    } catch (error: any) {
      toast.error(error.response?.data?.error?.message || 'Error al validar asistencia')
    } finally {
      setSubmitting(false)
    }
  }

  const columns = useMemo(() => [
    {
      key: 'fecha',
      header: 'Fecha',
      render: (item: Asistencia) => (
        <span>{format(new Date(item.fecha), 'dd/MM/yyyy')}</span>
      )
    },
    {
      key: 'cursoNombre',
      header: 'Curso',
      render: (item: Asistencia) => <span className="font-medium">{item.cursoNombre || '-'}</span>
    },
    {
      key: 'docenteNombre',
      header: 'Docente',
      render: (item: Asistencia) => <span>{item.docenteNombre || '-'}</span>
    },
    {
      key: 'horaInicioProgramada',
      header: 'Hora Programada',
      render: (item: Asistencia) => <span>{item.horaInicioProgramada || '-'}</span>
    },
    {
      key: 'horaInicioReal',
      header: 'Hora Real',
      render: (item: Asistencia) => <span>{item.horaInicioReal || '-'}</span>
    },
    {
      key: 'estado',
      header: 'Estado',
      render: (item: Asistencia) => {
        const variants: Record<string, 'success' | 'warning' | 'error' | 'default'> = {
          'PRESENTE': 'success',
          'TARDE': 'warning',
          'FALTA': 'error',
          'JUSTIFICADA': 'info'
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
      render: (item: Asistencia) => (
        <Button
          variant="primary"
          size="sm"
          onClick={() => handleValidar(item)}
        >
          Validar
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
          <h1 className="text-3xl font-bold text-gray-900">Asistencias Pendientes</h1>
          <p className="text-gray-600 mt-1">Validación de asistencias</p>
        </div>

        <Card className="mb-6">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            <Select
              label="Tipo de Vista"
              value={filters.tipo}
              onChange={(e) => setFilters({ ...filters, tipo: e.target.value })}
              options={[
                { value: 'pendientes', label: 'Pendientes de Validar' },
                { value: 'validadas', label: 'Validadas' },
                { value: 'todas', label: 'Todas las Asistencias' }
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
            <Input
              label="Buscar por Curso"
              placeholder="Nombre del curso..."
              value={filters.cursoNombre}
              onChange={(e) => setFilters({ ...filters, cursoNombre: e.target.value })}
            />
            <Select
              label="Estado"
              value={filters.estado}
              onChange={(e) => setFilters({ ...filters, estado: e.target.value })}
              options={[
                { value: '', label: 'Todos los estados' },
                { value: 'PRESENTE', label: 'Presente' },
                { value: 'TARDE', label: 'Tarde' },
                { value: 'FALTA', label: 'Falta' },
                { value: 'JUSTIFICADA', label: 'Justificada' },
                { value: 'PENDIENTE', label: 'Pendiente' }
              ]}
            />
          </div>
          <div className="mt-4 flex gap-2">
            <Button 
              variant="primary" 
              onClick={loadAsistencias}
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
                  cursoNombre: '',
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
                {filters.tipo === 'pendientes' ? 'Asistencias Pendientes' : 
                 filters.tipo === 'validadas' ? 'Asistencias Validadas' : 
                 'Todas las Asistencias'}
              </h2>
              <p className="text-sm text-gray-600 mt-1">
                Total: {asistencias.length} registro{asistencias.length !== 1 ? 's' : ''}
              </p>
            </div>
          </div>
          <Table
            data={asistencias}
            columns={columns}
            keyExtractor={(item) => item.id}
            loading={loading}
            emptyMessage="No hay asistencias que coincidan con los filtros"
          />
        </Card>

        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title="Validar Asistencia"
          size="md"
          footer={
            <>
              <Button variant="secondary" onClick={() => setShowModal(false)}>
                Cancelar
              </Button>
              <Button onClick={handleSubmit} isLoading={submitting}>
                Validar
              </Button>
            </>
          }
        >
          {selectedAsistencia && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 mb-1">Curso</p>
                <p className="text-gray-900 font-medium">{selectedAsistencia.cursoNombre}</p>
              </div>
              <div>
                <p className="text-sm text-gray-600 mb-1">Fecha</p>
                <p className="text-gray-900">{format(new Date(selectedAsistencia.fecha), 'dd/MM/yyyy')}</p>
              </div>
              <Select
                label="Estado"
                value={formData.estado}
                onChange={(e) => setFormData({ ...formData, estado: e.target.value })}
                options={[
                  { value: 'PRESENTE', label: 'Presente' },
                  { value: 'TARDE', label: 'Tarde' },
                  { value: 'FALTA', label: 'Falta' },
                  { value: 'JUSTIFICADA', label: 'Justificada' }
                ]}
                required
              />
              <Input
                label="Observaciones (opcional)"
                value={formData.observaciones}
                onChange={(e) => setFormData({ ...formData, observaciones: e.target.value })}
              />
            </div>
          )}
        </Modal>
      </div>
    </Layout>
  )
}
