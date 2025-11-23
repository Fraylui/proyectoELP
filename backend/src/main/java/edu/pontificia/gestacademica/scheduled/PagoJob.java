package edu.pontificia.gestacademica.scheduled;

import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.*;
import edu.pontificia.gestacademica.service.PagoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Component
public class PagoJob {

    private static final Logger logger = LoggerFactory.getLogger(PagoJob.class);

    @Autowired
    private PagoService pagoService;

    @Autowired
    private DocenteRepository docenteRepository;

    @Autowired
    private PeriodoRepository periodoRepository;

    @Autowired
    private AsignacionCursoRepository asignacionCursoRepository;

    /**
     * Job que se ejecuta el último día de cada mes a las 00:00
     * Genera liquidaciones para todos los docentes activos del mes anterior
     */
    @Scheduled(cron = "0 0 0 L * ?")
    @Transactional
    public void generarPagosMensuales() {
        LocalDate hoy = LocalDate.now();
        YearMonth mesAnterior = YearMonth.from(hoy).minusMonths(1);
        
        int mes = mesAnterior.getMonthValue();
        int anio = mesAnterior.getYear();

        // Obtener periodo activo
        Periodo periodo = periodoRepository.findFirstByEstado(Periodo.EstadoPeriodo.ACTIVO)
                .orElse(null);

        if (periodo == null) {
            logger.info("No hay periodo activo. No se generarán pagos.");
            return;
        }

        // Obtener todos los docentes activos con asignaciones en el periodo
        List<Docente> docentes = docenteRepository.findByActivoTrue();
        
        int pagosGenerados = 0;
        for (Docente docente : docentes) {
            try {
                // Verificar si tiene asignaciones en el periodo
                List<AsignacionCurso> asignaciones = asignacionCursoRepository
                        .findByDocenteAndPeriodoId(docente, periodo.getId());

                if (!asignaciones.isEmpty() && asignaciones.stream()
                        .anyMatch(a -> a.getEstado() == AsignacionCurso.EstadoAsignacion.ACTIVA)) {
                    
                    pagoService.calcularPago(docente.getId(), periodo.getId(), mes, anio);
                    pagosGenerados++;
                }
            } catch (Exception e) {
                logger.error("Error al generar pago para docente {}: {}", docente.getId(), e.getMessage(), e);
            }
        }

        logger.info("Job de pagos mensuales ejecutado: {} pagos generados para {}/{}", pagosGenerados, mes, anio);
    }
}










