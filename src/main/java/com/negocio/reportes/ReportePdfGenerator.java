package com.negocio.reportes;

import com.negocio.util.HorarioPeru;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Genera un PDF tabular genérico (título + encabezados + filas) usado por
 * todos los reportes del módulo de Reportes. Se reutiliza la misma plantilla
 * visual para mantener consistencia entre los distintos exports.
 */
@Component
public class ReportePdfGenerator {

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * @param titulo    título del reporte, ej. "Ventas por categoría"
     * @param encabezados nombres de columnas
     * @param filas     cada fila es una lista de strings ya formateados, en el mismo orden que encabezados
     */
    public byte[] generar(String titulo, List<String> encabezados, List<List<String>> filas) {
        String html = construirHtml(titulo, encabezados, filas);

        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(salida);
            builder.run();
            return salida.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Error al generar el reporte PDF", e);
        }
    }

    private String construirHtml(String titulo, List<String> encabezados, List<List<String>> filas) {
        StringBuilder thead = new StringBuilder("<tr>");
        for (String columna : encabezados) {
            thead.append("<th>").append(escapar(columna)).append("</th>");
        }
        thead.append("</tr>");

        StringBuilder tbody = new StringBuilder();
        for (List<String> fila : filas) {
            tbody.append("<tr>");
            for (String celda : fila) {
                tbody.append("<td>").append(escapar(celda)).append("</td>");
            }
            tbody.append("</tr>");
        }

        if (filas.isEmpty()) {
            tbody.append("<tr><td colspan='").append(encabezados.size())
                 .append("' class='vacio'>No hay datos para el rango seleccionado</td></tr>");
        }

        return "<!DOCTYPE html><html><head><meta charset='UTF-8'/>" +
                "<style>" +
                "  body { font-family: 'Helvetica', sans-serif; font-size: 12px; color: #222; margin: 30px; }" +
                "  h1 { font-size: 16px; margin-bottom: 2px; }" +
                "  .subtitulo { color: #666; font-size: 11px; margin-bottom: 15px; }" +
                "  table { width: 100%; border-collapse: collapse; }" +
                "  th { background-color: #2c3e50; color: white; text-align: left; padding: 8px 6px; font-size: 11px; }" +
                "  td { padding: 6px; border-bottom: 1px solid #e0e0e0; font-size: 11px; }" +
                "  tr:nth-child(even) td { background-color: #f7f7f7; }" +
                "  .vacio { text-align: center; color: #999; padding: 20px; }" +
                "</style></head><body>" +
                "<h1>" + escapar(titulo) + "</h1>" +
                "<div class='subtitulo'>Generado el " + HorarioPeru.ahora().format(FORMATO_FECHA_HORA) + "</div>" +
                "<table><thead>" + thead + "</thead><tbody>" + tbody + "</tbody></table>" +
                "</body></html>";
    }

    private String escapar(String texto) {
        if (texto == null) return "";
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
