import axiosInstance from './axiosInstance'
import { ApiResponse, Docente, Asistencia, Horario, Documento } from '@/types'

export interface MarcarAsistenciaRequest {
  cursoId: number
  fecha: string
  horaInicio?: string
  horaFin?: string
}

const docenteService = {
  async obtenerPerfil(): Promise<Docente> {
    const response = await axiosInstance.get<ApiResponse<Docente>>('/docente/perfil')
    return response.data.data!
  },

  async actualizarPerfil(data: Partial<Docente>): Promise<Docente> {
    const response = await axiosInstance.put<ApiResponse<Docente>>('/docente/perfil', data)
    return response.data.data!
  },

  async obtenerAsistencias(fechaInicio?: string, fechaFin?: string): Promise<Asistencia[]> {
    let url = '/docente/asistencias'
    if (fechaInicio) url += `?fechaInicio=${fechaInicio}`
    if (fechaFin) url += `&fechaFin=${fechaFin}`
    const response = await axiosInstance.get<ApiResponse<Asistencia[]>>(url)
    return response.data.data || []
  },

  async marcarAsistencia(data: MarcarAsistenciaRequest): Promise<Asistencia> {
    const response = await axiosInstance.post<ApiResponse<Asistencia>>('/docente/asistencias/marcar', data)
    return response.data.data!
  },

  async obtenerHorarios(periodoId?: number): Promise<Horario[]> {
    let url = '/docente/horarios'
    if (periodoId) url += `?periodoId=${periodoId}`
    const response = await axiosInstance.get<ApiResponse<Horario[]>>(url)
    return response.data.data || []
  },

  async obtenerHorariosHoy(): Promise<Horario[]> {
    const response = await axiosInstance.get<ApiResponse<Horario[]>>('/docente/horarios/hoy')
    return response.data.data || []
  },

  async obtenerDocumentos(): Promise<Documento[]> {
    const response = await axiosInstance.get<ApiResponse<Documento[]>>('/docente/documentos')
    return response.data.data || []
  },

  async marcarDocumentoVisto(id: number): Promise<void> {
    await axiosInstance.post<ApiResponse<string>>(`/docente/documentos/${id}/marcar-visto`)
  },

  async descargarDocumento(id: number): Promise<Blob> {
    const response = await axiosInstance.get(`/docente/documentos/${id}/descargar`, { responseType: 'blob' })
    return response.data
  },

  async firmarDocumento(id: number, contraseña: string): Promise<void> {
    await axiosInstance.post<ApiResponse<string>>(`/docente/documentos/${id}/firmar`, { contraseña })
  },

  // Permisos
  async obtenerPermisos(): Promise<Permiso[]> {
    const response = await axiosInstance.get<ApiResponse<Permiso[]>>('/docente/permisos')
    return response.data.data || []
  },

  async crearPermiso(data: {
    fechaInicio: string
    fechaFin: string
    motivo: string
    detalles?: string
    archivoAdjunto?: string
  }): Promise<Permiso> {
    const response = await axiosInstance.post<ApiResponse<Permiso>>('/docente/permisos', data)
    return response.data.data!
  },

  // Trámites
  async obtenerTramites(): Promise<Tramite[]> {
    const response = await axiosInstance.get<ApiResponse<Tramite[]>>('/docente/tramites')
    return response.data.data || []
  },

  async crearTramite(data: {
    tipoTramite: string
    descripcion: string
    prioridad: string
  }): Promise<Tramite> {
    const response = await axiosInstance.post<ApiResponse<Tramite>>('/docente/tramites', data)
    return response.data.data!
  },

  async obtenerDetalleTramite(id: number): Promise<Tramite> {
    const response = await axiosInstance.get<ApiResponse<Tramite>>(`/docente/tramites/${id}/detalle`)
    return response.data.data!
  },

  // Pagos
  async obtenerPagos(periodoId?: number): Promise<Pago[]> {
    let url = '/docente/pagos'
    if (periodoId) url += `?periodoId=${periodoId}`
    const response = await axiosInstance.get<ApiResponse<Pago[]>>(url)
    return response.data.data || []
  },

  async obtenerDetallePago(id: number): Promise<Pago> {
    const response = await axiosInstance.get<ApiResponse<Pago>>(`/docente/pagos/${id}/detalle`)
    return response.data.data!
  },
}

export default docenteService

