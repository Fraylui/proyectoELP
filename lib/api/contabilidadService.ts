import axiosInstance from './axiosInstance'
import { ApiResponse, Pago, CortePago, Periodo, Docente, BoletaPago } from '@/types'

const contabilidadService = {
  // Dashboard
  async obtenerDashboard(periodoId?: number): Promise<Record<string, any>> {
    let url = '/contabilidad/dashboard'
    if (periodoId) url += `?periodoId=${periodoId}`
    const response = await axiosInstance.get<ApiResponse<Record<string, any>>>(url)
    return response.data.data || {}
  },

  // Pagos
  async obtenerPagos(periodoId?: number, mes?: number, anio?: number, estado?: string): Promise<Pago[]> {
    let url = '/contabilidad/pagos'
    const params: string[] = []
    if (periodoId) params.push(`periodoId=${periodoId}`)
    if (mes) params.push(`mes=${mes}`)
    if (anio) params.push(`anio=${anio}`)
    if (estado) params.push(`estado=${estado}`)
    if (params.length > 0) url += `?${params.join('&')}`
    const response = await axiosInstance.get<ApiResponse<Pago[]>>(url)
    return response.data.data || []
  },

  async obtenerPago(id: number): Promise<Pago> {
    const response = await axiosInstance.get<ApiResponse<Pago>>(`/contabilidad/pagos/${id}`)
    return response.data.data!
  },

  async obtenerPagosPendientes(): Promise<Pago[]> {
    const response = await axiosInstance.get<ApiResponse<Pago[]>>('/contabilidad/pagos/pendientes')
    return response.data.data || []
  },

  async aprobarPago(id: number): Promise<Pago> {
    const response = await axiosInstance.put<ApiResponse<Pago>>(`/contabilidad/pagos/${id}/aprobar`)
    return response.data.data!
  },

  async rechazarPago(id: number, motivo?: string): Promise<Pago> {
    let url = `/contabilidad/pagos/${id}/rechazar`
    if (motivo) url += `?motivo=${encodeURIComponent(motivo)}`
    const response = await axiosInstance.put<ApiResponse<Pago>>(url)
    return response.data.data!
  },

  async marcarComoPagado(id: number, referenciaBancaria?: string): Promise<Pago> {
    let url = `/contabilidad/pagos/${id}/marcar-pagado`
    if (referenciaBancaria) url += `?referenciaBancaria=${encodeURIComponent(referenciaBancaria)}`
    const response = await axiosInstance.put<ApiResponse<Pago>>(url)
    return response.data.data!
  },

  async aplicarAjuste(id: number, data: {
    montoAjuste: number
    motivo: string
    descripcion?: string
  }): Promise<Pago> {
    const response = await axiosInstance.post<ApiResponse<Pago>>(`/contabilidad/pagos/${id}/ajustar`, data)
    return response.data.data!
  },

  async calcularPagoPorRango(data: {
    docenteId: number
    periodoId: number
    fechaInicio: string
    fechaFin: string
    diasEspecificos?: number[]
    descripcion?: string
  }): Promise<Pago> {
    const response = await axiosInstance.post<ApiResponse<Pago>>('/contabilidad/pagos/calcular-rango', data)
    return response.data.data!
  },

  async obtenerPagosPorDocente(docenteId: number, periodoId?: number): Promise<Pago[]> {
    let url = `/contabilidad/docentes/${docenteId}/pagos`
    if (periodoId) url += `?periodoId=${periodoId}`
    const response = await axiosInstance.get<ApiResponse<Pago[]>>(url)
    return response.data.data || []
  },

  // Cortes de Pago
  async obtenerCortes(estado?: string): Promise<CortePago[]> {
    let url = '/contabilidad/cortes'
    if (estado) url += `?estado=${estado}`
    const response = await axiosInstance.get<ApiResponse<CortePago[]>>(url)
    return response.data.data || []
  },

  async obtenerCorte(id: number): Promise<CortePago> {
    const response = await axiosInstance.get<ApiResponse<CortePago>>(`/contabilidad/cortes/${id}`)
    return response.data.data!
  },

  async crearCorte(data: {
    fechaInicio: string
    fechaFin: string
    tipoCorte: string
  }): Promise<CortePago> {
    const response = await axiosInstance.post<ApiResponse<CortePago>>('/contabilidad/cortes', data)
    return response.data.data!
  },

  async asociarPagosACorte(id: number, pagoIds: number[]): Promise<CortePago> {
    const response = await axiosInstance.post<ApiResponse<CortePago>>(
      `/contabilidad/cortes/${id}/pagos`,
      { pagoIds }
    )
    return response.data.data!
  },

  async generarPdfCorte(id: number, archivoPdfPath?: string): Promise<CortePago> {
    const response = await axiosInstance.post<ApiResponse<CortePago>>(
      `/contabilidad/cortes/${id}/generar-pdf`,
      archivoPdfPath ? { archivoPdfPath } : {}
    )
    return response.data.data!
  },

  async enviarCorteARRHH(id: number, archivoPdfPath: string): Promise<CortePago> {
    const response = await axiosInstance.post<ApiResponse<CortePago>>(
      `/contabilidad/cortes/${id}/enviar-rrhh`,
      { archivoPdfPath }
    )
    return response.data.data!
  },

  async descargarCorte(id: number): Promise<Blob> {
    const response = await axiosInstance.get(`/contabilidad/cortes/${id}/descargar`, { responseType: 'blob' })
    return response.data
  },

  // Catálogos
  async obtenerPeriodos(): Promise<Periodo[]> {
    const response = await axiosInstance.get<ApiResponse<Periodo[]>>('/contabilidad/periodos')
    return response.data.data || []
  },

  async buscarDocentes(query?: string): Promise<Docente[]> {
    let url = '/contabilidad/docentes'
    if (query) url += `?query=${encodeURIComponent(query)}`
    const response = await axiosInstance.get<ApiResponse<Docente[]>>(url)
    return response.data.data || []
  },

  // Descuentos y Ajustes
  async obtenerDescuentos(periodoId?: number): Promise<any[]> {
    let url = '/contabilidad/descuentos'
    if (periodoId) url += `?periodoId=${periodoId}`
    const response = await axiosInstance.get<ApiResponse<any[]>>(url)
    return response.data.data || []
  },

  async obtenerAjustes(): Promise<any[]> {
    const response = await axiosInstance.get<ApiResponse<any[]>>('/contabilidad/ajustes')
    return response.data.data || []
  },

  // Boletas
  async aplicarAjusteBoleta(id: number, data: {
    ajuste: number
    nuevoPdfPath?: string
  }): Promise<BoletaPago> {
    const response = await axiosInstance.post<ApiResponse<BoletaPago>>(
      `/contabilidad/boletas/${id}/aplicar-ajuste`,
      data
    )
    return response.data.data!
  },
}

export default contabilidadService

