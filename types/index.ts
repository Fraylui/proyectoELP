// Tipos principales del sistema

export interface User {
  id: number
  email: string
  roles: string[]
  nombre?: string
}

export interface AuthResponse {
  accessToken: string
  refreshToken?: string
  tokenType?: string
  id: number
  email: string
  nombre?: string
  roles: string[] | Set<string>
}

export interface ApiResponse<T> {
  success: boolean
  data?: T
  error?: {
    message: string
    code?: string
  }
  message?: string
}

// Docente
export interface Docente {
  id: number
  nombreCompleto: string
  email: string
  telefono?: string
  direccion?: string
  fechaNacimiento?: string
  activo: boolean
}

// Asistencia
export interface Asistencia {
  id: number
  fecha: string
  horaInicioProgramada?: string
  horaFinProgramada?: string
  horaInicioReal?: string
  horaFinReal?: string
  estado: 'PRESENTE' | 'FALTA' | 'TARDE' | 'JUSTIFICADA'
  cursoNombre?: string
  cursoId?: number
  docenteId?: number
  docenteNombre?: string
}

// Horario
export interface Horario {
  id: number
  diaSemana: string
  horaInicio: string
  horaFin: string
  cursoNombre?: string
  cursoId?: number
  aulaNombre?: string
  aulaId?: number
}

// Curso
export interface Curso {
  id: number
  nombre: string
  codigo?: string
  creditos?: number
  carreraNombre?: string
  carreraId?: number
  cicloNombre?: string
  cicloId?: number
  activo: boolean
}

// Permiso
export interface Permiso {
  id: number
  fechaInicio: string
  fechaFin: string
  motivo: string
  tipoPermiso: string
  estado: 'PENDIENTE' | 'APROBADO' | 'RECHAZADO'
  observaciones?: string
  docenteId?: number
  docenteNombre?: string
}

// Pago
export interface Pago {
  id: number
  monto: number
  fecha: string
  concepto: string
  estado: 'PENDIENTE' | 'PAGADO' | 'CANCELADO'
  referenciaBancaria?: string
  docenteId?: number
  docenteNombre?: string
  periodoId?: number
  periodoNombre?: string
}

// Tramite
export interface Tramite {
  id: number
  tipoTramite: string
  descripcion: string
  estado: 'PENDIENTE' | 'EN_PROCESO' | 'COMPLETADO' | 'RECHAZADO'
  prioridad: 'BAJA' | 'MEDIA' | 'ALTA'
  fechaCreacion: string
  fechaActualizacion?: string
  usuarioId?: number
}

// Documento
export interface Documento {
  id: number
  nombre: string
  tipo: string
  url?: string
  fechaSubida: string
  usuarioId?: number
}

// Periodo
export interface Periodo {
  id: number
  nombre: string
  codigo?: string
  fechaInicio: string
  fechaFin: string
  estado?: string
  activo: boolean
}

// Carrera
export interface Carrera {
  id: number
  nombre: string
  codigo?: string
  duracionCiclos?: number
  descripcion?: string
  activo: boolean
}

// Aula
export interface Aula {
  id: number
  nombre: string
  codigo?: string
  capacidad?: number
  tipo?: string
  estado?: string
  equipamiento?: string
  edificio?: string
  piso?: number
  activo: boolean
}

// Ciclo
export interface Ciclo {
  id: number
  nombre?: string
  numero?: number
  descripcion?: string
  carreraId?: number
  carreraNombre?: string
  activo?: boolean
}

// Usuario
export interface Usuario {
  id: number
  email: string
  activo: boolean
  roles?: string[]
  docenteId?: number
  docente?: Docente
}

// Configuración
export interface Configuracion {
  id: number
  clave: string
  valor: string
  descripcion?: string
  tipo?: string
}

// Asignación Curso
export interface AsignacionCurso {
  id: number
  periodoId: number
  periodoNombre?: string
  cursoId: number
  cursoNombre?: string
  docenteId: number
  docenteNombre?: string
  estado: 'ACTIVA' | 'CANCELADA' | 'FINALIZADA'
  fechaAsignacion?: string
}

// Conflicto Horario
export interface ConflictoHorario {
  id: number
  horario1Id: number
  horario2Id: number
  tipo: string
  descripcion: string
  periodoId?: number
}

// Boleta de Pago
export interface BoletaPago {
  id: number
  numeroBoleta?: string
  docenteId: number
  docenteNombre?: string
  periodoId?: number
  periodoNombre?: string
  monto?: number
  estado?: string
  fechaGeneracion?: string
  fechaEnvio?: string
  fechaRecepcion?: string
  archivoPdfUrl?: string
  observaciones?: string
  respuestaObservacion?: string
  corteId?: number
}

// Corte de Pago
export interface CortePago {
  id: number
  numeroCorte?: string
  periodoId?: number
  periodoNombre?: string
  fechaCorte?: string
  estado?: string
  totalMonto?: number
  totalBoletas?: number
}
