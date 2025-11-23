import axiosInstance from './axiosInstance'
import { ApiResponse, Documento, Tramite, Docente, BoletaPago, CortePago } from '@/types'

const rrhhService = {
  // Dashboard
  async obtenerDashboard(): Promise<Record<string, any>> {
    const response = await axiosInstance.get<ApiResponse<Record<string, any>>>('/rrhh/dashboard')
    return response.data.data || {}
  },

  // Documentos
  async obtenerDocumentos(): Promise<Documento[]> {
    const response = await axiosInstance.get<ApiResponse<Documento[]>>('/rrhh/documentos')
    return response.data.data || []
  },

  async obtenerDocumentosObservados(): Promise<Documento[]> {
    const response = await axiosInstance.get<ApiResponse<Documento[]>>('/rrhh/documentos/observados')
    return response.data.data || []
  },

  async crearDocumento(formData: FormData): Promise<Documento> {
    const response = await axiosInstance.post<ApiResponse<Documento>>('/rrhh/documentos', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    return response.data.data!
  },

  async obtenerDocumentoDetalle(id: number): Promise<any> {
    const response = await axiosInstance.get<ApiResponse<any>>(`/rrhh/documentos/${id}/detalle`)
    return response.data.data!
  },

  async responderObservacion(id: number, docenteId: number, respuesta: string): Promise<void> {
    await axiosInstance.post<ApiResponse<string>>(
      `/rrhh/documentos/${id}/destinatarios/${docenteId}/responder-observacion`,
      { respuesta }
    )
  },

  // Trámites
  async obtenerTramites(): Promise<Tramite[]> {
    const response = await axiosInstance.get<ApiResponse<Tramite[]>>('/rrhh/tramites')
    return response.data.data || []
  },

  async obtenerTramitesNuevos(): Promise<Tramite[]> {
    const response = await axiosInstance.get<ApiResponse<Tramite[]>>('/rrhh/tramites/nuevos')
    return response.data.data || []
  },

  async obtenerDetalleTramite(id: number): Promise<Tramite> {
    const response = await axiosInstance.get<ApiResponse<Tramite>>(`/rrhh/tramites/${id}/detalle`)
    return response.data.data!
  },

  async atenderTramite(id: number): Promise<Tramite> {
    const response = await axiosInstance.put<ApiResponse<Tramite>>(`/rrhh/tramites/${id}/atender`)
    return response.data.data!
  },

  async responderTramite(id: number, respuesta: string): Promise<Tramite> {
    const response = await axiosInstance.put<ApiResponse<Tramite>>(`/rrhh/tramites/${id}/responder`, { respuesta })
    return response.data.data!
  },

  // Docentes
  async obtenerDocentes(): Promise<Docente[]> {
    const response = await axiosInstance.get<ApiResponse<Docente[]>>('/rrhh/docentes')
    return response.data.data || []
  },

  async buscarDocentes(query?: string): Promise<Docente[]> {
    let url = '/rrhh/docentes/buscar'
    if (query) url += `?query=${encodeURIComponent(query)}`
    const response = await axiosInstance.get<ApiResponse<Docente[]>>(url)
    return response.data.data || []
  },

  // Cortes de Pago
  async obtenerCortesRecibidos(): Promise<CortePago[]> {
    const response = await axiosInstance.get<ApiResponse<CortePago[]>>('/rrhh/cortes/recibidos')
    return response.data.data || []
  },

  async confirmarRecepcionCorte(id: number): Promise<CortePago> {
    const response = await axiosInstance.post<ApiResponse<CortePago>>(`/rrhh/cortes/${id}/confirmar-recepcion`)
    return response.data.data!
  },

  // Boletas de Pago
  async obtenerBoletas(corteId?: number, estado?: string): Promise<BoletaPago[]> {
    let url = '/rrhh/boletas'
    const params: string[] = []
    if (corteId) params.push(`corteId=${corteId}`)
    if (estado) params.push(`estado=${estado}`)
    if (params.length > 0) url += `?${params.join('&')}`
    const response = await axiosInstance.get<ApiResponse<BoletaPago[]>>(url)
    return response.data.data || []
  },

  async obtenerBoleta(id: number): Promise<BoletaPago> {
    const response = await axiosInstance.get<ApiResponse<BoletaPago>>(`/rrhh/boletas/${id}`)
    return response.data.data!
  },

  async generarBoletasParaCorte(id: number): Promise<BoletaPago[]> {
    const response = await axiosInstance.post<ApiResponse<BoletaPago[]>>(`/rrhh/cortes/${id}/generar-boletas`)
    return response.data.data || []
  },

  async enviarBoletaADocente(id: number, archivoPdfPath?: string): Promise<BoletaPago> {
    const response = await axiosInstance.post<ApiResponse<BoletaPago>>(
      `/rrhh/boletas/${id}/enviar-docente`,
      archivoPdfPath ? { archivoPdfPath } : {}
    )
    return response.data.data!
  },

  async responderObservacionBoleta(id: number, respuesta: string): Promise<BoletaPago> {
    const response = await axiosInstance.post<ApiResponse<BoletaPago>>(
      `/rrhh/boletas/${id}/responder-observacion`,
      { respuesta }
    )
    return response.data.data!
  },

  async descargarBoleta(id: number): Promise<Blob> {
    const response = await axiosInstance.get(`/rrhh/boletas/${id}/descargar`, { responseType: 'blob' })
    return response.data
  },
}

export default rrhhService

