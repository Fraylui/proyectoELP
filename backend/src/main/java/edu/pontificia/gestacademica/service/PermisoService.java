package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.dto.CrearPermisoRequest;
import edu.pontificia.gestacademica.dto.PermisoDTO;
import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PermisoService {

    @Autowired
    private PermisoRepository permisoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AsistenciaRepository asistenciaRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private NotificacionService notificacionService;

    @Transactional
    public PermisoDTO crearPermiso(CrearPermisoRequest request) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }

        Docente docente = usuario.getDocente();

        // Validar fechas
        if (request.getFechaFin().isBefore(request.getFechaInicio())) {
            throw new RuntimeException("La fecha de fin debe ser posterior a la fecha de inicio");
        }

        Permiso permiso = new Permiso();
        permiso.setDocente(docente);
        permiso.setFechaInicio(request.getFechaInicio());
        permiso.setFechaFin(request.getFechaFin());
        permiso.setMotivo(request.getMotivo());
        permiso.setDetalles(request.getDetalles());
        permiso.setArchivoAdjunto(request.getArchivoAdjunto());
        permiso.setEstado(Permiso.EstadoPermiso.PENDIENTE);
        permiso.setFechaSolicitud(LocalDateTime.now());

        permiso = permisoRepository.save(permiso);

        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.CREAR,
                "Permiso",
                permiso.getId(),
                null,
                null,
                null,
                true,
                null
        );

        // Notificar a Área Académica
        notificacionService.enviarNotificacionPermisoNuevo(permiso);

        return convertirADTO(permiso);
    }

    @Transactional
    public PermisoDTO aprobarPermiso(Long permisoId, String observaciones) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Permiso permiso = permisoRepository.findById(permisoId)
                .orElseThrow(() -> new RuntimeException("Permiso no encontrado"));

        permiso.setEstado(Permiso.EstadoPermiso.APROBADO);
        permiso.setRevisadoPor(usuario);
        permiso.setFechaRevision(LocalDateTime.now());
        permiso.setObservaciones(observaciones);
        permiso = permisoRepository.save(permiso);

        // Marcar asistencias como JUSTIFICADO
        marcarAsistenciasComoJustificadas(permiso);

        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.ACTUALIZAR,
                "Permiso",
                permisoId,
                null,
                null,
                null,
                true,
                null
        );

        // Notificar al docente
        notificacionService.enviarNotificacionPermisoAprobado(permiso);

        return convertirADTO(permiso);
    }

    @Transactional
    public PermisoDTO rechazarPermiso(Long permisoId, String observaciones) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Permiso permiso = permisoRepository.findById(permisoId)
                .orElseThrow(() -> new RuntimeException("Permiso no encontrado"));

        permiso.setEstado(Permiso.EstadoPermiso.RECHAZADO);
        permiso.setRevisadoPor(usuario);
        permiso.setFechaRevision(LocalDateTime.now());
        permiso.setObservaciones(observaciones);
        permiso = permisoRepository.save(permiso);

        // Registrar en auditoría
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                Auditoria.TipoAccion.ACTUALIZAR,
                "Permiso",
                permisoId,
                null,
                null,
                null,
                true,
                null
        );

        // Notificar al docente
        notificacionService.enviarNotificacionPermisoRechazado(permiso);

        return convertirADTO(permiso);
    }

    private void marcarAsistenciasComoJustificadas(Permiso permiso) {
        LocalDate fechaInicio = permiso.getFechaInicio();
        LocalDate fechaFin = permiso.getFechaFin();

        // Obtener todas las asistencias del docente en el rango de fechas
        List<Asistencia> asistencias = asistenciaRepository
                .findByDocenteAndFechaBetween(permiso.getDocente(), fechaInicio, fechaFin);

        for (Asistencia asistencia : asistencias) {
            asistencia.setEstado(Asistencia.EstadoAsistencia.JUSTIFICADO);
            asistencia.setMinutosRetraso(null);
            asistenciaRepository.save(asistencia);
        }
    }

    public List<PermisoDTO> obtenerPermisosDocenteAutenticado() {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }

        List<Permiso> permisos = permisoRepository.findByDocente(usuario.getDocente());
        return permisos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<PermisoDTO> obtenerPermisosPendientes() {
        List<Permiso> permisos = permisoRepository.findByEstado(Permiso.EstadoPermiso.PENDIENTE);
        return permisos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    private PermisoDTO convertirADTO(Permiso permiso) {
        PermisoDTO dto = new PermisoDTO();
        dto.setId(permiso.getId());
        dto.setDocenteId(permiso.getDocente().getId());
        dto.setDocenteNombre(permiso.getDocente().getNombreCompleto());
        dto.setFechaInicio(permiso.getFechaInicio());
        dto.setFechaFin(permiso.getFechaFin());
        dto.setMotivo(permiso.getMotivo());
        dto.setDetalles(permiso.getDetalles());
        dto.setArchivoAdjunto(permiso.getArchivoAdjunto());
        dto.setEstado(permiso.getEstado().name());
        dto.setFechaSolicitud(permiso.getFechaSolicitud());
        
        if (permiso.getRevisadoPor() != null) {
            dto.setRevisadoPorId(permiso.getRevisadoPor().getId());
            dto.setRevisadoPorNombre(permiso.getRevisadoPor().getEmail());
        }
        
        dto.setFechaRevision(permiso.getFechaRevision());
        dto.setObservaciones(permiso.getObservaciones());
        
        return dto;
    }
}












