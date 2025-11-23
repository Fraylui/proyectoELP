package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.dto.ActualizarAsistenciaRequest;
import edu.pontificia.gestacademica.dto.AsistenciaDTO;
import edu.pontificia.gestacademica.dto.MarcarAsistenciaRequest;
import edu.pontificia.gestacademica.exception.*;
import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AsistenciaService {

    @Autowired
    private AsistenciaRepository asistenciaRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private HorarioRepository horarioRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private AsignacionCursoRepository asignacionCursoRepository;

    @Autowired
    private ConfiguracionSistemaRepository configuracionSistemaRepository;

    @Autowired(required = false)
    private ConfiguracionSistemaService configuracionSistemaService;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional
    public AsistenciaDTO marcarAsistencia(MarcarAsistenciaRequest request) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new UsuarioNotFoundException(userPrincipal.getId()));

        if (usuario.getDocente() == null) {
            throw new UsuarioNoEsDocenteException(userPrincipal.getId());
        }

        Docente docente = usuario.getDocente();
        Curso curso = cursoRepository.findById(request.getCursoId())
                .orElseThrow(() -> new CursoNotFoundException(request.getCursoId()));

        Horario horario = horarioRepository.findById(request.getHorarioId())
                .orElseThrow(() -> new HorarioNotFoundException(request.getHorarioId()));

        LocalDate fecha = LocalDate.now();
        LocalTime horaActual = LocalTime.now();

        // Validar que el docente esté asignado al curso
        Optional<AsignacionCurso> asignacion = asignacionCursoRepository
                .findByDocenteAndCursoIdAndPeriodoId(docente, curso.getId(), curso.getPeriodo().getId());
        
        if (asignacion.isEmpty() || asignacion.get().getEstado() != AsignacionCurso.EstadoAsignacion.ACTIVA) {
            throw new OperacionNoPermitidaException("No estás asignado a este curso en el periodo actual");
        }

        // Validar que el horario corresponda al día actual
        DayOfWeek diaActual = fecha.getDayOfWeek();
        if (horario.getDiaSemana() != diaActual) {
            throw new RuntimeException("El horario no corresponde al día actual");
        }

        // Buscar asistencia existente o crear nueva
        Optional<Asistencia> asistenciaExistente = asistenciaRepository
                .findByDocenteAndCursoAndFechaAndHorario(docente, curso, fecha, horario);

        Asistencia asistencia;
        if (asistenciaExistente.isPresent()) {
            asistencia = asistenciaExistente.get();
            
            // Si es para marcar salida y ya hay entrada
            if (request.getTipo() != null && request.getTipo().equals("SALIDA")) {
                if (asistencia.getHoraEntrada() == null) {
                    throw new RuntimeException("Debe marcar entrada primero antes de marcar salida");
                }
                if (asistencia.getHoraSalida() != null) {
                    throw new RuntimeException("Ya se marcó salida para esta clase");
                }
                asistencia.setHoraSalida(horaActual);
                asistencia.setProcesado(false);
            } 
            // Si es para marcar entrada y no hay entrada
            else if (request.getTipo() == null || request.getTipo().equals("ENTRADA")) {
                if (asistencia.getHoraEntrada() != null) {
                    throw new RuntimeException("Ya se marcó entrada para esta clase. Para marcar salida use tipo SALIDA");
                }
                asistencia.setHoraEntrada(horaActual);
                asistencia.setRegistradoPor(usuario);
                asistencia.setProcesado(false);
                asistencia = calcularEstadoYDescuento(asistencia, horario, horaActual);
            }
        } else {
            // Crear nueva asistencia para ENTRADA
            asistencia = new Asistencia();
            asistencia.setDocente(docente);
            asistencia.setCurso(curso);
            asistencia.setHorario(horario);
            asistencia.setFecha(fecha);
            
            if (request.getTipo() != null && request.getTipo().equals("SALIDA")) {
                throw new RuntimeException("Debe marcar entrada primero antes de marcar salida");
            }
            
            asistencia.setHoraEntrada(horaActual);
            asistencia.setRegistradoPor(usuario);
            asistencia.setProcesado(false);
            
            asistencia = calcularEstadoYDescuento(asistencia, horario, horaActual);
        }

        asistencia = asistenciaRepository.save(asistencia);

        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.MARCAR_ASISTENCIA,
                "Asistencia",
                asistencia.getId(),
                null,
                null,
                null,
                true,
                null
        );

        return convertirADTO(asistencia);
    }

    private Asistencia calcularEstadoYDescuento(Asistencia asistencia, Horario horario, LocalTime horaActual) {
        LocalTime horaInicio = horario.getHoraInicio();
        
        // Obtener tolerancia de configuración (por defecto 5 minutos)
        int toleranciaMinutos = obtenerToleranciaMinutos();
        
        // Calcular minutos de retraso
        long minutosRetraso = ChronoUnit.MINUTES.between(horaInicio, horaActual);
        
        if (minutosRetraso <= toleranciaMinutos) {
            // Dentro de la tolerancia
            asistencia.setEstado(Asistencia.EstadoAsistencia.PRESENTE);
            asistencia.setMinutosRetraso(0);
        } else if (minutosRetraso <= 15) {
            // Tardanza 5-15 minutos: 10% descuento
            asistencia.setEstado(Asistencia.EstadoAsistencia.TARDE);
            asistencia.setMinutosRetraso((int) minutosRetraso);
        } else if (minutosRetraso <= 30) {
            // Tardanza 15-30 minutos: 25% descuento
            asistencia.setEstado(Asistencia.EstadoAsistencia.TARDE);
            asistencia.setMinutosRetraso((int) minutosRetraso);
        } else {
            // Tardanza más de 30 minutos: 50% descuento
            asistencia.setEstado(Asistencia.EstadoAsistencia.TARDE);
            asistencia.setMinutosRetraso((int) minutosRetraso);
        }
        
        return asistencia;
    }

    private int obtenerToleranciaMinutos() {
        // Usar servicio con caché si está disponible, sino usar repositorio directamente
        if (configuracionSistemaService != null) {
            return configuracionSistemaService.obtenerValorInteger("TOLERANCIA_MINUTOS", 5);
        }
        return configuracionSistemaRepository
                .findByClave("TOLERANCIA_MINUTOS")
                .map(config -> Integer.parseInt(config.getValor()))
                .orElse(5); // Por defecto 5 minutos
    }

    @Transactional(readOnly = true)
    public List<AsistenciaDTO> obtenerAsistenciasDocente(Long docenteId, LocalDate fechaInicio, LocalDate fechaFin) {
        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

        List<Asistencia> asistencias;
        if (fechaInicio != null && fechaFin != null) {
            asistencias = asistenciaRepository.findByDocenteAndFechaBetween(docente, fechaInicio, fechaFin);
        } else {
            asistencias = asistenciaRepository.findByDocente(docente);
        }

        return asistencias.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<AsistenciaDTO> obtenerAsistenciasDocenteAutenticado(LocalDate fechaInicio, LocalDate fechaFin) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }

        return obtenerAsistenciasDocente(usuario.getDocente().getId(), fechaInicio, fechaFin);
    }

    private AsistenciaDTO convertirADTO(Asistencia asistencia) {
        AsistenciaDTO dto = new AsistenciaDTO();
        dto.setId(asistencia.getId());
        dto.setDocenteId(asistencia.getDocente().getId());
        dto.setDocenteNombre(asistencia.getDocente().getNombreCompleto());
        dto.setCursoId(asistencia.getCurso().getId());
        dto.setCursoNombre(asistencia.getCurso().getNombre());
        dto.setHorarioId(asistencia.getHorario().getId());
        dto.setFecha(asistencia.getFecha());
        dto.setHoraEntrada(asistencia.getHoraEntrada());
        dto.setHoraSalida(asistencia.getHoraSalida());
        dto.setEstado(asistencia.getEstado().name());
        dto.setMinutosRetraso(asistencia.getMinutosRetraso());
        dto.setObservaciones(asistencia.getObservaciones());
        // Convertir LocalTime a String formato HH:mm
        if (asistencia.getHorario() != null && asistencia.getHorario().getHoraInicio() != null) {
            dto.setHoraInicioProgramada(asistencia.getHorario().getHoraInicio().toString());
        }
        if (asistencia.getHorario() != null && asistencia.getHorario().getHoraFin() != null) {
            dto.setHoraFinProgramada(asistencia.getHorario().getHoraFin().toString());
        }
        return dto;
    }

    @Transactional(readOnly = true)
    public List<AsistenciaDTO> obtenerAsistenciasPendientes() {
        // Optimizado: Filtrar en la base de datos en lugar de cargar todas las asistencias en memoria
        List<Asistencia> asistencias = asistenciaRepository.findPendientes();

        return asistencias.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AsistenciaDTO validarAsistencia(Long asistenciaId, ActualizarAsistenciaRequest request) {
        Asistencia asistencia = asistenciaRepository.findById(asistenciaId)
                .orElseThrow(() -> new AsistenciaNotFoundException(asistenciaId));

        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new UsuarioNotFoundException(userPrincipal.getId()));

        if (request.getEstado() != null) {
            asistencia.setEstado(Asistencia.EstadoAsistencia.valueOf(request.getEstado()));
        }
        if (request.getMinutosRetraso() != null) {
            asistencia.setMinutosRetraso(request.getMinutosRetraso());
        }
        if (request.getJustificacion() != null) {
            asistencia.setObservaciones(request.getJustificacion());
        }

        asistencia = asistenciaRepository.save(asistencia);

        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.ACTUALIZAR,
                "Asistencia",
                asistenciaId,
                null,
                null,
                null,
                true,
                null
        );

        return convertirADTO(asistencia);
    }
}

