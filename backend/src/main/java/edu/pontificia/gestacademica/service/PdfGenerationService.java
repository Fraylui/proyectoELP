package edu.pontificia.gestacademica.service;

import edu.pontificia.gestacademica.model.*;
import edu.pontificia.gestacademica.repository.PagoRepository;
import edu.pontificia.gestacademica.dto.AuditoriaDTO;
import edu.pontificia.gestacademica.dto.AsistenciaDTO;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CreationHelper;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Servicio para generar PDFs de boletas de pago y cortes de pago
 */
@Service
public class PdfGenerationService {

    @Autowired
    private PagoRepository pagoRepository;

    @Value("${file.documentos-dir:uploads/documentos/}")
    private String documentosDir;

    @Value("${file.boletas-dir:uploads/boletas/}")
    private String boletasDir;

    @Value("${file.cortes-dir:uploads/cortes/}")
    private String cortesDir;

    @Value("${file.documentos-dir:uploads/documentos/}")
    private String reportesDir;

    /**
     * Genera el PDF de una boleta de pago
     */
    public String generarPdfBoleta(BoletaPago boleta) throws IOException {
        // Crear directorio si no existe
        Path boletasPath = Paths.get(boletasDir);
        if (!Files.exists(boletasPath)) {
            Files.createDirectories(boletasPath);
        }

        // Generar nombre único para el archivo
        String nombreArchivo = "BOLETA_" + boleta.getNumeroBoleta() + "_" + UUID.randomUUID().toString().substring(0, 8) + ".pdf";
        String rutaCompleta = boletasDir + nombreArchivo;

        // Crear PDF
        PdfWriter writer = new PdfWriter(rutaCompleta);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        // Encabezado
        Paragraph titulo = new Paragraph("BOLETA DE PAGO")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(10);
        document.add(titulo);

        // Información de la boleta
        Paragraph numeroBoleta = new Paragraph("Número de Boleta: " + boleta.getNumeroBoleta())
                .setFontSize(12)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(numeroBoleta);

        // Información del docente
        Table tablaInfo = new Table(UnitValue.createPercentArray(new float[]{2, 3}))
                .useAllAvailableWidth()
                .setMarginBottom(20);

        tablaInfo.addCell(crearCeldaEncabezado("Docente:"));
        tablaInfo.addCell(crearCeldaContenido(boleta.getDocente().getNombreCompleto()));

        tablaInfo.addCell(crearCeldaEncabezado("DNI:"));
        tablaInfo.addCell(crearCeldaContenido(boleta.getDocente().getDni() != null ? boleta.getDocente().getDni() : "N/A"));

        tablaInfo.addCell(crearCeldaEncabezado("Fecha de Generación:"));
        tablaInfo.addCell(crearCeldaContenido(boleta.getFechaGeneracion().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));

        if (boleta.getFechaEnvioDocente() != null) {
            tablaInfo.addCell(crearCeldaEncabezado("Fecha de Envío:"));
            tablaInfo.addCell(crearCeldaContenido(boleta.getFechaEnvioDocente().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        }

        tablaInfo.addCell(crearCeldaEncabezado("Estado:"));
        tablaInfo.addCell(crearCeldaContenido(boleta.getEstado().name()));

        document.add(tablaInfo);

        // Información del pago
        if (boleta.getPago() != null) {
            Pago pago = boleta.getPago();
            
            Paragraph subtitulo = new Paragraph("DETALLE DE PAGO")
                    .setFontSize(16)
                    .setBold()
                    .setTextAlignment(TextAlignment.LEFT)
                    .setMarginTop(20)
                    .setMarginBottom(10);
            document.add(subtitulo);

            Table tablaPago = new Table(UnitValue.createPercentArray(new float[]{2, 3}))
                    .useAllAvailableWidth()
                    .setMarginBottom(20);

            tablaPago.addCell(crearCeldaEncabezado("Periodo:"));
            tablaPago.addCell(crearCeldaContenido(pago.getPeriodo().getNombre()));

            tablaPago.addCell(crearCeldaEncabezado("Mes:"));
            tablaPago.addCell(crearCeldaContenido(String.format("%02d/%d", pago.getMes(), pago.getAnio())));

            tablaPago.addCell(crearCeldaEncabezado("Horas Dictadas:"));
            BigDecimal horasDictadas = pago.getTotalHorasDictadas() != null ? pago.getTotalHorasDictadas() : BigDecimal.ZERO;
            tablaPago.addCell(crearCeldaContenido(horasDictadas.toString() + " horas"));

            tablaPago.addCell(crearCeldaEncabezado("Pago Base:"));
            BigDecimal pagoBase = pago.getPagoBase() != null ? pago.getPagoBase() : BigDecimal.ZERO;
            tablaPago.addCell(crearCeldaContenido("S/ " + pagoBase.toString()));

            // Calcular monto bruto (pago base + bonificaciones)
            BigDecimal montoBruto = pagoBase.add(pago.getTotalBonificaciones() != null ? pago.getTotalBonificaciones() : BigDecimal.ZERO);
            tablaPago.addCell(crearCeldaEncabezado("Monto Bruto:"));
            tablaPago.addCell(crearCeldaContenido("S/ " + montoBruto.toString()));

            tablaPago.addCell(crearCeldaEncabezado("Total Descuentos:"));
            tablaPago.addCell(crearCeldaContenido("S/ " + (pago.getTotalDescuentos() != null ? pago.getTotalDescuentos().toString() : "0.00")));

            tablaPago.addCell(crearCeldaEncabezado("Total Bonificaciones:"));
            tablaPago.addCell(crearCeldaContenido("S/ " + (pago.getTotalBonificaciones() != null ? pago.getTotalBonificaciones().toString() : "0.00")));

            tablaPago.addCell(crearCeldaEncabezado("Monto Final:"));
            Cell celdaMontoFinal = crearCeldaContenido("S/ " + (pago.getMontoFinal() != null ? pago.getMontoFinal().toString() : "0.00"));
            celdaMontoFinal.setBold();
            celdaMontoFinal.setFontSize(14);
            tablaPago.addCell(celdaMontoFinal);

            document.add(tablaPago);

            // Descuentos
            if (pago.getDescuentos() != null && !pago.getDescuentos().isEmpty()) {
                Paragraph subtituloDescuentos = new Paragraph("DESCUENTOS APLICADOS")
                        .setFontSize(14)
                        .setBold()
                        .setTextAlignment(TextAlignment.LEFT)
                        .setMarginTop(10)
                        .setMarginBottom(10);
                document.add(subtituloDescuentos);

                Table tablaDescuentos = new Table(UnitValue.createPercentArray(new float[]{3, 2, 2}))
                        .useAllAvailableWidth()
                        .setMarginBottom(20);

                tablaDescuentos.addHeaderCell(crearCeldaEncabezado("Tipo de Descuento"));
                tablaDescuentos.addHeaderCell(crearCeldaEncabezado("Descripción"));
                tablaDescuentos.addHeaderCell(crearCeldaEncabezado("Monto"));

                for (Descuento descuento : pago.getDescuentos()) {
                    tablaDescuentos.addCell(crearCeldaContenido(descuento.getTipoDescuento() != null ? descuento.getTipoDescuento().name() : "N/A"));
                    tablaDescuentos.addCell(crearCeldaContenido(descuento.getDescripcion() != null ? descuento.getDescripcion() : ""));
                    tablaDescuentos.addCell(crearCeldaContenido("S/ " + (descuento.getMonto() != null ? descuento.getMonto().toString() : "0.00")));
                }

                document.add(tablaDescuentos);
            }
        }

        // Observaciones del docente
        if (boleta.getObservacionDocente() != null && !boleta.getObservacionDocente().trim().isEmpty()) {
            Paragraph subtituloObs = new Paragraph("OBSERVACIONES DEL DOCENTE")
                    .setFontSize(14)
                    .setBold()
                    .setTextAlignment(TextAlignment.LEFT)
                    .setMarginTop(10)
                    .setMarginBottom(10);
            document.add(subtituloObs);

            Paragraph observacion = new Paragraph(boleta.getObservacionDocente())
                    .setMarginBottom(20);
            document.add(observacion);
        }

        // Respuesta de RRHH
        if (boleta.getRespuestaRRHH() != null && !boleta.getRespuestaRRHH().trim().isEmpty()) {
            Paragraph subtituloResp = new Paragraph("RESPUESTA DE RRHH")
                    .setFontSize(14)
                    .setBold()
                    .setTextAlignment(TextAlignment.LEFT)
                    .setMarginTop(10)
                    .setMarginBottom(10);
            document.add(subtituloResp);

            Paragraph respuesta = new Paragraph(boleta.getRespuestaRRHH())
                    .setMarginBottom(20);
            document.add(respuesta);
        }

        // Pie de página
        Paragraph pie = new Paragraph("Escuela Pontificia - Sistema de Gestión Académica")
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(30);
        document.add(pie);

        Paragraph fechaGeneracion = new Paragraph("Generado el: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setFontSize(9)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(5);
        document.add(fechaGeneracion);

        document.close();

        return rutaCompleta;
    }

    /**
     * Genera el PDF de un corte de pago
     */
    public String generarPdfCorte(CortePago corte) throws IOException {
        // Crear directorio si no existe
        Path cortesPath = Paths.get(cortesDir);
        if (!Files.exists(cortesPath)) {
            Files.createDirectories(cortesPath);
        }

        // Generar nombre único para el archivo
        String nombreArchivo = "CORTE_" + corte.getId() + "_" + UUID.randomUUID().toString().substring(0, 8) + ".pdf";
        String rutaCompleta = cortesDir + nombreArchivo;

        // Obtener pagos del corte
        List<Pago> pagos = pagoRepository.findByCortePago(corte);

        // Crear PDF
        PdfWriter writer = new PdfWriter(rutaCompleta);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        // Encabezado
        Paragraph titulo = new Paragraph("CORTE DE PAGO")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(10);
        document.add(titulo);

        Paragraph tipoCorte = new Paragraph(corte.getTipoCorte().name() + " - " + corte.getNombreCorte())
                .setFontSize(14)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(tipoCorte);

        // Información del corte
        Table tablaInfo = new Table(UnitValue.createPercentArray(new float[]{2, 3}))
                .useAllAvailableWidth()
                .setMarginBottom(20);

        tablaInfo.addCell(crearCeldaEncabezado("Fecha de Inicio:"));
        tablaInfo.addCell(crearCeldaContenido(corte.getFechaInicio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));

        tablaInfo.addCell(crearCeldaEncabezado("Fecha de Fin:"));
        tablaInfo.addCell(crearCeldaContenido(corte.getFechaFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));

        tablaInfo.addCell(crearCeldaEncabezado("Estado:"));
        tablaInfo.addCell(crearCeldaContenido(corte.getEstado().name()));

        tablaInfo.addCell(crearCeldaEncabezado("Fecha de Generación:"));
        tablaInfo.addCell(crearCeldaContenido(corte.getFechaGeneracion().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));

        tablaInfo.addCell(crearCeldaEncabezado("Número de Pagos:"));
        tablaInfo.addCell(crearCeldaContenido(String.valueOf(pagos.size())));

        document.add(tablaInfo);

        // Resumen de montos
        BigDecimal montoTotal = pagos.stream()
                .map(Pago::getMontoFinal)
                .filter(m -> m != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Paragraph subtituloResumen = new Paragraph("RESUMEN DE PAGOS")
                .setFontSize(16)
                .setBold()
                .setTextAlignment(TextAlignment.LEFT)
                .setMarginTop(20)
                .setMarginBottom(10);
        document.add(subtituloResumen);

        Table tablaResumen = new Table(UnitValue.createPercentArray(new float[]{1}))
                .useAllAvailableWidth()
                .setMarginBottom(20);

        Cell celdaMontoTotal = new Cell()
                .add(new Paragraph("Monto Total del Corte: S/ " + montoTotal.toString())
                        .setFontSize(14)
                        .setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(10);
        tablaResumen.addCell(celdaMontoTotal);

        document.add(tablaResumen);

        // Tabla de pagos
        if (!pagos.isEmpty()) {
            Paragraph subtituloPagos = new Paragraph("DETALLE DE PAGOS")
                    .setFontSize(16)
                    .setBold()
                    .setTextAlignment(TextAlignment.LEFT)
                    .setMarginTop(20)
                    .setMarginBottom(10);
            document.add(subtituloPagos);

            Table tablaPagos = new Table(UnitValue.createPercentArray(new float[]{2, 3, 2, 2}))
                    .useAllAvailableWidth()
                    .setMarginBottom(20);

            tablaPagos.addHeaderCell(crearCeldaEncabezado("Docente"));
            tablaPagos.addHeaderCell(crearCeldaEncabezado("Periodo"));
            tablaPagos.addHeaderCell(crearCeldaEncabezado("Mes/Año"));
            tablaPagos.addHeaderCell(crearCeldaEncabezado("Monto"));

            for (Pago pago : pagos) {
                tablaPagos.addCell(crearCeldaContenido(pago.getDocente().getNombreCompleto()));
                tablaPagos.addCell(crearCeldaContenido(pago.getPeriodo().getNombre()));
                tablaPagos.addCell(crearCeldaContenido(String.format("%02d/%d", pago.getMes(), pago.getAnio())));
                tablaPagos.addCell(crearCeldaContenido("S/ " + (pago.getMontoFinal() != null ? pago.getMontoFinal().toString() : "0.00")));
            }

            document.add(tablaPagos);
        }

        // Observaciones de contabilidad
        if (corte.getObservacionesContabilidad() != null && !corte.getObservacionesContabilidad().trim().isEmpty()) {
            Paragraph subtituloObs = new Paragraph("OBSERVACIONES DE CONTABILIDAD")
                    .setFontSize(14)
                    .setBold()
                    .setTextAlignment(TextAlignment.LEFT)
                    .setMarginTop(10)
                    .setMarginBottom(10);
            document.add(subtituloObs);

            Paragraph observacion = new Paragraph(corte.getObservacionesContabilidad())
                    .setMarginBottom(20);
            document.add(observacion);
        }

        // Pie de página
        Paragraph pie = new Paragraph("Escuela Pontificia - Sistema de Gestión Académica")
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(30);
        document.add(pie);

        Paragraph fechaGeneracion = new Paragraph("Generado el: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setFontSize(9)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(5);
        document.add(fechaGeneracion);

        document.close();

        return rutaCompleta;
    }

    /**
     * Genera el PDF de un reporte de auditoría
     */
    public String generarPdfAuditoria(List<AuditoriaDTO> auditorias, String fechaInicio, String fechaFin,
                                       String usuario, String accion, String entidadAfectada) throws IOException {
        // Crear directorio si no existe
        Path reportesPath = Paths.get(reportesDir + "reportes/");
        if (!Files.exists(reportesPath)) {
            Files.createDirectories(reportesPath);
        }

        // Generar nombre único para el archivo
        String nombreArchivo = "AUDITORIA_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "_" 
                + UUID.randomUUID().toString().substring(0, 8) + ".pdf";
        String rutaCompleta = reportesDir + "reportes/" + nombreArchivo;

        // Crear PDF
        PdfWriter writer = new PdfWriter(rutaCompleta);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        // Encabezado
        Paragraph titulo = new Paragraph("REPORTE DE AUDITORÍA")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(10);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph("Sistema de Gestión Académica")
                .setFontSize(12)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(subtitulo);

        // Información del reporte
        Table tablaInfo = new Table(UnitValue.createPercentArray(new float[]{2, 3}))
                .useAllAvailableWidth()
                .setMarginBottom(20);

        tablaInfo.addCell(crearCeldaEncabezado("Fecha de Generación:"));
        tablaInfo.addCell(crearCeldaContenido(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))));

        tablaInfo.addCell(crearCeldaEncabezado("Total de Registros:"));
        tablaInfo.addCell(crearCeldaContenido(String.valueOf(auditorias.size())));

        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            tablaInfo.addCell(crearCeldaEncabezado("Fecha Inicio:"));
            tablaInfo.addCell(crearCeldaContenido(fechaInicio));
        }

        if (fechaFin != null && !fechaFin.isEmpty()) {
            tablaInfo.addCell(crearCeldaEncabezado("Fecha Fin:"));
            tablaInfo.addCell(crearCeldaContenido(fechaFin));
        }

        if (usuario != null && !usuario.isEmpty()) {
            tablaInfo.addCell(crearCeldaEncabezado("Usuario:"));
            tablaInfo.addCell(crearCeldaContenido(usuario));
        }

        if (accion != null && !accion.isEmpty()) {
            tablaInfo.addCell(crearCeldaEncabezado("Acción:"));
            tablaInfo.addCell(crearCeldaContenido(accion));
        }

        if (entidadAfectada != null && !entidadAfectada.isEmpty()) {
            tablaInfo.addCell(crearCeldaEncabezado("Entidad:"));
            tablaInfo.addCell(crearCeldaContenido(entidadAfectada));
        }

        document.add(tablaInfo);

        // Estadísticas
        long exitosos = auditorias.stream().filter(a -> a.getExitoso() != null && a.getExitoso()).count();
        long errores = auditorias.size() - exitosos;

        Paragraph subtituloEstadisticas = new Paragraph("ESTADÍSTICAS")
                .setFontSize(14)
                .setBold()
                .setTextAlignment(TextAlignment.LEFT)
                .setMarginTop(10)
                .setMarginBottom(10);
        document.add(subtituloEstadisticas);

        Table tablaEstadisticas = new Table(UnitValue.createPercentArray(new float[]{2, 2, 2}))
                .useAllAvailableWidth()
                .setMarginBottom(20);

        tablaEstadisticas.addHeaderCell(crearCeldaEncabezado("Total"));
        tablaEstadisticas.addHeaderCell(crearCeldaEncabezado("Exitosos"));
        tablaEstadisticas.addHeaderCell(crearCeldaEncabezado("Errores"));

        tablaEstadisticas.addCell(crearCeldaContenido(String.valueOf(auditorias.size())));
        tablaEstadisticas.addCell(crearCeldaContenido(String.valueOf(exitosos)));
        tablaEstadisticas.addCell(crearCeldaContenido(String.valueOf(errores)));

        document.add(tablaEstadisticas);

        // Tabla de auditoría
        if (!auditorias.isEmpty()) {
            Paragraph subtituloTabla = new Paragraph("DETALLE DE REGISTROS")
                    .setFontSize(14)
                    .setBold()
                    .setTextAlignment(TextAlignment.LEFT)
                    .setMarginTop(10)
                    .setMarginBottom(10);
            document.add(subtituloTabla);

            Table tablaAuditoria = new Table(UnitValue.createPercentArray(new float[]{2.5f, 1.5f, 1.5f, 1.5f, 1.5f, 1.5f}))
                    .useAllAvailableWidth()
                    .setMarginBottom(20);

            // Encabezados
            tablaAuditoria.addHeaderCell(crearCeldaEncabezado("Usuario"));
            tablaAuditoria.addHeaderCell(crearCeldaEncabezado("Rol"));
            tablaAuditoria.addHeaderCell(crearCeldaEncabezado("Acción"));
            tablaAuditoria.addHeaderCell(crearCeldaEncabezado("Entidad"));
            tablaAuditoria.addHeaderCell(crearCeldaEncabezado("Fecha/Hora"));
            tablaAuditoria.addHeaderCell(crearCeldaEncabezado("Estado"));

            // Limitar registros a 500 para evitar PDFs muy grandes
            List<AuditoriaDTO> auditoriasLimitadas = auditorias.stream()
                    .limit(500)
                    .collect(Collectors.toList());

            for (AuditoriaDTO auditoria : auditoriasLimitadas) {
                tablaAuditoria.addCell(crearCeldaContenido(auditoria.getUsuarioEmail() != null ? auditoria.getUsuarioEmail() : "N/A"));
                tablaAuditoria.addCell(crearCeldaContenido(auditoria.getRol() != null ? auditoria.getRol() : "N/A"));
                tablaAuditoria.addCell(crearCeldaContenido(auditoria.getAccion() != null ? auditoria.getAccion() : "N/A"));
                tablaAuditoria.addCell(crearCeldaContenido(auditoria.getEntidadAfectada() != null ? auditoria.getEntidadAfectada() : "N/A"));
                
                String fechaHora = "N/A";
                if (auditoria.getTimestamp() != null) {
                    fechaHora = auditoria.getTimestamp().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                }
                tablaAuditoria.addCell(crearCeldaContenido(fechaHora));

                Cell celdaEstado = crearCeldaContenido(auditoria.getExitoso() != null && auditoria.getExitoso() ? "Exitoso" : "Error");
                if (auditoria.getExitoso() == null || !auditoria.getExitoso()) {
                    celdaEstado.setBackgroundColor(ColorConstants.RED);
                    celdaEstado.setFontColor(ColorConstants.WHITE);
                } else {
                    celdaEstado.setBackgroundColor(ColorConstants.GREEN);
                    celdaEstado.setFontColor(ColorConstants.WHITE);
                }
                tablaAuditoria.addCell(celdaEstado);
            }

            document.add(tablaAuditoria);

            if (auditorias.size() > 500) {
                Paragraph nota = new Paragraph("Nota: Se muestran solo los primeros 500 registros de un total de " + auditorias.size() + ".")
                        .setFontSize(9)
                        .setItalic()
                        .setTextAlignment(TextAlignment.LEFT)
                        .setMarginTop(10);
                document.add(nota);
            }
        } else {
            Paragraph sinDatos = new Paragraph("No se encontraron registros de auditoría con los filtros aplicados.")
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginTop(20);
            document.add(sinDatos);
        }

        // Pie de página
        Paragraph pie = new Paragraph("Escuela Pontificia - Sistema de Gestión Académica")
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(30);
        document.add(pie);

        Paragraph fechaGeneracion = new Paragraph("Generado el: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
                .setFontSize(9)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(5);
        document.add(fechaGeneracion);

        document.close();

        return rutaCompleta;
    }

    /**
     * Genera el PDF de un reporte de historial de asistencias
     */
    public String generarPdfHistorialAsistencias(List<AsistenciaDTO> asistencias, Docente docente, 
                                                  String fechaInicio, String fechaFin) throws IOException {
        // Crear directorio si no existe
        Path reportesPath = Paths.get(reportesDir + "reportes/");
        if (!Files.exists(reportesPath)) {
            Files.createDirectories(reportesPath);
        }

        // Generar nombre único para el archivo
        String nombreArchivo = "REPORTE_ASISTENCIAS_" + docente.getId() + "_" + 
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "_" +
                UUID.randomUUID().toString().substring(0, 8) + ".pdf";
        String rutaCompleta = reportesDir + "reportes/" + nombreArchivo;

        // Crear PDF
        PdfWriter writer = new PdfWriter(rutaCompleta);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        // Encabezado
        Paragraph titulo = new Paragraph("REPORTE DE HISTORIAL DE ASISTENCIAS")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(10);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph("Sistema de Gestión Académica")
                .setFontSize(12)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(subtitulo);

        // Información del docente
        Table tablaInfo = new Table(UnitValue.createPercentArray(new float[]{2, 3}))
                .useAllAvailableWidth()
                .setMarginBottom(20);

        tablaInfo.addCell(crearCeldaEncabezado("Docente:"));
        tablaInfo.addCell(crearCeldaContenido(docente.getNombreCompleto()));

        if (docente.getDni() != null) {
            tablaInfo.addCell(crearCeldaEncabezado("DNI:"));
            tablaInfo.addCell(crearCeldaContenido(docente.getDni()));
        }

        tablaInfo.addCell(crearCeldaEncabezado("Fecha de Generación:"));
        tablaInfo.addCell(crearCeldaContenido(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))));

        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            tablaInfo.addCell(crearCeldaEncabezado("Fecha Inicio:"));
            tablaInfo.addCell(crearCeldaContenido(fechaInicio));
        }

        if (fechaFin != null && !fechaFin.isEmpty()) {
            tablaInfo.addCell(crearCeldaEncabezado("Fecha Fin:"));
            tablaInfo.addCell(crearCeldaContenido(fechaFin));
        }

        tablaInfo.addCell(crearCeldaEncabezado("Total de Registros:"));
        tablaInfo.addCell(crearCeldaContenido(String.valueOf(asistencias.size())));

        document.add(tablaInfo);

        // Estadísticas
        long presentes = asistencias.stream().filter(a -> "PRESENTE".equals(a.getEstado())).count();
        long tardes = asistencias.stream().filter(a -> "TARDE".equals(a.getEstado())).count();
        long ausentes = asistencias.stream().filter(a -> "AUSENTE".equals(a.getEstado())).count();
        long justificados = asistencias.stream().filter(a -> "JUSTIFICADO".equals(a.getEstado())).count();

        Paragraph subtituloEstadisticas = new Paragraph("ESTADÍSTICAS")
                .setFontSize(14)
                .setBold()
                .setTextAlignment(TextAlignment.LEFT)
                .setMarginTop(10)
                .setMarginBottom(10);
        document.add(subtituloEstadisticas);

        Table tablaEstadisticas = new Table(UnitValue.createPercentArray(new float[]{2, 2, 2, 2, 2}))
                .useAllAvailableWidth()
                .setMarginBottom(20);

        tablaEstadisticas.addHeaderCell(crearCeldaEncabezado("Presente"));
        tablaEstadisticas.addHeaderCell(crearCeldaEncabezado("Tarde"));
        tablaEstadisticas.addHeaderCell(crearCeldaEncabezado("Ausente"));
        tablaEstadisticas.addHeaderCell(crearCeldaEncabezado("Justificado"));
        tablaEstadisticas.addHeaderCell(crearCeldaEncabezado("Total"));

        tablaEstadisticas.addCell(crearCeldaContenido(String.valueOf(presentes)));
        tablaEstadisticas.addCell(crearCeldaContenido(String.valueOf(tardes)));
        tablaEstadisticas.addCell(crearCeldaContenido(String.valueOf(ausentes)));
        tablaEstadisticas.addCell(crearCeldaContenido(String.valueOf(justificados)));
        tablaEstadisticas.addCell(crearCeldaContenido(String.valueOf(asistencias.size())));

        document.add(tablaEstadisticas);

        // Tabla de asistencias
        if (!asistencias.isEmpty()) {
            Paragraph subtituloTabla = new Paragraph("DETALLE DE ASISTENCIAS")
                    .setFontSize(14)
                    .setBold()
                    .setTextAlignment(TextAlignment.LEFT)
                    .setMarginTop(10)
                    .setMarginBottom(10);
            document.add(subtituloTabla);

            Table tablaAsistencias = new Table(UnitValue.createPercentArray(new float[]{2, 2, 1.5f, 1.5f, 1.5f, 1.5f, 1.5f}))
                    .useAllAvailableWidth()
                    .setMarginBottom(20);

            // Encabezados
            tablaAsistencias.addHeaderCell(crearCeldaEncabezado("Curso"));
            tablaAsistencias.addHeaderCell(crearCeldaEncabezado("Fecha"));
            tablaAsistencias.addHeaderCell(crearCeldaEncabezado("Hora Entrada"));
            tablaAsistencias.addHeaderCell(crearCeldaEncabezado("Hora Salida"));
            tablaAsistencias.addHeaderCell(crearCeldaEncabezado("Estado"));
            tablaAsistencias.addHeaderCell(crearCeldaEncabezado("Retraso"));
            tablaAsistencias.addHeaderCell(crearCeldaEncabezado("Pago"));

            for (AsistenciaDTO asistencia : asistencias) {
                tablaAsistencias.addCell(crearCeldaContenido(asistencia.getCursoNombre() != null ? asistencia.getCursoNombre() : "N/A"));
                
                String fecha = "N/A";
                if (asistencia.getFecha() != null) {
                    fecha = asistencia.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                }
                tablaAsistencias.addCell(crearCeldaContenido(fecha));

                String horaEntrada = "N/A";
                if (asistencia.getHoraEntrada() != null) {
                    horaEntrada = asistencia.getHoraEntrada().format(DateTimeFormatter.ofPattern("HH:mm"));
                }
                tablaAsistencias.addCell(crearCeldaContenido(horaEntrada));

                String horaSalida = "N/A";
                if (asistencia.getHoraSalida() != null) {
                    horaSalida = asistencia.getHoraSalida().format(DateTimeFormatter.ofPattern("HH:mm"));
                }
                tablaAsistencias.addCell(crearCeldaContenido(horaSalida));

                tablaAsistencias.addCell(crearCeldaContenido(asistencia.getEstado() != null ? asistencia.getEstado() : "N/A"));

                String retraso = asistencia.getMinutosRetraso() != null && asistencia.getMinutosRetraso() > 0 
                        ? asistencia.getMinutosRetraso() + " min" 
                        : "-";
                tablaAsistencias.addCell(crearCeldaContenido(retraso));

                // Determinar si el pago está habilitado
                String pago = "No válido";
                if (asistencia.getEstado() != null) {
                    if ("PRESENTE".equals(asistencia.getEstado()) || 
                        "TARDE".equals(asistencia.getEstado()) || 
                        "JUSTIFICADO".equals(asistencia.getEstado())) {
                        pago = "Habilitado";
                    } else if ("AUSENTE".equals(asistencia.getEstado())) {
                        pago = "No válido";
                    }
                }
                tablaAsistencias.addCell(crearCeldaContenido(pago));
            }

            document.add(tablaAsistencias);
        } else {
            Paragraph sinDatos = new Paragraph("No se encontraron registros de asistencia en el rango de fechas especificado.")
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginTop(20);
            document.add(sinDatos);
        }

        // Pie de página
        Paragraph pie = new Paragraph("Escuela Pontificia - Sistema de Gestión Académica")
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(30);
        document.add(pie);

        Paragraph fechaGeneracion = new Paragraph("Generado el: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
                .setFontSize(9)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(5);
        document.add(fechaGeneracion);

        document.close();

        return rutaCompleta;
    }

    /**
     * Crea una celda de encabezado para tablas
     */
    private Cell crearCeldaEncabezado(String texto) {
        return new Cell()
                .add(new Paragraph(texto).setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setPadding(8)
                .setTextAlignment(TextAlignment.LEFT);
    }

    /**
     * Crea una celda de contenido para tablas
     */
    private Cell crearCeldaContenido(String texto) {
        return new Cell()
                .add(new Paragraph(texto != null ? texto : ""))
                .setPadding(8)
                .setTextAlignment(TextAlignment.LEFT);
    }

    /**
     * Genera un archivo Excel de auditoría
     */
    public String generarExcelAuditoria(List<AuditoriaDTO> auditorias, 
                                        String fechaInicio, 
                                        String fechaFin, 
                                        String usuarioNombre, 
                                        String accion, 
                                        String entidadAfectada) throws IOException {
        // Crear directorio si no existe
        Path reportesPath = Paths.get(reportesDir);
        if (!Files.exists(reportesPath)) {
            Files.createDirectories(reportesPath);
        }

        // Generar nombre único para el archivo
        String nombreArchivo = "AUDITORIA_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "_" + 
                               UUID.randomUUID().toString().substring(0, 8) + ".xlsx";
        String rutaCompleta = reportesDir + nombreArchivo;

        // Crear libro de trabajo Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Auditoría");

        // Crear estilo para encabezados
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        // Crear estilo para fechas
        CellStyle dateStyle = workbook.createCellStyle();
        CreationHelper createHelper = workbook.getCreationHelper();
        dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd/mm/yyyy hh:mm:ss"));

        int rowNum = 0;

        // Título del reporte
        Row titleRow = sheet.createRow(rowNum++);
        org.apache.poi.ss.usermodel.Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("REPORTE DE AUDITORÍA");
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 16);
        CellStyle titleStyle = workbook.createCellStyle();
        titleStyle.setFont(titleFont);
        titleCell.setCellStyle(titleStyle);

        // Información del reporte
        rowNum++;
        Row infoRow1 = sheet.createRow(rowNum++);
        infoRow1.createCell(0).setCellValue("Fecha de Generación: ");
        infoRow1.createCell(1).setCellValue(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));

        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            Row infoRow2 = sheet.createRow(rowNum++);
            infoRow2.createCell(0).setCellValue("Fecha Inicio: ");
            infoRow2.createCell(1).setCellValue(fechaInicio);
        }

        if (fechaFin != null && !fechaFin.isEmpty()) {
            Row infoRow3 = sheet.createRow(rowNum++);
            infoRow3.createCell(0).setCellValue("Fecha Fin: ");
            infoRow3.createCell(1).setCellValue(fechaFin);
        }

        if (usuarioNombre != null && !usuarioNombre.isEmpty()) {
            Row infoRow4 = sheet.createRow(rowNum++);
            infoRow4.createCell(0).setCellValue("Usuario: ");
            infoRow4.createCell(1).setCellValue(usuarioNombre);
        }

        if (accion != null && !accion.isEmpty()) {
            Row infoRow5 = sheet.createRow(rowNum++);
            infoRow5.createCell(0).setCellValue("Acción: ");
            infoRow5.createCell(1).setCellValue(accion);
        }

        if (entidadAfectada != null && !entidadAfectada.isEmpty()) {
            Row infoRow6 = sheet.createRow(rowNum++);
            infoRow6.createCell(0).setCellValue("Entidad: ");
            infoRow6.createCell(1).setCellValue(entidadAfectada);
        }

        rowNum++; // Línea en blanco

        // Encabezados de la tabla
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"ID", "Fecha/Hora", "Usuario", "Email", "Rol", "Acción", "Entidad", "ID Entidad", "Detalles", "IP", "Exitoso", "Error"};
        
        for (int i = 0; i < headers.length; i++) {
            org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Datos de auditoría
        for (AuditoriaDTO auditoria : auditorias) {
            Row row = sheet.createRow(rowNum++);
            
            int colNum = 0;
            row.createCell(colNum++).setCellValue(auditoria.getId() != null ? auditoria.getId() : 0);
            
            // Fecha/Hora
            org.apache.poi.ss.usermodel.Cell dateCell = row.createCell(colNum++);
            if (auditoria.getTimestamp() != null) {
                dateCell.setCellValue(java.util.Date.from(auditoria.getTimestamp().atZone(java.time.ZoneId.systemDefault()).toInstant()));
                dateCell.setCellStyle(dateStyle);
            } else {
                dateCell.setCellValue("N/A");
            }
            
            row.createCell(colNum++).setCellValue(auditoria.getUsuarioEmail() != null ? auditoria.getUsuarioEmail() : "N/A");
            row.createCell(colNum++).setCellValue(auditoria.getUsuarioEmail() != null ? auditoria.getUsuarioEmail() : "N/A");
            row.createCell(colNum++).setCellValue(auditoria.getRol() != null ? auditoria.getRol() : "N/A");
            row.createCell(colNum++).setCellValue(auditoria.getAccion() != null ? auditoria.getAccion() : "N/A");
            row.createCell(colNum++).setCellValue(auditoria.getEntidadAfectada() != null ? auditoria.getEntidadAfectada() : "N/A");
            row.createCell(colNum++).setCellValue(auditoria.getIdEntidad() != null ? auditoria.getIdEntidad() : 0);
            row.createCell(colNum++).setCellValue(auditoria.getDetalles() != null ? auditoria.getDetalles() : "");
            row.createCell(colNum++).setCellValue(auditoria.getIpAddress() != null ? auditoria.getIpAddress() : "N/A");
            row.createCell(colNum++).setCellValue(auditoria.getExitoso() != null && auditoria.getExitoso() ? "Sí" : "No");
            row.createCell(colNum++).setCellValue(auditoria.getMensajeError() != null ? auditoria.getMensajeError() : "");
        }

        // Ajustar ancho de columnas
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            // Establecer ancho mínimo
            if (sheet.getColumnWidth(i) < 3000) {
                sheet.setColumnWidth(i, 3000);
            }
        }

        // Guardar archivo
        try (java.io.FileOutputStream outputStream = new java.io.FileOutputStream(rutaCompleta)) {
            workbook.write(outputStream);
        }

        workbook.close();

        return rutaCompleta;
    }
}
