package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.dto.HorasTrabajadasDTO;
import edu.pontificia.gestacademica.model.Asistencia;
import edu.pontificia.gestacademica.model.Docente;
import edu.pontificia.gestacademica.repository.AsistenciaRepository;
import edu.pontificia.gestacademica.repository.DocenteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Servicio para calcular horas trabajadas por los docentes
 */
@Service
public class HorasTrabajadasService {

    @Autowired
    private AsistenciaRepository asistenciaRepository;

    @Autowired
    private DocenteRepository docenteRepository;

    /**
     * Calcula las horas trabajadas de un docente en un rango de fechas
     */
    @Transactional(readOnly = true)
    public BigDecimal calcularHorasTrabajadas(Long docenteId, LocalDate fechaInicio, LocalDate fechaFin) {
        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

        // Obtener asistencias completas (con entrada y salida) en el rango
        List<Asistencia> asistencias = asistenciaRepository
                .findAsistenciasCompletasByDocenteAndFechaBetween(docente, fechaInicio, fechaFin);

        BigDecimal totalHoras = BigDecimal.ZERO;

        for (Asistencia asistencia : asistencias) {
            if (asistencia.getHoraEntrada() != null && asistencia.getHoraSalida() != null) {
                // Calcular horas reales trabajadas (desde entrada hasta salida)
                long minutos = ChronoUnit.MINUTES.between(
                        asistencia.getHoraEntrada(),
                        asistencia.getHoraSalida()
                );

                // Solo contar si tiene al menos 1 minuto
                if (minutos > 0) {
                    BigDecimal horas = BigDecimal.valueOf(minutos)
                            .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
                    totalHoras = totalHoras.add(horas);
                }
            } else if (asistencia.getEstado() == Asistencia.EstadoAsistencia.PRESENTE ||
                      asistencia.getEstado() == Asistencia.EstadoAsistencia.TARDE ||
                      asistencia.getEstado() == Asistencia.EstadoAsistencia.JUSTIFICADO) {
                // Si no tiene salida pero está presente, usar horario programado
                long minutos = ChronoUnit.MINUTES.between(
                        asistencia.getHorario().getHoraInicio(),
                        asistencia.getHorario().getHoraFin()
                );
                BigDecimal horas = BigDecimal.valueOf(minutos)
                        .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
                totalHoras = totalHoras.add(horas);
            }
        }

        return totalHoras.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula las horas trabajadas por día
     */
    @Transactional(readOnly = true)
    public Map<LocalDate, BigDecimal> calcularHorasPorDia(Long docenteId, LocalDate fechaInicio, LocalDate fechaFin) {
        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

        List<Asistencia> asistencias = asistenciaRepository
                .findAsistenciasCompletasByDocenteAndFechaBetween(docente, fechaInicio, fechaFin);

        return asistencias.stream()
                .filter(a -> a.getHoraEntrada() != null && a.getHoraSalida() != null)
                .collect(Collectors.groupingBy(
                        Asistencia::getFecha,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                a -> {
                                    long minutos = ChronoUnit.MINUTES.between(
                                            a.getHoraEntrada(),
                                            a.getHoraSalida()
                                    );
                                    return minutos > 0
                                            ? BigDecimal.valueOf(minutos)
                                                    .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP)
                                            : BigDecimal.ZERO;
                                },
                                BigDecimal::add
                        )
                ));
    }

    /**
     * Calcula las horas trabajadas por semana
     */
    @Transactional(readOnly = true)
    public Map<Integer, BigDecimal> calcularHorasPorSemana(Long docenteId, LocalDate fechaInicio, LocalDate fechaFin) {
        Map<LocalDate, BigDecimal> horasPorDia = calcularHorasPorDia(docenteId, fechaInicio, fechaFin);

        return horasPorDia.entrySet().stream()
                .collect(Collectors.groupingBy(
                        entry -> entry.getKey().get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear()),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Map.Entry::getValue,
                                BigDecimal::add
                        )
                ));
    }

    /**
     * Calcula las horas trabajadas por mes
     */
    @Transactional(readOnly = true)
    public Map<Integer, BigDecimal> calcularHorasPorMes(Long docenteId, LocalDate fechaInicio, LocalDate fechaFin) {
        Map<LocalDate, BigDecimal> horasPorDia = calcularHorasPorDia(docenteId, fechaInicio, fechaFin);

        return horasPorDia.entrySet().stream()
                .collect(Collectors.groupingBy(
                        entry -> entry.getKey().getMonthValue(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Map.Entry::getValue,
                                BigDecimal::add
                        )
                ));
    }

    /**
     * Obtiene resumen de horas trabajadas con detalles como DTO
     */
    @Transactional(readOnly = true)
    public HorasTrabajadasDTO calcularHorasTrabajadasDTO(Long docenteId, LocalDate fechaInicio, LocalDate fechaFin) {
        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));
        
        BigDecimal totalHoras = calcularHorasTrabajadas(docenteId, fechaInicio, fechaFin);
        Map<LocalDate, BigDecimal> horasPorDia = calcularHorasPorDia(docenteId, fechaInicio, fechaFin);
        Map<Integer, BigDecimal> horasPorSemana = calcularHorasPorSemana(docenteId, fechaInicio, fechaFin);
        Map<Integer, BigDecimal> horasPorMes = calcularHorasPorMes(docenteId, fechaInicio, fechaFin);

        HorasTrabajadasDTO dto = new HorasTrabajadasDTO();
        dto.setDocenteId(docente.getId());
        dto.setDocenteNombre(docente.getNombreCompleto());
        dto.setFechaInicio(fechaInicio);
        dto.setFechaFin(fechaFin);
        dto.setTotalHoras(totalHoras);
        dto.setHorasPorDia(horasPorDia);
        dto.setHorasPorSemana(horasPorSemana);
        dto.setHorasPorMes(horasPorMes);
        
        return dto;
    }

    /**
     * Obtiene resumen de horas trabajadas con detalles (método legacy que retorna Map)
     */
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerResumenHorasTrabajadas(Long docenteId, LocalDate fechaInicio, LocalDate fechaFin) {
        HorasTrabajadasDTO dto = calcularHorasTrabajadasDTO(docenteId, fechaInicio, fechaFin);
        
        return Map.of(
                "docenteId", dto.getDocenteId(),
                "docenteNombre", dto.getDocenteNombre() != null ? dto.getDocenteNombre() : "",
                "totalHoras", dto.getTotalHoras(),
                "horasPorDia", dto.getHorasPorDia(),
                "horasPorSemana", dto.getHorasPorSemana(),
                "horasPorMes", dto.getHorasPorMes(),
                "fechaInicio", dto.getFechaInicio(),
                "fechaFin", dto.getFechaFin()
        );
    }
}

