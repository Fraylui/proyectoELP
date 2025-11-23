import axiosInstance from './axiosInstance'
import { ApiResponse, Usuario, Docente, Curso, Carrera, Pago, Configuracion } from '@/types'

export interface DashboardStats {
  totalUsuarios: number
  totalDocentes: number
  totalCursos: number
  totalCarreras: number
  usuariosActivos: number
  docentesActivos: number
  cursosActivos: number
  carrerasActivas: number
  usuariosPorRol?: Record<string, number>
  cursosPorCarrera?: Record<string, number>
}

export interface CrearDocenteRequest {
  dni: string
  nombres: string
  apellidos: string
  email: string
  password: string
  telefono?: string
  direccion?: string
  fechaNacimiento?: string
  especialidad?: string
  gradoAcademico?: string
  activo?: boolean
}

export interface CrearUsuarioRequest {
  email: string
  password: string
  roles: string[]
  docenteId?: number
}

export interface ActualizarUsuarioRequest {
  email?: string
  activo?: boolean
}

export interface CrearCarreraRequest {
  codigo: string
  nombre: string
  duracionCiclos?: number
  descripcion?: string
  coordinadorId?: number
}

export interface CrearCursoRequest {
  codigo: string
  nombre: string
  creditos?: number
  carreraId: number
  cicloId: number
  periodoId: number
}

export interface ActualizarCursoRequest {
  codigo?: string
  nombre?: string
  creditos?: number
  carreraId?: number
  cicloId?: number
  activo?: boolean
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
  hasNext: boolean
  hasPrevious: boolean
}

const adminService = {
  async obtenerDashboard(): Promise<DashboardStats> {
    const response = await axiosInstance.get<ApiResponse<DashboardStats>>('/admin/dashboard')
    return response.data.data || response.data as any
  },

  // Usuarios
  async obtenerUsuarios(): Promise<Usuario[]> {
    const response = await axiosInstance.get<ApiResponse<Usuario[]>>('/admin/usuarios')
    return response.data.data || []
  },

  async crearUsuario(data: CrearUsuarioRequest): Promise<Usuario> {
    const response = await axiosInstance.post<ApiResponse<Usuario>>('/admin/usuarios', data)
    return response.data.data!
  },

  async actualizarUsuario(id: number, data: ActualizarUsuarioRequest): Promise<Usuario> {
    const response = await axiosInstance.put<ApiResponse<Usuario>>(`/admin/usuarios/${id}`, data)
    return response.data.data!
  },

  async eliminarUsuario(id: number): Promise<void> {
    await axiosInstance.delete<ApiResponse<string>>(`/admin/usuarios/${id}`)
  },

  // Docentes
  async obtenerDocentes(): Promise<Docente[]> {
    const response = await axiosInstance.get<ApiResponse<Docente[]>>('/admin/docentes')
    return response.data.data || []
  },

  async crearDocente(data: CrearDocenteRequest): Promise<Docente> {
    const response = await axiosInstance.post<ApiResponse<Docente>>('/admin/docentes', data)
    return response.data.data!
  },

  async actualizarDocente(id: number, data: CrearDocenteRequest): Promise<Docente> {
    const response = await axiosInstance.put<ApiResponse<Docente>>(`/admin/docentes/${id}`, data)
    return response.data.data!
  },

  // Carreras
  async obtenerCarreras(page = 0, size = 50): Promise<PageResponse<Carrera>> {
    const response = await axiosInstance.get<ApiResponse<PageResponse<Carrera>>>(`/admin/carreras?page=${page}&size=${size}`)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 50, hasNext: false, hasPrevious: false }
  },

  async crearCarrera(data: CrearCarreraRequest): Promise<Carrera> {
    const response = await axiosInstance.post<ApiResponse<Carrera>>('/admin/carreras', data)
    return response.data.data!
  },

  // Cursos
  async obtenerCursos(page = 0, size = 20, periodoId?: number, carreraId?: number, activo?: boolean): Promise<PageResponse<Curso>> {
    let url = `/admin/cursos?page=${page}&size=${size}`
    if (periodoId) url += `&periodoId=${periodoId}`
    if (carreraId) url += `&carreraId=${carreraId}`
    if (activo !== undefined) url += `&activo=${activo}`
    const response = await axiosInstance.get<ApiResponse<PageResponse<Curso>>>(url)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 20, hasNext: false, hasPrevious: false }
  },

  async crearCurso(data: CrearCursoRequest): Promise<Curso> {
    const response = await axiosInstance.post<ApiResponse<Curso>>('/admin/cursos', data)
    return response.data.data!
  },

  async actualizarCurso(id: number, data: ActualizarCursoRequest): Promise<Curso> {
    const response = await axiosInstance.put<ApiResponse<Curso>>(`/admin/cursos/${id}`, data)
    return response.data.data!
  },

  async desactivarCurso(id: number): Promise<void> {
    await axiosInstance.delete<ApiResponse<string>>(`/admin/cursos/${id}`)
  },

  // Periodos
  async obtenerPeriodos(page = 0, size = 50): Promise<PageResponse<Periodo>> {
    const response = await axiosInstance.get<ApiResponse<PageResponse<Periodo>>>(`/admin/periodos?page=${page}&size=${size}`)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 50, hasNext: false, hasPrevious: false }
  },

  async crearPeriodo(data: any): Promise<Periodo> {
    const response = await axiosInstance.post<ApiResponse<Periodo>>('/admin/periodos', data)
    return response.data.data!
  },

  async activarPeriodo(id: number): Promise<Periodo> {
    const response = await axiosInstance.put<ApiResponse<Periodo>>(`/admin/periodos/${id}/activar`, {})
    return response.data.data!
  },

  // Aulas
  async obtenerAulas(page = 0, size = 50): Promise<PageResponse<Aula>> {
    const response = await axiosInstance.get<ApiResponse<PageResponse<Aula>>>(`/admin/aulas?page=${page}&size=${size}`)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 50, hasNext: false, hasPrevious: false }
  },

  async crearAula(data: any): Promise<Aula> {
    const response = await axiosInstance.post<ApiResponse<Aula>>('/admin/aulas', data)
    return response.data.data!
  },

  // Ciclos
  async obtenerCiclos(carreraId?: number): Promise<any[]> {
    let url = '/admin/ciclos'
    if (carreraId) url += `?carreraId=${carreraId}`
    const response = await axiosInstance.get<ApiResponse<any[]>>(url)
    return response.data.data || []
  },

  async actualizarCiclo(id: number, data: any): Promise<any> {
    const response = await axiosInstance.put<ApiResponse<any>>(`/admin/ciclos/${id}`, data)
    return response.data.data!
  },

  async eliminarCiclo(id: number): Promise<void> {
    await axiosInstance.delete<ApiResponse<string>>(`/admin/ciclos/${id}`)
  },

  // Horarios
  async obtenerHorarios(page = 0, size = 20, periodoId?: number, cursoId?: number, docenteId?: number): Promise<PageResponse<any>> {
    let url = `/admin/horarios?page=${page}&size=${size}`
    if (periodoId) url += `&periodoId=${periodoId}`
    if (cursoId) url += `&cursoId=${cursoId}`
    if (docenteId) url += `&docenteId=${docenteId}`
    const response = await axiosInstance.get<ApiResponse<PageResponse<any>>>(url)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 20, hasNext: false, hasPrevious: false }
  },

  async eliminarHorario(id: number): Promise<void> {
    await axiosInstance.delete<ApiResponse<string>>(`/admin/horarios/${id}`)
  },

  // Asignaciones
  async obtenerAsignaciones(page = 0, size = 20, periodoId?: number, docenteId?: number, estado?: string): Promise<PageResponse<any>> {
    let url = `/admin/asignaciones?page=${page}&size=${size}`
    if (periodoId) url += `&periodoId=${periodoId}`
    if (docenteId) url += `&docenteId=${docenteId}`
    if (estado) url += `&estado=${estado}`
    const response = await axiosInstance.get<ApiResponse<PageResponse<any>>>(url)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 20, hasNext: false, hasPrevious: false }
  },

  async cancelarAsignacion(id: number): Promise<void> {
    await axiosInstance.delete<ApiResponse<string>>(`/admin/asignaciones/${id}`)
  },

  // Auditoría
  async obtenerAuditoria(page = 0, size = 50, filters?: {
    fechaInicio?: string
    fechaFin?: string
    usuarioId?: number
    accion?: string
    entidadAfectada?: string
  }): Promise<PageResponse<any>> {
    let url = `/admin/auditoria?page=${page}&size=${size}`
    if (filters?.fechaInicio) url += `&fechaInicio=${filters.fechaInicio}`
    if (filters?.fechaFin) url += `&fechaFin=${filters.fechaFin}`
    if (filters?.usuarioId) url += `&usuarioId=${filters.usuarioId}`
    if (filters?.accion) url += `&accion=${filters.accion}`
    if (filters?.entidadAfectada) url += `&entidadAfectada=${filters.entidadAfectada}`
    const response = await axiosInstance.get<ApiResponse<PageResponse<any>>>(url)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 50, hasNext: false, hasPrevious: false }
  },

  async exportarAuditoriaPDF(filters?: {
    fechaInicio?: string
    fechaFin?: string
    usuarioId?: number
    accion?: string
    entidadAfectada?: string
  }): Promise<Blob> {
    let url = '/admin/auditoria/exportar-pdf?'
    const params = new URLSearchParams()
    if (filters?.fechaInicio) params.append('fechaInicio', filters.fechaInicio)
    if (filters?.fechaFin) params.append('fechaFin', filters.fechaFin)
    if (filters?.usuarioId) params.append('usuarioId', filters.usuarioId.toString())
    if (filters?.accion) params.append('accion', filters.accion)
    if (filters?.entidadAfectada) params.append('entidadAfectada', filters.entidadAfectada)
    const response = await axiosInstance.get(url + params.toString(), { responseType: 'blob' })
    return response.data
  },

  // Configuración
  async obtenerConfiguraciones(): Promise<Configuracion[]> {
    const response = await axiosInstance.get<ApiResponse<Configuracion[]>>('/admin/configuracion')
    return response.data.data || []
  },

  async actualizarConfiguracion(clave: string, valor: string, motivo?: string): Promise<Configuracion> {
    const response = await axiosInstance.put<ApiResponse<Configuracion>>(`/admin/configuracion/${clave}`, { valor, motivo })
    return response.data.data!
  },

  async obtenerHistorialConfiguracion(clave: string): Promise<any[]> {
    const response = await axiosInstance.get<ApiResponse<any[]>>(`/admin/configuracion/historial?clave=${clave}`)
    return response.data.data || []
  },

  // Pagos
  async obtenerPagos(page = 0, size = 20, periodoId?: number, docenteId?: number, estado?: string): Promise<PageResponse<Pago>> {
    let url = `/admin/pagos?page=${page}&size=${size}`
    if (periodoId) url += `&periodoId=${periodoId}`
    if (docenteId) url += `&docenteId=${docenteId}`
    if (estado) url += `&estado=${estado}`
    const response = await axiosInstance.get<ApiResponse<PageResponse<Pago>>>(url)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 20, hasNext: false, hasPrevious: false }
  },

  async obtenerEstadisticasPagos(periodoId?: number): Promise<any> {
    let url = '/admin/pagos/estadisticas'
    if (periodoId) url += `?periodoId=${periodoId}`
    const response = await axiosInstance.get<ApiResponse<any>>(url)
    return response.data.data || {}
  },

  // Asistencias
  async obtenerAsistencias(page = 0, size = 50, filters?: {
    fechaInicio?: string
    fechaFin?: string
    docenteId?: number
    cursoId?: number
    estado?: string
  }): Promise<PageResponse<any>> {
    let url = `/admin/asistencias?page=${page}&size=${size}`
    if (filters?.fechaInicio) url += `&fechaInicio=${filters.fechaInicio}`
    if (filters?.fechaFin) url += `&fechaFin=${filters.fechaFin}`
    if (filters?.docenteId) url += `&docenteId=${filters.docenteId}`
    if (filters?.cursoId) url += `&cursoId=${filters.cursoId}`
    if (filters?.estado) url += `&estado=${filters.estado}`
    const response = await axiosInstance.get<ApiResponse<PageResponse<any>>>(url)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 50, hasNext: false, hasPrevious: false }
  },

  async ajustarAsistencia(id: number, data: {
    estado?: string
    observaciones?: string
  }): Promise<any> {
    const response = await axiosInstance.put<ApiResponse<any>>(`/admin/asistencias/${id}/ajustar`, data)
    return response.data.data!
  },

  // Trámites
  async obtenerTramites(page = 0, size = 50, filters?: {
    estado?: string
    tipoTramite?: string
    usuarioId?: number
  }): Promise<PageResponse<any>> {
    let url = `/admin/tramites?page=${page}&size=${size}`
    if (filters?.estado) url += `&estado=${filters.estado}`
    if (filters?.tipoTramite) url += `&tipoTramite=${filters.tipoTramite}`
    if (filters?.usuarioId) url += `&usuarioId=${filters.usuarioId}`
    const response = await axiosInstance.get<ApiResponse<PageResponse<any>>>(url)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 50, hasNext: false, hasPrevious: false }
  },

  async obtenerTramite(id: number): Promise<any> {
    const response = await axiosInstance.get<ApiResponse<any>>(`/admin/tramites/${id}`)
    return response.data.data!
  },

  async cambiarEstadoTramite(id: number, estado: string, observaciones?: string): Promise<any> {
    const response = await axiosInstance.put<ApiResponse<any>>(`/admin/tramites/${id}/cambiar-estado`, { estado, observaciones })
    return response.data.data!
  },

  // Permisos
  async obtenerPermisos(page = 0, size = 50, filters?: {
    estado?: string
    docenteId?: number
    fechaInicio?: string
    fechaFin?: string
  }): Promise<PageResponse<any>> {
    let url = `/admin/permisos?page=${page}&size=${size}`
    if (filters?.estado) url += `&estado=${filters.estado}`
    if (filters?.docenteId) url += `&docenteId=${filters.docenteId}`
    if (filters?.fechaInicio) url += `&fechaInicio=${filters.fechaInicio}`
    if (filters?.fechaFin) url += `&fechaFin=${filters.fechaFin}`
    const response = await axiosInstance.get<ApiResponse<PageResponse<any>>>(url)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 50, hasNext: false, hasPrevious: false }
  },

  async obtenerPermiso(id: number): Promise<any> {
    const response = await axiosInstance.get<ApiResponse<any>>(`/admin/permisos/${id}`)
    return response.data.data!
  },

  async cambiarEstadoPermiso(id: number, estado: string, observaciones?: string): Promise<any> {
    const response = await axiosInstance.put<ApiResponse<any>>(`/admin/permisos/${id}/cambiar-estado`, { estado, observaciones })
    return response.data.data!
  },

  // Documentos
  async obtenerDocumentos(page = 0, size = 50, filters?: {
    tipo?: string
    remitenteId?: number
    destinatarioId?: number
  }): Promise<PageResponse<any>> {
    let url = `/admin/documentos?page=${page}&size=${size}`
    if (filters?.tipo) url += `&tipo=${filters.tipo}`
    if (filters?.remitenteId) url += `&remitenteId=${filters.remitenteId}`
    if (filters?.destinatarioId) url += `&destinatarioId=${filters.destinatarioId}`
    const response = await axiosInstance.get<ApiResponse<PageResponse<any>>>(url)
    return response.data.data || { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 50, hasNext: false, hasPrevious: false }
  },

  async obtenerDocumento(id: number): Promise<any> {
    const response = await axiosInstance.get<ApiResponse<any>>(`/admin/documentos/${id}`)
    return response.data.data!
  },

  // Respaldos
  async crearRespaldo(): Promise<any> {
    const response = await axiosInstance.post<ApiResponse<any>>('/admin/respaldos/crear')
    return response.data.data!
  },

  async obtenerRespaldos(): Promise<any[]> {
    const response = await axiosInstance.get<ApiResponse<any[]>>('/admin/respaldos')
    return response.data.data || []
  },

  async descargarRespaldo(nombre: string): Promise<Blob> {
    const response = await axiosInstance.get(`/admin/respaldos/${encodeURIComponent(nombre)}/descargar`, { responseType: 'blob' })
    return response.data
  },

  async eliminarRespaldo(nombre: string): Promise<void> {
    await axiosInstance.delete<ApiResponse<string>>(`/admin/respaldos/${encodeURIComponent(nombre)}`)
  },

  // Ciclos
  async obtenerCiclos(carreraId?: number): Promise<any[]> {
    let url = '/admin/ciclos'
    if (carreraId) url += `?carreraId=${carreraId}`
    const response = await axiosInstance.get<ApiResponse<any[]>>(url)
    return response.data.data || []
  },

  async obtenerCiclo(id: number): Promise<any> {
    const response = await axiosInstance.get<ApiResponse<any>>(`/admin/ciclos/${id}`)
    return response.data.data!
  },

  async actualizarCiclo(id: number, data: {
    numero?: number
    descripcion?: string
  }): Promise<any> {
    const response = await axiosInstance.put<ApiResponse<any>>(`/admin/ciclos/${id}`, data)
    return response.data.data!
  },

  async eliminarCiclo(id: number): Promise<void> {
    await axiosInstance.delete<ApiResponse<string>>(`/admin/ciclos/${id}`)
  },
}

export default adminService
