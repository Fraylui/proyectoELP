package edu.pontificia.gestacademica.config;

import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ConfiguracionSistemaRepository configuracionSistemaRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String... args) {
        // Actualizar esquema de base de datos si es necesario
        actualizarEsquemaBaseDatos();

        if (rolRepository.count() == 0) {
            inicializarRoles();
        }

        if (usuarioRepository.count() == 0) {
            inicializarUsuarios();
        }

        if (configuracionSistemaRepository.count() == 0) {
            inicializarConfiguraciones();
        }
    }

    private void actualizarEsquemaBaseDatos() {
        try {
            // Verificar si la columna aula_id en horarios es nullable
            String sql = "SELECT is_nullable FROM information_schema.columns " +
                        "WHERE table_name = 'horarios' AND column_name = 'aula_id'";
            
            String isNullable = jdbcTemplate.queryForObject(sql, String.class);
            
            // Si no es nullable, hacer el cambio
            if ("NO".equals(isNullable)) {
                jdbcTemplate.execute("ALTER TABLE horarios ALTER COLUMN aula_id DROP NOT NULL");
                logger.info("✓ Columna aula_id en tabla horarios actualizada para permitir NULL");
            }
        } catch (Exception e) {
            // Si la tabla no existe aún, ignorar el error (Hibernate la creará)
            logger.debug("Nota: La tabla horarios aún no existe o no se pudo verificar: {}", e.getMessage());
        }
    }

    private void inicializarRoles() {
        Rol rolDocente = new Rol();
        rolDocente.setNombre(Rol.TipoRol.DOCENTE);
        rolDocente.setDescripcion("Docente de la institución");
        rolDocente.setActivo(true);
        rolRepository.save(rolDocente);

        Rol rolAcademica = new Rol();
        rolAcademica.setNombre(Rol.TipoRol.ACADEMICA);
        rolAcademica.setDescripcion("Área Académica");
        rolAcademica.setActivo(true);
        rolRepository.save(rolAcademica);

        Rol rolRRHH = new Rol();
        rolRRHH.setNombre(Rol.TipoRol.RRHH);
        rolRRHH.setDescripcion("Recursos Humanos");
        rolRRHH.setActivo(true);
        rolRepository.save(rolRRHH);

        Rol rolContabilidad = new Rol();
        rolContabilidad.setNombre(Rol.TipoRol.CONTABILIDAD);
        rolContabilidad.setDescripcion("Contabilidad y Finanzas");
        rolContabilidad.setActivo(true);
        rolRepository.save(rolContabilidad);

        Rol rolAdmin = new Rol();
        rolAdmin.setNombre(Rol.TipoRol.ADMINISTRACION);
        rolAdmin.setDescripcion("Administración General");
        rolAdmin.setActivo(true);
        rolRepository.save(rolAdmin);
    }

    private void inicializarUsuarios() {
        String passwordDefault = passwordEncoder.encode("123456");

        // Usuario Docente: ana.torres@pontificia.edu
        Usuario usuarioDocente = new Usuario();
        usuarioDocente.setEmail("ana.torres@pontificia.edu");
        usuarioDocente.setPassword(passwordDefault);
        usuarioDocente.setActivo(true);
        Set<Rol> rolesDocente = new HashSet<>();
        rolesDocente.add(rolRepository.findByNombre(Rol.TipoRol.DOCENTE).orElseThrow());
        usuarioDocente.setRoles(rolesDocente);
        usuarioDocente.setFechaCreacion(LocalDateTime.now());
        usuarioDocente = usuarioRepository.save(usuarioDocente);

        Docente docente = new Docente();
        docente.setUsuario(usuarioDocente);
        docente.setDni("12345678");
        docente.setNombres("Ana");
        docente.setApellidos("Torres");
        docente.setTelefono("987654321");
        docente.setDireccion("Av. Principal 123");
        docente.setEspecialidad("Matemáticas");
        docente.setGradoAcademico("Magíster");
        docente.setActivo(true);
        docente.setFechaCreacion(LocalDateTime.now());
        docenteRepository.save(docente);

        // Usuario Área Académica: carlos.vega@pontificia.edu
        Usuario usuarioAcademica = new Usuario();
        usuarioAcademica.setEmail("carlos.vega@pontificia.edu");
        usuarioAcademica.setPassword(passwordDefault);
        usuarioAcademica.setActivo(true);
        Set<Rol> rolesAcademica = new HashSet<>();
        rolesAcademica.add(rolRepository.findByNombre(Rol.TipoRol.ACADEMICA).orElseThrow());
        usuarioAcademica.setRoles(rolesAcademica);
        usuarioAcademica.setFechaCreacion(LocalDateTime.now());
        usuarioRepository.save(usuarioAcademica);

        // Usuario RRHH: luisa.mendez@pontificia.edu
        Usuario usuarioRRHH = new Usuario();
        usuarioRRHH.setEmail("luisa.mendez@pontificia.edu");
        usuarioRRHH.setPassword(passwordDefault);
        usuarioRRHH.setActivo(true);
        Set<Rol> rolesRRHH = new HashSet<>();
        rolesRRHH.add(rolRepository.findByNombre(Rol.TipoRol.RRHH).orElseThrow());
        usuarioRRHH.setRoles(rolesRRHH);
        usuarioRRHH.setFechaCreacion(LocalDateTime.now());
        usuarioRepository.save(usuarioRRHH);

        // Usuario Contabilidad: jorge.luna@pontificia.edu
        Usuario usuarioContabilidad = new Usuario();
        usuarioContabilidad.setEmail("jorge.luna@pontificia.edu");
        usuarioContabilidad.setPassword(passwordDefault);
        usuarioContabilidad.setActivo(true);
        Set<Rol> rolesContabilidad = new HashSet<>();
        rolesContabilidad.add(rolRepository.findByNombre(Rol.TipoRol.CONTABILIDAD).orElseThrow());
        usuarioContabilidad.setRoles(rolesContabilidad);
        usuarioContabilidad.setFechaCreacion(LocalDateTime.now());
        usuarioRepository.save(usuarioContabilidad);

        // Usuario Administración: sofia.ramos@pontificia.edu
        Usuario usuarioAdmin = new Usuario();
        usuarioAdmin.setEmail("sofia.ramos@pontificia.edu");
        usuarioAdmin.setPassword(passwordDefault);
        usuarioAdmin.setActivo(true);
        Set<Rol> rolesAdmin = new HashSet<>();
        rolesAdmin.add(rolRepository.findByNombre(Rol.TipoRol.ADMINISTRACION).orElseThrow());
        usuarioAdmin.setRoles(rolesAdmin);
        usuarioAdmin.setFechaCreacion(LocalDateTime.now());
        usuarioRepository.save(usuarioAdmin);
    }

    private void inicializarConfiguraciones() {
        Usuario admin = usuarioRepository.findByEmail("sofia.ramos@pontificia.edu").orElse(null);

        // Tolerancia de asistencia (5 minutos)
        ConfiguracionSistema tolerancia = new ConfiguracionSistema();
        tolerancia.setClave("TOLERANCIA_MINUTOS");
        tolerancia.setValor("5");
        tolerancia.setTipo(ConfiguracionSistema.TipoConfiguracion.INTEGER);
        tolerancia.setDescripcion("Minutos de tolerancia antes de aplicar descuentos por tardanza");
        tolerancia.setModificadoPor(admin);
        tolerancia.setFechaModificacion(LocalDateTime.now());
        configuracionSistemaRepository.save(tolerancia);

        // Tarifa horaria base
        ConfiguracionSistema tarifa = new ConfiguracionSistema();
        tarifa.setClave("TARIFA_HORA_BASE");
        tarifa.setValor("50.00");
        tarifa.setTipo(ConfiguracionSistema.TipoConfiguracion.DECIMAL);
        tarifa.setDescripcion("Tarifa horaria base en soles");
        tarifa.setModificadoPor(admin);
        tarifa.setFechaModificacion(LocalDateTime.now());
        configuracionSistemaRepository.save(tarifa);

        // SLA de trámites (5 días)
        ConfiguracionSistema sla = new ConfiguracionSistema();
        sla.setClave("DIAS_SLA_TRAMITES");
        sla.setValor("5");
        sla.setTipo(ConfiguracionSistema.TipoConfiguracion.INTEGER);
        sla.setDescripcion("Días hábiles de SLA para resolución de trámites");
        sla.setModificadoPor(admin);
        sla.setFechaModificacion(LocalDateTime.now());
        configuracionSistemaRepository.save(sla);

        // Descuento por tardanza 5-15 min
        ConfiguracionSistema descTardanza1 = new ConfiguracionSistema();
        descTardanza1.setClave("DESCUENTO_TARDANZA_5_15MIN");
        descTardanza1.setValor("10");
        descTardanza1.setTipo(ConfiguracionSistema.TipoConfiguracion.DECIMAL);
        descTardanza1.setDescripcion("Porcentaje de descuento por tardanza de 5 a 15 minutos");
        descTardanza1.setModificadoPor(admin);
        descTardanza1.setFechaModificacion(LocalDateTime.now());
        configuracionSistemaRepository.save(descTardanza1);

        // Descuento por tardanza 15-30 min
        ConfiguracionSistema descTardanza2 = new ConfiguracionSistema();
        descTardanza2.setClave("DESCUENTO_TARDANZA_15_30MIN");
        descTardanza2.setValor("25");
        descTardanza2.setTipo(ConfiguracionSistema.TipoConfiguracion.DECIMAL);
        descTardanza2.setDescripcion("Porcentaje de descuento por tardanza de 15 a 30 minutos");
        descTardanza2.setModificadoPor(admin);
        descTardanza2.setFechaModificacion(LocalDateTime.now());
        configuracionSistemaRepository.save(descTardanza2);

        // Descuento por tardanza +30 min
        ConfiguracionSistema descTardanza3 = new ConfiguracionSistema();
        descTardanza3.setClave("DESCUENTO_TARDANZA_MAS_30MIN");
        descTardanza3.setValor("50");
        descTardanza3.setTipo(ConfiguracionSistema.TipoConfiguracion.DECIMAL);
        descTardanza3.setDescripcion("Porcentaje de descuento por tardanza de más de 30 minutos");
        descTardanza3.setModificadoPor(admin);
        descTardanza3.setFechaModificacion(LocalDateTime.now());
        configuracionSistemaRepository.save(descTardanza3);

        // Bonificación por puntualidad perfecta
        ConfiguracionSistema bonifPuntualidad = new ConfiguracionSistema();
        bonifPuntualidad.setClave("BONIFICACION_PUNTUALIDAD_PERFECTA");
        bonifPuntualidad.setValor("5");
        bonifPuntualidad.setTipo(ConfiguracionSistema.TipoConfiguracion.DECIMAL);
        bonifPuntualidad.setDescripcion("Porcentaje de bonificación por puntualidad perfecta (0% tardanzas)");
        bonifPuntualidad.setModificadoPor(admin);
        bonifPuntualidad.setFechaModificacion(LocalDateTime.now());
        configuracionSistemaRepository.save(bonifPuntualidad);

        // Bonificación por asistencia completa
        ConfiguracionSistema bonifAsistencia = new ConfiguracionSistema();
        bonifAsistencia.setClave("BONIFICACION_ASISTENCIA_COMPLETA");
        bonifAsistencia.setValor("3");
        bonifAsistencia.setTipo(ConfiguracionSistema.TipoConfiguracion.DECIMAL);
        bonifAsistencia.setDescripcion("Porcentaje de bonificación por asistencia completa (100% clases dictadas)");
        bonifAsistencia.setModificadoPor(admin);
        bonifAsistencia.setFechaModificacion(LocalDateTime.now());
        configuracionSistemaRepository.save(bonifAsistencia);
    }
}

