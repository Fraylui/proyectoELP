package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.dto.ActualizarCursoRequest;
import edu.pontificia.gestacademica.dto.CrearCursoRequest;
import edu.pontificia.gestacademica.dto.CursoDTO;
import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CursoService {

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private CarreraRepository carreraRepository;

    @Autowired
    private CicloRepository cicloRepository;

    @Autowired
    private PeriodoRepository periodoRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional
    public CursoDTO crearCurso(CrearCursoRequest request) {
        Carrera carrera = carreraRepository.findById(request.getCarreraId())
                .orElseThrow(() -> new RuntimeException("Carrera no encontrada"));

        Ciclo ciclo = cicloRepository.findById(request.getCicloId())
                .orElseThrow(() -> new RuntimeException("Ciclo no encontrado"));

        Periodo periodo = periodoRepository.findById(request.getPeriodoId())
                .orElseThrow(() -> new RuntimeException("Periodo no encontrado"));

        // Generar código automáticamente si no se proporciona
        String codigo = request.getCodigo();
        if (codigo == null || codigo.trim().isEmpty()) {
            codigo = generarCodigoCurso(request.getNombre(), carrera.getCodigo(), ciclo.getNumero());
        }
        
        // Verificar que el código no exista
        while (cursoRepository.findByCodigo(codigo).isPresent()) {
            codigo = generarCodigoCursoUnico(request.getNombre(), carrera.getCodigo(), ciclo.getNumero());
        }

        Curso curso = new Curso();
        curso.setCodigo(codigo);
        curso.setNombre(request.getNombre());
        curso.setCarrera(carrera);
        curso.setCiclo(ciclo);
        curso.setCreditos(request.getCreditos());
        curso.setHoras(request.getHoras());
        curso.setPeriodo(periodo);
        curso.setActivo(true);

        curso = cursoRepository.save(curso);

        // Registrar en auditoría
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        if (usuario != null) {
            auditoriaService.registrarAccion(
                    usuario,
                    usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                    Auditoria.TipoAccion.CREAR,
                    "Curso",
                    curso.getId(),
                    null,
                    null,
                    null,
                    true,
                    null
            );
        }

        return convertirADTO(curso);
    }

    @Transactional
    public CursoDTO actualizarCurso(Long cursoId, ActualizarCursoRequest request) {
        Curso curso = cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        if (request.getNombre() != null) {
            curso.setNombre(request.getNombre());
        }
        if (request.getCreditos() != null) {
            curso.setCreditos(request.getCreditos());
        }
        if (request.getHoras() != null) {
            curso.setHoras(request.getHoras());
        }
        if (request.getActivo() != null) {
            curso.setActivo(request.getActivo());
        }

        curso = cursoRepository.save(curso);

        // Registrar en auditoría
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        if (usuario != null) {
            auditoriaService.registrarAccion(
                    usuario,
                    usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                    Auditoria.TipoAccion.ACTUALIZAR,
                    "Curso",
                    cursoId,
                    null,
                    null,
                    null,
                    true,
                    null
            );
        }

        return convertirADTO(curso);
    }

    @Transactional
    public void desactivarCurso(Long cursoId) {
        Curso curso = cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        curso.setActivo(false);
        cursoRepository.save(curso);

        // Registrar en auditoría
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        if (usuario != null) {
            auditoriaService.registrarAccion(
                    usuario,
                    usuario.getRolPrincipal() != null ? usuario.getRolPrincipal().name() : "SIN_ROL",
                    Auditoria.TipoAccion.ACTUALIZAR,
                    "Curso",
                    cursoId,
                    null,
                    null,
                    null,
                    true,
                    null
            );
        }
    }

    public List<CursoDTO> obtenerCursos(Long periodoId, Long carreraId, Boolean activo) {
        // Optimizado: Filtrar todo en la base de datos en una sola query
        List<Curso> cursos = cursoRepository.findWithFilters(periodoId, carreraId, activo);
        
        return cursos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene cursos con paginación (optimizado - filtra y pagina en BD)
     */
    @Transactional(readOnly = true)
    public Page<CursoDTO> obtenerCursos(Long periodoId, Long carreraId, Boolean activo, Pageable pageable) {
        // Usar paginación en base de datos
        Page<Curso> cursosPage = cursoRepository.findWithFilters(periodoId, carreraId, activo, pageable);
        
        return cursosPage.map(this::convertirADTO);
    }

    public CursoDTO obtenerCursoPorId(Long cursoId) {
        // Usar método optimizado que carga relaciones en una sola query
        Curso curso = cursoRepository.findByIdWithRelations(cursoId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));
        return convertirADTO(curso);
    }

    private CursoDTO convertirADTO(Curso curso) {
        CursoDTO dto = new CursoDTO();
        dto.setId(curso.getId());
        dto.setCodigo(curso.getCodigo());
        dto.setNombre(curso.getNombre());
        dto.setCarreraId(curso.getCarrera().getId());
        dto.setCarreraNombre(curso.getCarrera().getNombre());
        dto.setCicloId(curso.getCiclo().getId());
        dto.setNumeroCiclo(curso.getCiclo().getNumero());
        dto.setCreditos(curso.getCreditos());
        dto.setHoras(curso.getHoras());
        dto.setPeriodoId(curso.getPeriodo().getId());
        dto.setPeriodoCodigo(curso.getPeriodo().getCodigo());
        dto.setActivo(curso.getActivo());
        return dto;
    }
    
    private String generarCodigoCurso(String nombre, String codigoCarrera, Integer numeroCiclo) {
        // Formato: CARRERA-CICLO-INICIALES
        // Ejemplo: IS-1-MAT (Ingeniería de Sistemas, Ciclo 1, Matemática)
        
        // Extraer iniciales del nombre del curso
        String[] palabras = nombre.toUpperCase().split(" ");
        StringBuilder iniciales = new StringBuilder();
        
        for (String palabra : palabras) {
            // Saltar palabras comunes
            if (!palabra.equals("DE") && !palabra.equals("LA") && !palabra.equals("EL") && 
                !palabra.equals("EN") && !palabra.equals("Y") && !palabra.equals("I") &&
                !palabra.equals("II") && !palabra.equals("III") && !palabra.equals("IV")) {
                if (iniciales.length() < 3 && palabra.length() > 0) {
                    iniciales.append(palabra.charAt(0));
                }
            }
        }
        
        // Si no hay suficientes iniciales, usar las primeras letras del nombre
        if (iniciales.length() < 2) {
            String sinEspacios = nombre.replaceAll("[^A-Za-z]", "").toUpperCase();
            if (sinEspacios.length() >= 3) {
                iniciales = new StringBuilder(sinEspacios.substring(0, Math.min(3, sinEspacios.length())));
            } else {
                iniciales = new StringBuilder(sinEspacios);
            }
        }
        
        return codigoCarrera + "-" + numeroCiclo + "-" + iniciales.toString();
    }
    
    private String generarCodigoCursoUnico(String nombre, String codigoCarrera, Integer numeroCiclo) {
        String baseCodigo = generarCodigoCurso(nombre, codigoCarrera, numeroCiclo);
        int contador = 1;
        String codigo = baseCodigo;
        
        while (cursoRepository.findByCodigo(codigo).isPresent()) {
            codigo = baseCodigo + "-" + contador;
            contador++;
        }
        
        return codigo;
    }
}

