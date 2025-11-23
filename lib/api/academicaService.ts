import axiosInstance from './axiosInstance'
import { ApiResponse, Asistencia, Permiso, Horario, Curso, AsignacionCurso, Carrera, Periodo, Aula, Docente, ConflictoHorario } from '@/types'

const academicaService = {
  // Dashboard
  async obtenerDashboard(): Promise<Record<string, any>> {
    const response = await axiosInstance.get<ApiResponse<Record<string, any>>>('/academica/dashboard')
    return response.data.data || {}
  },

  // Asistencias
  async obtenerAsistenciasPendientes(): Promise<Asistencia[]> {
    const response = await axiosInstance.get<ApiResponse<Asistencia[]>>('/academica/asistencias/pendientes')
    return response.data.data || []
  },

  async validarAsistencia(id: number, data: {
    estado: string
    observaciones?: string
  }): Promise<Asistencia> {
    const response = await axiosInstance.put<ApiResponse<Asistencia>>(`/academica/asistencias/${id}/validar`, data)
    return response.data.data!
  },

  // Permisos
  async obtenerPermisosPendientes(): Promise<Permiso[]> {
    const response = await axiosInstance.get<ApiResponse<Permiso[]>>('/academica/permisos/pendientes')
    return response.data.data || []
  },

  async aprobarPermiso(id: number, observaciones?: string): Promise<Permiso> {
    let url = `/academica/permisos/${id}/aprobar`
    if (observaciones) url += `?observaciones=${encodeURIComponent(observaciones)}`
    const response = await axiosInstance.put<ApiResponse<Permiso>>(url)
    return response.data.data!
  },

  async rechazarPermiso(id: number, motivo: string): Promise<Permiso> {
    const response = await axiosInstance.put<ApiResponse<Permiso>>(`/academica/permisos/${id}/rechazar`, { motivo })
    return response.data.data!
  },

  // Horarios
  async obtenerHorarios(periodoId?: number, cursoId?: number): Promise<Horario[]> {
    let url = '/academica/horarios'
    const params: string[] = []
    if (periodoId) params.push(`periodoId=${periodoId}`)
    if (cursoId) params.push(`cursoId=${cursoId}`)
    if (params.length > 0) url += `?${params.join('&')}`
    const response = await axiosInstance.get<ApiResponse<Horario[]>>(url)
    return response.data.data || []
  },

  async obtenerConflictos(periodoId?: number): Promise<ConflictoHorario[]> {
    let url = '/academica/horarios/conflictos'
    if (periodoId) url += `?periodoId=${periodoId}`
    const response = await axiosInstance.get<ApiResponse<ConflictoHorario[]>>(url)
    return response.data.data || []
  },

  async crearHorario(data: {
    periodoId: number
    cursoId: number
    docenteId: number
    aulaId: number
    diaSemana: string
    horaInicio: string
    horaFin: string
  }): Promise<Horario> {
    const response = await axiosInstance.post<ApiResponse<Horario>>('/academica/horarios', data)
    return response.data.data!
  },

  async actualizarHorario(id: number, data: {
    periodoId?: number
    cursoId?: number
    docenteId?: number
    aulaId?: number
    diaSemana?: string
    horaInicio?: string
    horaFin?: string
  }): Promise<Horario> {
    const response = await axiosInstance.put<ApiResponse<Horario>>(`/academica/horarios/${id}`, data)
    return response.data.data!
  },

  async eliminarHorario(id: number): Promise<void> {
    await axiosInstance.delete<ApiResponse<string>>(`/academica/horarios/${id}`)
  },

  // Cursos
  async obtenerCursos(periodoId?: number, carreraId?: number, activo?: boolean): Promise<Curso[]> {
    let url = '/academica/cursos'
    const params: string[] = []
    if (periodoId) params.push(`periodoId=${periodoId}`)
    if (carreraId) params.push(`carreraId=${carreraId}`)
    if (activo !== undefined) params.push(`activo=${activo}`)
    if (params.length > 0) url += `?${params.join('&')}`
    const response = await axiosInstance.get<ApiResponse<Curso[]>>(url)
    return response.data.data || []
  },

  async obtenerCurso(id: number): Promise<Curso> {
    const response = await axiosInstance.get<ApiResponse<Curso>>(`/academica/cursos/${id}`)
    return response.data.data!
  },

  async crearCurso(data: {
    nombre: string
    codigo?: string
    creditos: number
    carreraId: number
    cicloId: number
  }): Promise<Curso> {
    const response = await axiosInstance.post<ApiResponse<Curso>>('/academica/cursos', data)
    return response.data.data!
  },

  async actualizarCurso(id: number, data: {
    nombre?: string
    codigo?: string
    creditos?: number
    carreraId?: number
    cicloId?: number
  }): Promise<Curso> {
    const response = await axiosInstance.put<ApiResponse<Curso>>(`/academica/cursos/${id}`, data)
    return response.data.data!
  },

  async desactivarCurso(id: number): Promise<void> {
    await axiosInstance.delete<ApiResponse<string>>(`/academica/cursos/${id}`)
  },

  // Asignaciones
  async obtenerAsignaciones(periodoId?: number, cursoId?: number, docenteId?: number): Promise<AsignacionCurso[]> {
    let url = '/academica/asignaciones'
    const params: string[] = []
    if (periodoId) params.push(`periodoId=${periodoId}`)
    if (cursoId) params.push(`cursoId=${cursoId}`)
    if (docenteId) params.push(`docenteId=${docenteId}`)
    if (params.length > 0) url += `?${params.join('&')}`
    const response = await axiosInstance.get<ApiResponse<AsignacionCurso[]>>(url)
    return response.data.data || []
  },

  async asignarCurso(data: {
    periodoId: number
    cursoId: number
    docenteId: number
  }): Promise<AsignacionCurso> {
    const response = await axiosInstance.post<ApiResponse<AsignacionCurso>>('/academica/asignaciones', data)
    return response.data.data!
  },

  async cancelarAsignacion(id: number): Promise<void> {
    await axiosInstance.delete<ApiResponse<string>>(`/academica/asignaciones/${id}`)
  },

  async reasignarClase(id: number, docenteDestinoId: number): Promise<void> {
    await axiosInstance.post<ApiResponse<string>>(`/academica/asignaciones/${id}/reasignar?docenteDestinoId=${docenteDestinoId}`)
  },

  async obtenerDocentesDisponibles(horarioId: number, fecha: string, asignacionId?: number): Promise<Docente[]> {
    let url = `/academica/docentes/disponibles?horarioId=${horarioId}&fecha=${fecha}`
    if (asignacionId) url += `&asignacionId=${asignacionId}`
    const response = await axiosInstance.get<ApiResponse<Docente[]>>(url)
    return response.data.data || []
  },

  // Catálogos
  async obtenerCarreras(): Promise<Carrera[]> {
    const response = await axiosInstance.get<ApiResponse<Carrera[]>>('/academica/carreras')
    return response.data.data || []
  },

  async crearCarrera(data: {
    nombre: string
    codigo?: string
    duracionCiclos: number
    descripcion?: string
    coordinadorId?: number
  }): Promise<Carrera> {
    const response = await axiosInstance.post<ApiResponse<Carrera>>('/academica/carreras', data)
    return response.data.data!
  },

  async actualizarCarrera(id: number, data: {
    nombre?: string
    codigo?: string
    duracionCiclos?: number
    descripcion?: string
    coordinadorId?: number
  }): Promise<Carrera> {
    const response = await axiosInstance.put<ApiResponse<Carrera>>(`/academica/carreras/${id}`, data)
    return response.data.data!
  },

  async desactivarCarrera(id: number): Promise<void> {
    await axiosInstance.put<ApiResponse<Carrera>>(`/academica/carreras/${id}/desactivar`)
  },

  async obtenerPeriodos(): Promise<Periodo[]> {
    const response = await axiosInstance.get<ApiResponse<Periodo[]>>('/academica/periodos')
    return response.data.data || []
  },

  async crearPeriodo(data: {
    nombre: string
    codigo?: string
    fechaInicio: string
    fechaFin: string
    fechaInicioMatricula?: string
    fechaFinMatricula?: string
    fechaExamenes?: string
  }): Promise<Periodo> {
    const response = await axiosInstance.post<ApiResponse<Periodo>>('/academica/periodos', data)
    return response.data.data!
  },

  async actualizarPeriodo(id: number, data: {
    nombre?: string
    codigo?: string
    fechaInicio?: string
    fechaFin?: string
    fechaInicioMatricula?: string
    fechaFinMatricula?: string
    fechaExamenes?: string
  }): Promise<Periodo> {
    const response = await axiosInstance.put<ApiResponse<Periodo>>(`/academica/periodos/${id}`, data)
    return response.data.data!
  },

  async activarPeriodo(id: number): Promise<Periodo> {
    const response = await axiosInstance.put<ApiResponse<Periodo>>(`/academica/periodos/${id}/activar`)
    return response.data.data!
  },

  async obtenerAulas(): Promise<Aula[]> {
    const response = await axiosInstance.get<ApiResponse<Aula[]>>('/academica/aulas')
    return response.data.data || []
  },

  async crearAula(data: {
    nombre: string
    codigo?: string
    capacidad: number
    tipo: string
    equipamiento?: string
    edificio?: string
    piso?: number
  }): Promise<Aula> {
    const response = await axiosInstance.post<ApiResponse<Aula>>('/academica/aulas', data)
    return response.data.data!
  },

  async actualizarAula(id: number, data: {
    nombre?: string
    codigo?: string
    capacidad?: number
    tipo?: string
    equipamiento?: string
    edificio?: string
    piso?: number
  }): Promise<Aula> {
    const response = await axiosInstance.put<ApiResponse<Aula>>(`/academica/aulas/${id}`, data)
    return response.data.data!
  },

  async desactivarAula(id: number): Promise<void> {
    await axiosInstance.put<ApiResponse<Aula>>(`/academica/aulas/${id}/desactivar`)
  },

  async obtenerDocentes(): Promise<Docente[]> {
    const response = await axiosInstance.get<ApiResponse<Docente[]>>('/academica/catalogo/docentes')
    return response.data.data || []
  },

  async obtenerCiclos(carreraId?: number): Promise<any[]> {
    let url = '/academica/catalogo/ciclos'
    if (carreraId) url += `?carreraId=${carreraId}`
    const response = await axiosInstance.get<ApiResponse<any[]>>(url)
    return response.data.data || []
  },
}

export default academicaService

