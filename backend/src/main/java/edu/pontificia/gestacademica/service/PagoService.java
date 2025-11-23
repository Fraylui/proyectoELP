package edu.pontificia.gestacademica.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.pontificia.gestacademica.dto.AjustePagoDTO;
import edu.pontificia.gestacademica.dto.AjustePagoRequest;
import edu.pontificia.gestacademica.dto.DescuentoDTO;
import edu.pontificia.gestacademica.dto.PagoDTO;
import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PagoService {

    private static final Logger logger = LoggerFactory.getLogger(PagoService.class);

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private AsistenciaRepository asistenciaRepository;

    @Autowired
    private DescuentoRepository descuentoRepository;

    @Autowired
    private AjustePagoRepository ajustePagoRepository;

    @Autowired
    private ConfiguracionSistemaRepository configuracionSistemaRepository;

    @Autowired(required = false)
    private ConfiguracionSistemaService configuracionSistemaService;

    @Autowired
    private PeriodoRepository periodoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Calcula el pago mensual para un docente en un periodo específico.
     * 
     * <p>Este método realiza las siguientes operaciones:</p>
     * <ul>
     *   <li>Valida que el docente exista y esté activo</li>
     *   <li>Valida que el periodo exista y esté activo</li>
     *   <li>Obtiene las asistencias completas del mes</li>
     *   <li>Calcula las horas dictadas basadas en horarios asignados</li>
     *   <li>Aplica descuentos por tardanzas y ausencias según configuración</li>
     *   <li>Calcula bonificaciones por asistencia perfecta</li>
     *   <li>Genera el pago con estado CALCULADO</li>
     * </ul>
     * 
     * <p><strong>Nota:</strong> Las horas se calculan basándose en los horarios asignados,
     * no en las horas reales marcadas. Si un docente no marca entrada/salida,
     * no se le paga por esa sesión.</p>
     * 
     * @param docenteId ID del docente
     * @param periodoId ID del periodo académico
     * @param mes Mes (1-12)
     * @param anio Año
     * @return PagoDTO con todos los detalles del cálculo
     * @throws RuntimeException si el docente o periodo no existen, no están activos,
     *                         o ya existe un pago calculado para ese periodo y mes
     */
    @Transactional
    public PagoDTO calcularPago(Long docenteId, Long periodoId, Integer mes, Integer anio) {
        // Validaciones de entrada
        if (docenteId == null) {
            throw new RuntimeException("El ID del docente es requerido");
        }
        if (periodoId == null) {
            throw new RuntimeException("El ID del periodo es requerido");
        }
        if (mes == null || mes < 1 || mes > 12) {
            throw new RuntimeException("El mes debe estar entre 1 y 12");
        }
        if (anio == null || anio < 2000 || anio > 2100) {
            throw new RuntimeException("El año debe ser válido");
        }

        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado con ID: " + docenteId));

        if (!docente.getActivo()) {
            throw new RuntimeException("El docente no está activo");
        }

        Periodo periodo = periodoRepository.findById(periodoId)
                .orElseThrow(() -> new RuntimeException("Periodo no encontrado con ID: " + periodoId));

        // Verificar si ya existe un pago para este periodo y mes
        Optional<Pago> pagoExistente = pagoRepository.findByDocenteAndPeriodoAndMesAndAnio(
                docente, periodo, mes, anio);

        if (pagoExistente.isPresent()) {
            Pago existente = pagoExistente.get();
            if (existente.getEstado() != Pago.EstadoPago.RECHAZADO) {
                throw new RuntimeException("Ya existe un pago calculado para este periodo (" + 
                    periodo.getCodigo() + ") y mes (" + mes + "/" + anio + ") con estado: " + 
                    existente.getEstado());
            }
        }

        // Validar que el periodo esté activo
        if (periodo.getEstado() != Periodo.EstadoPeriodo.ACTIVO) {
            throw new RuntimeException("Solo se pueden calcular pagos para periodos activos. Periodo actual: " + 
                periodo.getEstado());
        }

        // Obtener tarifa base
        BigDecimal tarifaBase = obtenerTarifaHoraBase();
        if (tarifaBase.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("La tarifa base por hora debe ser mayor a cero. Configuración: " + tarifaBase);
        }

        // Calcular días del mes
        YearMonth yearMonth = YearMonth.of(anio, mes);
        LocalDate fechaInicio = yearMonth.atDay(1);
        LocalDate fechaFin = yearMonth.atEndOfMonth();

        // Validar que la fecha no sea en el futuro
        if (fechaInicio.isAfter(LocalDate.now())) {
            throw new RuntimeException("No se pueden calcular pagos para meses futuros");
        }

        // Obtener asistencias del mes - Solo del periodo especificado
        List<Asistencia> asistencias = asistenciaRepository.findByDocenteAndFechaBetween(
                docente, fechaInicio, fechaFin);

        // Filtrar asistencias que pertenecen a horarios del periodo correcto
        asistencias = asistencias.stream()
                .filter(a -> a.getHorario() != null && 
                            a.getHorario().getPeriodo() != null &&
                            a.getHorario().getPeriodo().getId().equals(periodoId))
                .collect(java.util.stream.Collectors.toList());

        // Calcular horas dictadas
        BigDecimal totalHorasDictadas = BigDecimal.ZERO;
        List<DescuentoDTO> descuentosList = new ArrayList<>();

        for (Asistencia asistencia : asistencias) {
            // IMPORTANTE: Siempre usar HORAS ASIGNADAS del horario, no horas reales marcadas
            long minutosHorario = java.time.Duration.between(
                    asistencia.getHorario().getHoraInicio(),
                    asistencia.getHorario().getHoraFin()
            ).toMinutes();
            BigDecimal horasAsignadas = BigDecimal.valueOf(minutosHorario).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

            // Validar que el docente haya marcado entrada y salida
            // Si NO marcó asistencia (no hay entrada), NO se le paga (0 horas)
            if (asistencia.getHoraEntrada() == null || asistencia.getHoraSalida() == null) {
                // Si no marcó entrada → NO SE LE PAGA (0 horas)
                // Crear descuento por no marcar asistencia
                BigDecimal descuento = horasAsignadas.multiply(tarifaBase);
                DescuentoDTO descuentoDTO = new DescuentoDTO();
                descuentoDTO.setTipoDescuento(Descuento.TipoDescuento.INASISTENCIA.name());
                descuentoDTO.setMonto(descuento);
                descuentoDTO.setPorcentaje(BigDecimal.valueOf(100));
                descuentoDTO.setDescripcion("No marcó asistencia (entrada y/o salida)");
                descuentoDTO.setAsistenciaId(asistencia.getId());
                descuentosList.add(descuentoDTO);
                continue; // No contar horas si no marcó asistencia
            }

            if (asistencia.getEstado() == Asistencia.EstadoAsistencia.PRESENTE ||
                asistencia.getEstado() == Asistencia.EstadoAsistencia.TARDE ||
                asistencia.getEstado() == Asistencia.EstadoAsistencia.JUSTIFICADO) {

                // Calcular horas basadas en HORAS ASIGNADAS del horario
                totalHorasDictadas = totalHorasDictadas.add(horasAsignadas);

                // Calcular descuentos por tardanza (solo si marcó tarde)
                if (asistencia.getEstado() == Asistencia.EstadoAsistencia.TARDE && asistencia.getMinutosRetraso() != null) {
                    BigDecimal descuento = calcularDescuentoPorTardanza(
                            asistencia.getMinutosRetraso(), horasAsignadas, tarifaBase);
                    if (descuento.compareTo(BigDecimal.ZERO) > 0) {
                        DescuentoDTO descuentoDTO = new DescuentoDTO();
                        descuentoDTO.setTipoDescuento(determinarTipoDescuentoTardanza(asistencia.getMinutosRetraso()).name());
                        descuentoDTO.setMonto(descuento);
                        descuentoDTO.setDescripcion("Tardanza de " + asistencia.getMinutosRetraso() + " minutos");
                        descuentoDTO.setAsistenciaId(asistencia.getId());
                        descuentosList.add(descuentoDTO);
                    }
                }
            } else if (asistencia.getEstado() == Asistencia.EstadoAsistencia.AUSENTE) {
                // Descuento por inasistencia (100% - no se le paga nada)
                BigDecimal descuento = horasAsignadas.multiply(tarifaBase);

                DescuentoDTO descuentoDTO = new DescuentoDTO();
                descuentoDTO.setTipoDescuento(Descuento.TipoDescuento.INASISTENCIA.name());
                descuentoDTO.setMonto(descuento);
                descuentoDTO.setPorcentaje(BigDecimal.valueOf(100));
                descuentoDTO.setDescripcion("Ausencia registrada");
                descuentoDTO.setAsistenciaId(asistencia.getId());
                descuentosList.add(descuentoDTO);
            }
        }

        // Calcular pago base
        BigDecimal pagoBase = totalHorasDictadas.multiply(tarifaBase);

        // Sumar descuentos
        BigDecimal totalDescuentos = descuentosList.stream()
                .map(DescuentoDTO::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calcular bonificaciones
        BigDecimal totalBonificaciones = calcularBonificaciones(asistencias, pagoBase);

        // Calcular monto final
        BigDecimal montoFinal = pagoBase.subtract(totalDescuentos).add(totalBonificaciones);

        // Crear pago
        Pago pago;
        if (pagoExistente.isPresent()) {
            pago = pagoExistente.get();
        } else {
            pago = new Pago();
        }

        pago.setDocente(docente);
        pago.setPeriodo(periodo);
        pago.setMes(mes);
        pago.setAnio(anio);
        pago.setTotalHorasDictadas(totalHorasDictadas);
        pago.setPagoBase(pagoBase);
        pago.setTotalDescuentos(totalDescuentos);
        pago.setTotalBonificaciones(totalBonificaciones);
        pago.setMontoFinal(montoFinal);
        pago.setMoneda("SOLES");
        // El pago queda pendiente de revisión por contabilidad
        pago.setEstado(Pago.EstadoPago.PENDIENTE_REVISION);
        pago.setFechaCalculo(LocalDateTime.now());

        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
        pago.setCalculadoPor(usuario);

        // Crear detalle JSON
        try {
            Map<String, Object> detalle = new HashMap<>();
            detalle.put("asistencias", asistencias.size());
            detalle.put("horas", totalHorasDictadas);
            detalle.put("tarifaBase", tarifaBase);
            detalle.put("descuentos", descuentosList);
            detalle.put("bonificaciones", totalBonificaciones);
            pago.setDetalleJson(objectMapper.writeValueAsString(detalle));
        } catch (Exception e) {
            pago.setDetalleJson("{}");
        }

        Pago pagoFinal = pagoRepository.save(pago);

        // Crear registros de descuentos (optimizado: batch save para evitar múltiples inserts)
        if (!descuentosList.isEmpty()) {
            // Pre-cargar asistencias relacionadas para evitar N+1 queries
            List<Long> asistenciaIds = descuentosList.stream()
                    .map(DescuentoDTO::getAsistenciaId)
                    .filter(id -> id != null)
                    .distinct()
                    .collect(Collectors.toList());
            
            final Map<Long, Asistencia> asistenciasMap;
            if (!asistenciaIds.isEmpty()) {
                asistenciasMap = asistenciaRepository.findAllById(asistenciaIds)
                        .stream()
                        .collect(Collectors.toMap(Asistencia::getId, a -> a));
            } else {
                asistenciasMap = new HashMap<>();
            }
            
            // Crear todos los descuentos y guardarlos en batch
            List<Descuento> descuentos = descuentosList.stream()
                    .map(descDTO -> {
                        Descuento descuento = new Descuento();
                        descuento.setPago(pagoFinal);
                        descuento.setTipoDescuento(Descuento.TipoDescuento.valueOf(descDTO.getTipoDescuento()));
                        if (descDTO.getAsistenciaId() != null) {
                            descuento.setAsistencia(asistenciasMap.get(descDTO.getAsistenciaId()));
                        }
                        descuento.setMonto(descDTO.getMonto());
                        descuento.setPorcentaje(descDTO.getPorcentaje() != null ? descDTO.getPorcentaje() : BigDecimal.ZERO);
                        descuento.setDescripcion(descDTO.getDescripcion());
                        descuento.setFecha(LocalDateTime.now());
                        return descuento;
                    })
                    .collect(Collectors.toList());
            
            descuentoRepository.saveAll(descuentos); // Batch save
        }
        
        pago = pagoFinal; // Actualizar referencia para uso posterior

        // Registrar auditoría con detalles del cálculo
        try {
            Map<String, Object> detallesMap = new HashMap<>();
            detallesMap.put("docenteId", docenteId);
            detallesMap.put("docenteNombre", docente.getNombreCompleto());
            detallesMap.put("periodoId", periodoId);
            detallesMap.put("periodoCodigo", periodo.getCodigo());
            detallesMap.put("mes", mes);
            detallesMap.put("anio", anio);
            detallesMap.put("totalHorasDictadas", totalHorasDictadas);
            detallesMap.put("tarifaBase", tarifaBase);
            detallesMap.put("pagoBase", pagoBase);
            detallesMap.put("totalDescuentos", totalDescuentos);
            detallesMap.put("totalBonificaciones", totalBonificaciones);
            detallesMap.put("montoFinal", montoFinal);
            detallesMap.put("numAsistencias", asistencias.size());
            detallesMap.put("numDescuentos", descuentosList.size());
            
            auditoriaService.registrarAccionSimple(
                Auditoria.TipoAccion.CREAR,
                "Pago",
                pago.getId(),
                detallesMap
            );
        } catch (Exception e) {
            // No interrumpir el flujo si falla la auditoría
            logger.error("Error al registrar auditoría de cálculo de pago: {}", e.getMessage(), e);
        }

        return convertirADTO(pago);
    }

    private BigDecimal calcularDescuentoPorTardanza(Integer minutosRetraso, BigDecimal horas, BigDecimal tarifaBase) {
        BigDecimal pagoHora = horas.multiply(tarifaBase);
        BigDecimal porcentaje = BigDecimal.ZERO;

        if (minutosRetraso > 30) {
            porcentaje = obtenerPorcentajeDescuento("DESCUENTO_TARDANZA_MAS_30MIN");
        } else if (minutosRetraso > 15) {
            porcentaje = obtenerPorcentajeDescuento("DESCUENTO_TARDANZA_15_30MIN");
        } else if (minutosRetraso > 5) {
            porcentaje = obtenerPorcentajeDescuento("DESCUENTO_TARDANZA_5_15MIN");
        }

        return pagoHora.multiply(porcentaje).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    private Descuento.TipoDescuento determinarTipoDescuentoTardanza(Integer minutosRetraso) {
        if (minutosRetraso > 30) {
            return Descuento.TipoDescuento.TARDANZA_MAS_30MIN;
        } else if (minutosRetraso > 15) {
            return Descuento.TipoDescuento.TARDANZA_15_30MIN;
        } else {
            return Descuento.TipoDescuento.TARDANZA_5_15MIN;
        }
    }

    private BigDecimal calcularBonificaciones(List<Asistencia> asistencias, BigDecimal pagoBase) {
        BigDecimal bonificaciones = BigDecimal.ZERO;

        // Bonificación por puntualidad perfecta (0% de tardanzas)
        long totalAsistencias = asistencias.stream()
                .filter(a -> a.getEstado() != Asistencia.EstadoAsistencia.AUSENTE)
                .count();
        long tardanzas = asistencias.stream()
                .filter(a -> a.getEstado() == Asistencia.EstadoAsistencia.TARDE)
                .count();

        if (totalAsistencias > 0 && tardanzas == 0) {
            BigDecimal porcentajeBonif = obtenerPorcentajeBonificacion("BONIFICACION_PUNTUALIDAD_PERFECTA");
            bonificaciones = bonificaciones.add(pagoBase.multiply(porcentajeBonif).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        }

        // Bonificación por asistencia completa (100% de clases dictadas)
        long ausencias = asistencias.stream()
                .filter(a -> a.getEstado() == Asistencia.EstadoAsistencia.AUSENTE)
                .count();

        if (ausencias == 0 && totalAsistencias > 0) {
            BigDecimal porcentajeBonif = obtenerPorcentajeBonificacion("BONIFICACION_ASISTENCIA_COMPLETA");
            bonificaciones = bonificaciones.add(pagoBase.multiply(porcentajeBonif).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        }

        return bonificaciones;
    }

    private BigDecimal obtenerTarifaHoraBase() {
        // Usar servicio con caché si está disponible, sino usar repositorio directamente
        if (configuracionSistemaService != null) {
            return configuracionSistemaService.obtenerValorBigDecimal("TARIFA_HORA_BASE", new BigDecimal("50.00"));
        }
        return configuracionSistemaRepository
                .findByClave("TARIFA_HORA_BASE")
                .map(config -> new BigDecimal(config.getValor()))
                .orElse(new BigDecimal("50.00"));
    }

    private BigDecimal obtenerPorcentajeDescuento(String clave) {
        // Usar servicio con caché si está disponible, sino usar repositorio directamente
        if (configuracionSistemaService != null) {
            return configuracionSistemaService.obtenerValorBigDecimal(clave, BigDecimal.ZERO);
        }
        return configuracionSistemaRepository
                .findByClave(clave)
                .map(config -> new BigDecimal(config.getValor()))
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal obtenerPorcentajeBonificacion(String clave) {
        // Usar servicio con caché si está disponible, sino usar repositorio directamente
        if (configuracionSistemaService != null) {
            return configuracionSistemaService.obtenerValorBigDecimal(clave, BigDecimal.ZERO);
        }
        return configuracionSistemaRepository
                .findByClave(clave)
                .map(config -> new BigDecimal(config.getValor()))
                .orElse(BigDecimal.ZERO);
    }

    /**
     * Aprueba un pago calculado, cambiando su estado a APROBADO.
     * 
     * <p>Solo se pueden aprobar pagos con estado CALCULADO.
     * No se pueden aprobar pagos ya PAGADOS o RECHAZADOS.</p>
     * 
     * @param pagoId ID del pago a aprobar
     * @return PagoDTO actualizado
     * @throws RuntimeException si el pago no existe, ya está aprobado, pagado o rechazado
     */
    @Transactional
    public PagoDTO aprobarPago(Long pagoId) {
        if (pagoId == null) {
            throw new RuntimeException("El ID del pago es requerido");
        }

        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + pagoId));

        // Validar que el pago esté en estado pendiente
        if (pago.getEstado() != Pago.EstadoPago.PENDIENTE_REVISION) {
            throw new RuntimeException("Solo se pueden aprobar pagos en estado PENDIENTE_REVISION. Estado actual: " + 
                pago.getEstado());
        }

        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        // Guardar estado anterior para auditoría
        Pago.EstadoPago estadoAnterior = pago.getEstado();

        pago.setEstado(Pago.EstadoPago.APROBADO);
        pago.setAprobadoPor(usuario);
        pago.setFechaAprobacion(LocalDateTime.now());
        pago = pagoRepository.save(pago);

        // Registrar auditoría con cambios
        try {
            Map<String, Object> antes = new HashMap<>();
            antes.put("estado", estadoAnterior.name());
            
            Map<String, Object> despues = new HashMap<>();
            despues.put("estado", Pago.EstadoPago.APROBADO.name());
            despues.put("aprobadoPor", usuario != null ? usuario.getEmail() : "Desconocido");
            despues.put("fechaAprobacion", pago.getFechaAprobacion().toString());
            despues.put("montoFinal", pago.getMontoFinal());
            
            auditoriaService.registrarAccionConCambios(
                Auditoria.TipoAccion.APROBAR_PAGO,
                "Pago",
                pagoId,
                antes,
                despues
            );
        } catch (Exception e) {
            logger.error("Error al registrar auditoría de aprobación: {}", e.getMessage(), e);
        }

        return convertirADTO(pago);
    }

    @Transactional
    public PagoDTO rechazarPago(Long pagoId, String motivo) {
        if (pagoId == null) {
            throw new RuntimeException("El ID del pago es requerido");
        }

        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + pagoId));

        // Validar que el pago esté en estado pendiente
        if (pago.getEstado() != Pago.EstadoPago.PENDIENTE_REVISION) {
            throw new RuntimeException("Solo se pueden rechazar pagos en estado PENDIENTE_REVISION. Estado actual: " + 
                pago.getEstado());
        }

        if (motivo == null || motivo.trim().isEmpty()) {
            throw new RuntimeException("El motivo del rechazo es requerido");
        }

        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        // Guardar estado anterior para auditoría
        Pago.EstadoPago estadoAnterior = pago.getEstado();
        BigDecimal montoAnterior = pago.getMontoFinal();

        pago.setEstado(Pago.EstadoPago.RECHAZADO);
        pago = pagoRepository.save(pago);

        // Registrar auditoría con cambios
        try {
            Map<String, Object> antes = new HashMap<>();
            antes.put("estado", estadoAnterior.name());
            antes.put("montoFinal", montoAnterior);
            
            Map<String, Object> despues = new HashMap<>();
            despues.put("estado", Pago.EstadoPago.RECHAZADO.name());
            despues.put("motivo", motivo);
            
            auditoriaService.registrarAccionConCambios(
                Auditoria.TipoAccion.RECHAZAR_PAGO,
                "Pago",
                pagoId,
                antes,
                despues
            );
        } catch (Exception e) {
            logger.error("Error al registrar auditoría de rechazo: {}", e.getMessage(), e);
        }

        return convertirADTO(pago);
    }

    @Transactional
    public PagoDTO marcarComoPagado(Long pagoId, String referenciaBancaria) {
        if (pagoId == null) {
            throw new RuntimeException("El ID del pago es requerido");
        }

        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + pagoId));

        if (pago.getEstado() != Pago.EstadoPago.APROBADO) {
            throw new RuntimeException("Solo se pueden marcar como pagados los pagos aprobados. Estado actual: " + 
                pago.getEstado());
        }

        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        // Guardar estado anterior para auditoría
        Pago.EstadoPago estadoAnterior = pago.getEstado();
        LocalDate fechaPagoAnterior = pago.getFechaPago();

        pago.setEstado(Pago.EstadoPago.PAGADO);
        pago.setFechaPago(LocalDate.now());
        if (referenciaBancaria != null && !referenciaBancaria.isEmpty()) {
            pago.setReferenciaBancaria(referenciaBancaria);
        }
        pago = pagoRepository.save(pago);

        // Registrar auditoría con cambios
        try {
            Map<String, Object> antes = new HashMap<>();
            antes.put("estado", estadoAnterior.name());
            antes.put("fechaPago", fechaPagoAnterior != null ? fechaPagoAnterior.toString() : null);
            
            Map<String, Object> despues = new HashMap<>();
            despues.put("estado", Pago.EstadoPago.PAGADO.name());
            despues.put("fechaPago", pago.getFechaPago().toString());
            despues.put("referenciaBancaria", referenciaBancaria);
            despues.put("montoFinal", pago.getMontoFinal());
            
            auditoriaService.registrarAccionConCambios(
                Auditoria.TipoAccion.MARCAR_PAGADO,
                "Pago",
                pagoId,
                antes,
                despues
            );
        } catch (Exception e) {
            logger.error("Error al registrar auditoría de pago marcado: {}", e.getMessage(), e);
        }

        return convertirADTO(pago);
    }

    @Transactional
    public PagoDTO aplicarAjuste(Long pagoId, AjustePagoRequest request) {
        if (pagoId == null) {
            throw new RuntimeException("El ID del pago es requerido");
        }

        if (request == null) {
            throw new RuntimeException("La solicitud de ajuste es requerida");
        }

        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + pagoId));

        // Validar que el pago esté en un estado válido para ajustar
        if (pago.getEstado() == Pago.EstadoPago.PAGADO) {
            throw new RuntimeException("No se pueden aplicar ajustes a pagos ya marcados como pagados");
        }

        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);

        // Validar tipo de ajuste
        if (request.getTipoAjuste() == null || request.getTipoAjuste().trim().isEmpty()) {
            throw new RuntimeException("El tipo de ajuste es requerido (AUMENTO, DESCUENTO, CORRECCION)");
        }

        if (!request.getTipoAjuste().matches("AUMENTO|DESCUENTO|CORRECCION")) {
            throw new RuntimeException("El tipo de ajuste debe ser AUMENTO, DESCUENTO o CORRECCION");
        }

        if (request.getMonto() == null || request.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("El monto del ajuste debe ser mayor a cero");
        }

        if (request.getMotivo() == null || request.getMotivo().trim().isEmpty()) {
            throw new RuntimeException("El motivo del ajuste es requerido");
        }

        // Guardar valores anteriores para auditoría
        BigDecimal montoAnterior = pago.getMontoFinal();
        Pago.EstadoPago estadoAnterior = pago.getEstado();

        // Recalcular monto final
        BigDecimal nuevoMontoFinal = pago.getMontoFinal();
        if ("AUMENTO".equals(request.getTipoAjuste())) {
            nuevoMontoFinal = nuevoMontoFinal.add(request.getMonto());
        } else if ("DESCUENTO".equals(request.getTipoAjuste())) {
            nuevoMontoFinal = nuevoMontoFinal.subtract(request.getMonto());
            // Validar que no quede negativo
            if (nuevoMontoFinal.compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("El descuento no puede hacer que el monto final sea negativo. " +
                    "Monto actual: " + montoAnterior + ", Descuento solicitado: " + request.getMonto());
            }
        } else if ("CORRECCION".equals(request.getTipoAjuste())) {
            // En corrección, el monto es el nuevo valor absoluto
            nuevoMontoFinal = pago.getPagoBase().subtract(pago.getTotalDescuentos())
                    .add(pago.getTotalBonificaciones()).add(request.getMonto());
            if (nuevoMontoFinal.compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("El monto final no puede ser negativo");
            }
        }

        // Crear ajuste
        AjustePago ajuste = new AjustePago();
        ajuste.setPago(pago);
        ajuste.setTipoAjuste(AjustePago.TipoAjuste.valueOf(request.getTipoAjuste()));
        ajuste.setMonto(request.getMonto());
        ajuste.setMotivo(request.getMotivo());
        ajuste.setEvidenciaUrl(request.getEvidenciaUrl());
        ajuste.setRealizadoPor(usuario);
        ajuste.setFechaAjuste(LocalDateTime.now());
        ajustePagoRepository.save(ajuste);

        pago.setMontoFinal(nuevoMontoFinal);
        pago.setEstado(Pago.EstadoPago.PENDIENTE_REVISION);
        pago = pagoRepository.save(pago);

        // Registrar auditoría con cambios detallados
        try {
            Map<String, Object> antes = new HashMap<>();
            antes.put("estado", estadoAnterior.name());
            antes.put("montoFinal", montoAnterior);
            
            Map<String, Object> despues = new HashMap<>();
            despues.put("estado", Pago.EstadoPago.PENDIENTE_REVISION.name());
            despues.put("montoFinal", nuevoMontoFinal);
            despues.put("tipoAjuste", request.getTipoAjuste());
            despues.put("montoAjuste", request.getMonto());
            despues.put("motivo", request.getMotivo());
            despues.put("aplicadoPor", usuario != null ? usuario.getEmail() : "Desconocido");
            
            auditoriaService.registrarAccionConCambios(
                Auditoria.TipoAccion.AJUSTE_PAGO,
                "Pago",
                pagoId,
                antes,
                despues
            );
        } catch (Exception e) {
            logger.error("Error al registrar auditoría de ajuste: {}", e.getMessage(), e);
        }

        return convertirADTO(pago);
    }

    public List<PagoDTO> obtenerPagosDocente(Long docenteId, Long periodoId) {
        // Optimizado: Usar método con filtros en BD en lugar de cargar todos los pagos
        List<Pago> pagos = pagoRepository.findWithFilters(periodoId, docenteId, null, null, null);
        
        return pagos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public PagoDTO obtenerPagoPorId(Long pagoId) {
        // Optimizado: Usar método con @EntityGraph para evitar N+1 queries
        Pago pago = pagoRepository.findByIdWithRelations(pagoId)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado"));
        return convertirADTO(pago);
    }

    private PagoDTO convertirADTO(Pago pago) {
        PagoDTO dto = new PagoDTO();
        dto.setId(pago.getId());
        dto.setDocenteId(pago.getDocente().getId());
        dto.setDocenteNombre(pago.getDocente().getNombreCompleto());
        dto.setPeriodoId(pago.getPeriodo().getId());
        dto.setPeriodoCodigo(pago.getPeriodo().getCodigo());
        dto.setMes(pago.getMes());
        dto.setAnio(pago.getAnio());
        dto.setTotalHorasDictadas(pago.getTotalHorasDictadas());
        dto.setPagoBase(pago.getPagoBase());
        dto.setTotalDescuentos(pago.getTotalDescuentos());
        dto.setTotalBonificaciones(pago.getTotalBonificaciones());
        dto.setMontoFinal(pago.getMontoFinal());
        dto.setMoneda(pago.getMoneda());
        dto.setEstado(pago.getEstado().name());
        dto.setFechaCalculo(pago.getFechaCalculo().toLocalDate());
        dto.setFechaPago(pago.getFechaPago());
        dto.setReferenciaBancaria(pago.getReferenciaBancaria());
        dto.setDetalleJson(pago.getDetalleJson());
        
        // Agregar campos personalizados si existen
        if (pago.getFechaInicioPersonalizada() != null) {
            // Si tiene fecha personalizada, incluirla en el detalle JSON o como campos adicionales
            try {
                Map<String, Object> detalleMap = objectMapper.readValue(
                    pago.getDetalleJson() != null ? pago.getDetalleJson() : "{}",
                    new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {}
                );
                detalleMap.put("fechaInicioPersonalizada", pago.getFechaInicioPersonalizada().toString());
                detalleMap.put("fechaFinPersonalizada", pago.getFechaFinPersonalizada() != null ? 
                    pago.getFechaFinPersonalizada().toString() : null);
                detalleMap.put("descripcionPersonalizada", pago.getDescripcionPersonalizada());
                dto.setDetalleJson(objectMapper.writeValueAsString(detalleMap));
            } catch (Exception e) {
                // Si falla, continuar sin actualizar
            }
        }

        // Descuentos
        List<DescuentoDTO> descuentosDTO = pago.getDescuentos().stream()
                .map(this::convertirDescuentoADTO)
                .collect(Collectors.toList());
        dto.setDescuentos(descuentosDTO);

        // Ajustes
        List<AjustePagoDTO> ajustesDTO = pago.getAjustes().stream()
                .map(this::convertirAjusteADTO)
                .collect(Collectors.toList());
        dto.setAjustes(ajustesDTO);

        return dto;
    }

    private DescuentoDTO convertirDescuentoADTO(Descuento descuento) {
        DescuentoDTO dto = new DescuentoDTO();
        dto.setId(descuento.getId());
        dto.setPagoId(descuento.getPago().getId());
        dto.setTipoDescuento(descuento.getTipoDescuento().name());
        if (descuento.getAsistencia() != null) {
            dto.setAsistenciaId(descuento.getAsistencia().getId());
        }
        dto.setMonto(descuento.getMonto());
        dto.setPorcentaje(descuento.getPorcentaje());
        dto.setDescripcion(descuento.getDescripcion());
        dto.setFecha(descuento.getFecha());
        return dto;
    }

    private AjustePagoDTO convertirAjusteADTO(AjustePago ajuste) {
        AjustePagoDTO dto = new AjustePagoDTO();
        dto.setId(ajuste.getId());
        dto.setPagoId(ajuste.getPago().getId());
        dto.setTipoAjuste(ajuste.getTipoAjuste().name());
        dto.setMonto(ajuste.getMonto());
        dto.setMotivo(ajuste.getMotivo());
        dto.setEvidenciaUrl(ajuste.getEvidenciaUrl());
        if (ajuste.getRealizadoPor() != null) {
            dto.setRealizadoPor(ajuste.getRealizadoPor().getEmail());
        }
        dto.setFechaAjuste(ajuste.getFechaAjuste());
        if (ajuste.getAprobadoPor() != null) {
            dto.setAprobadoPor(ajuste.getAprobadoPor().getEmail());
        }
        return dto;
    }

    public List<PagoDTO> obtenerPagosConFiltros(Long periodoId, Integer mes, Integer anio, String estado) {
        // Optimizado: Filtrar en la base de datos en lugar de cargar todo en memoria
        Pago.EstadoPago estadoEnum = null;
        if (estado != null && !estado.isEmpty()) {
            try {
                estadoEnum = Pago.EstadoPago.valueOf(estado);
            } catch (IllegalArgumentException e) {
                // Si el estado no es válido, continuar sin filtrar por estado
            }
        }
        
        List<Pago> pagos = pagoRepository.findWithFilters(periodoId, null, estadoEnum, mes, anio);
        
        return pagos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    public List<PagoDTO> obtenerPagosConFiltrosCompletos(Long periodoId, Long docenteId, Integer mes, Integer anio, String estado) {
        // Método optimizado que incluye todos los filtros incluyendo docenteId
        Pago.EstadoPago estadoEnum = null;
        if (estado != null && !estado.isEmpty()) {
            try {
                estadoEnum = Pago.EstadoPago.valueOf(estado);
            } catch (IllegalArgumentException e) {
                // Si el estado no es válido, continuar sin filtrar por estado
            }
        }
        
        List<Pago> pagos = pagoRepository.findWithFilters(periodoId, docenteId, estadoEnum, mes, anio);
        
        return pagos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<PagoDTO> obtenerPagosPendientes() {
        List<Pago> pagos = pagoRepository.findByEstado(Pago.EstadoPago.PENDIENTE_REVISION);
        return pagos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public Map<String, Object> obtenerEstadisticasPagos(Long periodoId) {
        // Optimizado: Usar agregaciones SQL en lugar de cargar todos los pagos en memoria
        Object[] resultados = pagoRepository.obtenerEstadisticas(periodoId);
        
        Map<String, Object> estadisticas = new HashMap<>();
        
        // El resultado de la query es un Object[] con los valores en orden:
        // [total, pendientes, aprobados, pagados, rechazados, totalMonto, totalDescuentos, totalBonificaciones]
        if (resultados != null && resultados.length >= 8) {
            estadisticas.put("totalPagosCount", ((Number) resultados[0]).longValue());
            estadisticas.put("pendientes", ((Number) resultados[1]).longValue());
            estadisticas.put("aprobados", ((Number) resultados[2]).longValue());
            estadisticas.put("pagados", ((Number) resultados[3]).longValue());
            estadisticas.put("rechazados", ((Number) resultados[4]).longValue());
            estadisticas.put("totalPagos", resultados[5] != null ? (BigDecimal) resultados[5] : BigDecimal.ZERO);
            estadisticas.put("totalDescuentos", resultados[6] != null ? (BigDecimal) resultados[6] : BigDecimal.ZERO);
            estadisticas.put("totalBonificaciones", resultados[7] != null ? (BigDecimal) resultados[7] : BigDecimal.ZERO);
        } else {
            // Si no hay resultados, devolver valores por defecto
            estadisticas.put("totalPagosCount", 0L);
            estadisticas.put("pendientes", 0L);
            estadisticas.put("aprobados", 0L);
            estadisticas.put("pagados", 0L);
            estadisticas.put("rechazados", 0L);
            estadisticas.put("totalPagos", BigDecimal.ZERO);
            estadisticas.put("totalDescuentos", BigDecimal.ZERO);
            estadisticas.put("totalBonificaciones", BigDecimal.ZERO);
        }

        return estadisticas;
    }

    public List<DescuentoDTO> obtenerDescuentosConEstadisticas(Long periodoId) {
        // Optimizado: Usar método con filtros en BD en lugar de cargar todos los pagos
        List<Pago> pagos = pagoRepository.findWithFilters(periodoId, null, null, null, null);

        return pagos.stream()
                .flatMap(p -> p.getDescuentos().stream())
                .map(this::convertirDescuentoADTO)
                .collect(Collectors.toList());
    }

    public List<AjustePagoDTO> obtenerHistorialAjustes() {
        List<AjustePago> ajustes = ajustePagoRepository.findAll();
        return ajustes.stream()
                .map(this::convertirAjusteADTO)
                .sorted((a1, a2) -> a2.getFechaAjuste().compareTo(a1.getFechaAjuste()))
                .collect(Collectors.toList());
    }

    /**
     * Calcula un pago por rango de fechas personalizado (permite días específicos o rango completo)
     * Este método es más flexible que calcularPago() y permite a contabilidad seleccionar cualquier rango
     */
    @Transactional
    public PagoDTO calcularPagoPorRango(Long docenteId, Long periodoId, LocalDate fechaInicio, 
                                       LocalDate fechaFin, List<LocalDate> diasEspecificos, String descripcion) {
        // Validaciones de entrada
        if (docenteId == null) {
            throw new RuntimeException("El ID del docente es requerido");
        }
        if (periodoId == null) {
            throw new RuntimeException("El ID del periodo es requerido");
        }
        if (fechaInicio == null || fechaFin == null) {
            throw new RuntimeException("Las fechas de inicio y fin son requeridas");
        }
        if (fechaInicio.isAfter(fechaFin)) {
            throw new RuntimeException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }
        if (fechaFin.isAfter(LocalDate.now())) {
            throw new RuntimeException("No se pueden calcular pagos para fechas futuras");
        }

        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado con ID: " + docenteId));

        if (!docente.getActivo()) {
            throw new RuntimeException("El docente no está activo");
        }

        Periodo periodo = periodoRepository.findById(periodoId)
                .orElseThrow(() -> new RuntimeException("Periodo no encontrado con ID: " + periodoId));

        // Validar que el periodo esté activo o cerrado
        if (periodo.getEstado() != Periodo.EstadoPeriodo.ACTIVO && 
            periodo.getEstado() != Periodo.EstadoPeriodo.CERRADO) {
            throw new RuntimeException("Solo se pueden calcular pagos para periodos activos o cerrados");
        }

        // Obtener tarifa base
        BigDecimal tarifaBase = obtenerTarifaHoraBase();
        if (tarifaBase.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("La tarifa base por hora debe ser mayor a cero. Configuración: " + tarifaBase);
        }

        // Validar días específicos si se proporcionan
        if (diasEspecificos != null && !diasEspecificos.isEmpty()) {
            // Validar que los días específicos estén dentro del rango
            for (LocalDate fecha : diasEspecificos) {
                if (fecha.isBefore(fechaInicio) || fecha.isAfter(fechaFin)) {
                    throw new RuntimeException("Los días específicos deben estar dentro del rango de fechas");
                }
            }
        }

        // Obtener asistencias del rango
        List<Asistencia> asistencias = asistenciaRepository.findByDocenteAndFechaBetween(
                docente, fechaInicio, fechaFin);

        // Filtrar asistencias por periodo y por fechas específicas si aplica
        asistencias = asistencias.stream()
                .filter(a -> a.getHorario() != null && 
                            a.getHorario().getPeriodo() != null &&
                            a.getHorario().getPeriodo().getId().equals(periodoId) &&
                            (diasEspecificos == null || diasEspecificos.isEmpty() || 
                             diasEspecificos.contains(a.getFecha())))
                .collect(Collectors.toList());

        // Calcular horas dictadas
        BigDecimal totalHorasDictadas = BigDecimal.ZERO;
        List<DescuentoDTO> descuentosList = new ArrayList<>();

        for (Asistencia asistencia : asistencias) {
            // IMPORTANTE: Siempre usar HORAS ASIGNADAS del horario, no horas reales marcadas
            long minutosHorario = java.time.Duration.between(
                    asistencia.getHorario().getHoraInicio(),
                    asistencia.getHorario().getHoraFin()
            ).toMinutes();
            BigDecimal horasAsignadas = BigDecimal.valueOf(minutosHorario).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

            // Validar que el docente haya marcado entrada y salida
            // Si NO marcó asistencia (no hay entrada), NO se le paga (0 horas)
            if (asistencia.getHoraEntrada() == null || asistencia.getHoraSalida() == null) {
                // Si no marcó entrada o salida → NO SE LE PAGA (0 horas para esa clase)
                // Crear descuento por no marcar asistencia completa
                BigDecimal descuento = horasAsignadas.multiply(tarifaBase);
                DescuentoDTO descuentoDTO = new DescuentoDTO();
                descuentoDTO.setTipoDescuento(Descuento.TipoDescuento.INASISTENCIA.name());
                descuentoDTO.setMonto(descuento);
                descuentoDTO.setPorcentaje(BigDecimal.valueOf(100));
                descuentoDTO.setDescripcion("No marcó asistencia completa (falta entrada o salida)");
                descuentoDTO.setAsistenciaId(asistencia.getId());
                descuentosList.add(descuentoDTO);
                continue; // No contar horas si no marcó asistencia completa
            }

            if (asistencia.getEstado() == Asistencia.EstadoAsistencia.PRESENTE ||
                asistencia.getEstado() == Asistencia.EstadoAsistencia.TARDE ||
                asistencia.getEstado() == Asistencia.EstadoAsistencia.JUSTIFICADO) {

                // Calcular horas basadas en HORAS ASIGNADAS del horario (no horas reales)
                totalHorasDictadas = totalHorasDictadas.add(horasAsignadas);

                // Calcular descuentos por tardanza (solo si marcó tarde)
                if (asistencia.getEstado() == Asistencia.EstadoAsistencia.TARDE && asistencia.getMinutosRetraso() != null) {
                    BigDecimal descuento = calcularDescuentoPorTardanza(
                            asistencia.getMinutosRetraso(), horasAsignadas, tarifaBase);
                    if (descuento.compareTo(BigDecimal.ZERO) > 0) {
                        DescuentoDTO descuentoDTO = new DescuentoDTO();
                        descuentoDTO.setTipoDescuento(determinarTipoDescuentoTardanza(asistencia.getMinutosRetraso()).name());
                        descuentoDTO.setMonto(descuento);
                        descuentoDTO.setDescripcion("Tardanza de " + asistencia.getMinutosRetraso() + " minutos");
                        descuentoDTO.setAsistenciaId(asistencia.getId());
                        descuentosList.add(descuentoDTO);
                    }
                }
            } else if (asistencia.getEstado() == Asistencia.EstadoAsistencia.AUSENTE) {
                // Descuento por inasistencia (100% - no se le paga nada)
                BigDecimal descuento = horasAsignadas.multiply(tarifaBase);

                DescuentoDTO descuentoDTO = new DescuentoDTO();
                descuentoDTO.setTipoDescuento(Descuento.TipoDescuento.INASISTENCIA.name());
                descuentoDTO.setMonto(descuento);
                descuentoDTO.setPorcentaje(BigDecimal.valueOf(100));
                descuentoDTO.setDescripcion("Ausencia registrada");
                descuentoDTO.setAsistenciaId(asistencia.getId());
                descuentosList.add(descuentoDTO);
            }
        }

        // Calcular pago base
        BigDecimal pagoBase = totalHorasDictadas.multiply(tarifaBase);

        // Sumar descuentos
        BigDecimal totalDescuentos = descuentosList.stream()
                .map(DescuentoDTO::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calcular bonificaciones
        BigDecimal totalBonificaciones = calcularBonificaciones(asistencias, pagoBase);

        // Calcular monto final
        BigDecimal montoFinal = pagoBase.subtract(totalDescuentos).add(totalBonificaciones);

        // Crear nuevo pago (no reutilizar existentes para pagos personalizados)
        Pago pago = new Pago();

        // Determinar mes y año basado en la fecha de inicio
        pago.setDocente(docente);
        pago.setPeriodo(periodo);
        pago.setMes(fechaInicio.getMonthValue());
        pago.setAnio(fechaInicio.getYear());
        
        // Guardar fechas personalizadas
        pago.setFechaInicioPersonalizada(fechaInicio);
        pago.setFechaFinPersonalizada(fechaFin);
        pago.setDescripcionPersonalizada(descripcion);
        
        pago.setTotalHorasDictadas(totalHorasDictadas);
        pago.setPagoBase(pagoBase);
        pago.setTotalDescuentos(totalDescuentos);
        pago.setTotalBonificaciones(totalBonificaciones);
        pago.setMontoFinal(montoFinal);
        pago.setMoneda("SOLES");
        pago.setEstado(Pago.EstadoPago.PENDIENTE_REVISION);
        pago.setFechaCalculo(LocalDateTime.now());

        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Usuario usuario = usuarioRepository.findById(userPrincipal.getId()).orElse(null);
        pago.setCalculadoPor(usuario);

        // Crear detalle JSON
        try {
            Map<String, Object> detalle = new HashMap<>();
            detalle.put("tipo", "PAGO_PERSONALIZADO");
            detalle.put("fechaInicio", fechaInicio.toString());
            detalle.put("fechaFin", fechaFin.toString());
            detalle.put("diasEspecificos", diasEspecificos != null ? diasEspecificos.stream().map(LocalDate::toString).collect(Collectors.toList()) : null);
            detalle.put("descripcion", descripcion);
            detalle.put("asistencias", asistencias.size());
            detalle.put("horas", totalHorasDictadas);
            detalle.put("tarifaBase", tarifaBase);
            detalle.put("descuentos", descuentosList);
            detalle.put("bonificaciones", totalBonificaciones);
            pago.setDetalleJson(objectMapper.writeValueAsString(detalle));
        } catch (Exception e) {
            pago.setDetalleJson("{}");
        }

        pago = pagoRepository.save(pago);

        // Crear registros de descuentos
        for (DescuentoDTO descDTO : descuentosList) {
            Descuento descuento = new Descuento();
            descuento.setPago(pago);
            descuento.setTipoDescuento(Descuento.TipoDescuento.valueOf(descDTO.getTipoDescuento()));
            if (descDTO.getAsistenciaId() != null) {
                Asistencia asist = asistenciaRepository.findById(descDTO.getAsistenciaId()).orElse(null);
                descuento.setAsistencia(asist);
            }
            descuento.setMonto(descDTO.getMonto());
            descuento.setPorcentaje(descDTO.getPorcentaje() != null ? descDTO.getPorcentaje() : BigDecimal.ZERO);
            descuento.setDescripcion(descDTO.getDescripcion());
            descuento.setFecha(LocalDateTime.now());
            descuentoRepository.save(descuento);
        }

        // Registrar auditoría
        try {
            Map<String, Object> detallesMap = new HashMap<>();
            detallesMap.put("docenteId", docenteId);
            detallesMap.put("docenteNombre", docente.getNombreCompleto());
            detallesMap.put("periodoId", periodoId);
            detallesMap.put("periodoCodigo", periodo.getCodigo());
            detallesMap.put("fechaInicio", fechaInicio.toString());
            detallesMap.put("fechaFin", fechaFin.toString());
            detallesMap.put("diasEspecificos", diasEspecificos != null ? diasEspecificos.size() : 0);
            detallesMap.put("descripcion", descripcion);
            detallesMap.put("totalHorasDictadas", totalHorasDictadas);
            detallesMap.put("tarifaBase", tarifaBase);
            detallesMap.put("pagoBase", pagoBase);
            detallesMap.put("totalDescuentos", totalDescuentos);
            detallesMap.put("totalBonificaciones", totalBonificaciones);
            detallesMap.put("montoFinal", montoFinal);
            detallesMap.put("numAsistencias", asistencias.size());
            detallesMap.put("numDescuentos", descuentosList.size());
            
            auditoriaService.registrarAccionSimple(
                Auditoria.TipoAccion.CREAR,
                "Pago",
                pago.getId(),
                detallesMap
            );
        } catch (Exception e) {
            logger.error("Error al registrar auditoría de cálculo de pago: {}", e.getMessage(), e);
        }

        return convertirADTO(pago);
    }
}

