package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.dto.DocenteDTO;
import edu.pontificia.gestacademica.dto.UpdateDocenteRequest;
import edu.pontificia.gestacademica.model.Docente;
import edu.pontificia.gestacademica.model.Usuario;
import edu.pontificia.gestacademica.model.Horario;
import edu.pontificia.gestacademica.model.AsignacionCurso;
import edu.pontificia.gestacademica.repository.DocenteRepository;
import edu.pontificia.gestacademica.repository.UsuarioRepository;
import edu.pontificia.gestacademica.repository.HorarioRepository;
import edu.pontificia.gestacademica.repository.AsignacionCursoRepository;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.List;

@Service
public class DocenteService {

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private HorarioRepository horarioRepository;

    @Autowired
    private AsignacionCursoRepository asignacionCursoRepository;

    public DocenteDTO obtenerPerfil(Long docenteId) {
        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

        return convertirADTO(docente);
    }

    public DocenteDTO obtenerPerfilAutenticado() {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getDocente() == null) {
            throw new RuntimeException("El usuario no tiene perfil de docente");
        }

        return convertirADTO(usuario.getDocente());
    }

    @Transactional
    public DocenteDTO actualizarPerfil(Long docenteId, UpdateDocenteRequest request) {
        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        // Actualizar campos editables
        if (request.getTelefono() != null) {
            docente.setTelefono(request.getTelefono());
        }
        if (request.getDireccion() != null) {
            docente.setDireccion(request.getDireccion());
        }
        if (request.getFotoPerfil() != null) {
            docente.setFotoPerfil(request.getFotoPerfil());
        }
        if (request.getDisponibilidadHoraria() != null) {
            docente.setDisponibilidadHoraria(request.getDisponibilidadHoraria());
        }

        docente = docenteRepository.save(docente);

        // Registrar en auditoría
        Usuario usuario = docente.getUsuario();
        auditoriaService.registrarAccion(
                usuario,
                usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                edu.pontificia.gestacademica.model.Auditoria.TipoAccion.ACTUALIZAR,
                "Docente",
                docenteId,
                null,
                null,
                null,
                true,
                null
        );

        return convertirADTO(docente);
    }

    private DocenteDTO convertirADTO(Docente docente) {
        DocenteDTO dto = new DocenteDTO();
        dto.setId(docente.getId());
        dto.setDni(docente.getDni());
        dto.setNombres(docente.getNombres());
        dto.setApellidos(docente.getApellidos());
        dto.setTelefono(docente.getTelefono());
        dto.setDireccion(docente.getDireccion());
        dto.setFechaNacimiento(docente.getFechaNacimiento());
        dto.setFotoPerfil(docente.getFotoPerfil());
        dto.setEspecialidad(docente.getEspecialidad());
        dto.setGradoAcademico(docente.getGradoAcademico());
        dto.setDisponibilidadHoraria(docente.getDisponibilidadHoraria());
        dto.setActivo(docente.getActivo());
        dto.setNombreCompleto(docente.getNombreCompleto());
        
        if (docente.getUsuario() != null) {
            dto.setEmail(docente.getUsuario().getEmail());
        }
        
        return dto;
    }

    @Transactional(readOnly = true)
    public List<DocenteDTO> buscarDocentes(String query) {
        // Optimizado: usar query en BD en lugar de filtrar en memoria
        List<Docente> docentes;
        if (query == null || query.trim().isEmpty()) {
            // Si no hay query, devolver solo activos
            docentes = docenteRepository.findByActivoTrue();
        } else {
            // Usar query optimizada del repositorio
            docentes = docenteRepository.buscarPorNombreODni(query.trim());
        }

        return docentes.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<DocenteDTO> obtenerTodosDocentes() {
        List<Docente> docentes = docenteRepository.findAll(); // Obtener todos, no solo activos
        return docentes.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<DocenteDTO> obtenerDocentesDisponibles(Long horarioId, Long asignacionId, LocalDate fecha) {
        // Obtener el horario
        Horario horario = horarioRepository.findById(horarioId)
                .orElseThrow(() -> new RuntimeException("Horario no encontrado"));
        
        // Obtener todos los docentes activos
        List<Docente> docentes = docenteRepository.findAll()
                .stream()
                .filter(Docente::getActivo)
                .collect(Collectors.toList());
        
        // Filtrar docentes disponibles (sin conflictos en ese horario y fecha)
        List<Docente> docentesDisponibles = new ArrayList<>();
        
        for (Docente docente : docentes) {
            boolean disponible = true;
            
            // Obtener todas las asignaciones activas del docente
            List<AsignacionCurso> asignacionesDocente = asignacionCursoRepository
                    .findByDocenteAndEstado(docente, AsignacionCurso.EstadoAsignacion.ACTIVA);
            
            // Si hay una asignación actual, excluirla de la verificación
            if (asignacionId != null) {
                asignacionesDocente = asignacionesDocente.stream()
                        .filter(a -> !a.getId().equals(asignacionId))
                        .collect(Collectors.toList());
            }
            
            // Verificar conflictos de horario
            for (AsignacionCurso asignacion : asignacionesDocente) {
                List<Horario> horariosAsignacion = horarioRepository.findByCursoIdAndPeriodoId(
                        asignacion.getCurso().getId(),
                        horario.getPeriodo().getId()
                );
                
                for (Horario horarioExistente : horariosAsignacion) {
                    // Verificar si el día de la semana coincide
                    DayOfWeek diaSemana = fecha.getDayOfWeek();
                    if (horarioExistente.getDiaSemana() == diaSemana &&
                        horarioExistente.getDiaSemana() == horario.getDiaSemana()) {
                        // Verificar si los horarios se solapan
                        if (horariosSolapan(
                                horario.getHoraInicio(), horario.getHoraFin(),
                                horarioExistente.getHoraInicio(), horarioExistente.getHoraFin())) {
                            disponible = false;
                            break;
                        }
                    }
                }
                
                if (!disponible) break;
            }
            
            if (disponible) {
                docentesDisponibles.add(docente);
            }
        }
        
        return docentesDisponibles.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    private boolean horariosSolapan(LocalTime inicio1, LocalTime fin1, LocalTime inicio2, LocalTime fin2) {
        return (inicio1.isBefore(fin2) || inicio1.equals(fin2)) &&
               (inicio2.isBefore(fin1) || inicio2.equals(fin1));
    }
}

