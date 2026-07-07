package com.negocio.reportes;

import com.negocio.dto.DetalleVentaDTO;
import com.negocio.dto.VentaDTO;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

/**
 * Genera el comprobante de venta en formato PDF usando OpenHTMLtoPDF.
 * Construye un HTML simple en memoria y lo convierte directamente a bytes PDF,
 * sin depender de plantillas externas ni de Thymeleaf.
 */
@Component
public class ComprobantePdfGenerator {

    @Value("${tienda.nombre}")
    private String tiendaNombre;

    @Value("${tienda.direccion}")
    private String tiendaDireccion;

    @Value("${tienda.ruc}")
    private String tiendaRuc;

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    /** Genera el PDF del comprobante a partir de los datos de la venta. */
    public byte[] generar(VentaDTO venta) {
        String html = construirHtml(venta);

        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(salida);
            builder.run();
            return salida.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Error al generar el comprobante PDF", e);
        }
    }

    private String construirHtml(VentaDTO venta) {
        StringBuilder filas = new StringBuilder();
        for (DetalleVentaDTO d : venta.getDetalles()) {
            filas.append("<tr>")
                 .append("<td>").append(escapar(d.getProductoNombre())).append("</td>")
                 .append("<td class='centro'>").append(d.getCantidad()).append("</td>")
                 .append("<td class='derecha'>S/ ").append(formatear(d.getPrecio())).append("</td>")
                 .append("<td class='derecha'>S/ ").append(formatear(d.getSubtotal())).append("</td>")
                 .append("</tr>");
        }

        return "<!DOCTYPE html><html><head><meta charset='UTF-8'/>" +
                "<style>" +
                "  body { font-family: 'Helvetica', sans-serif; font-size: 12px; color: #222; margin: 30px; }" +
                "  .encabezado { text-align: center; margin-bottom: 15px; }" +
                "  .encabezado h1 { font-size: 18px; margin: 0 0 4px 0; }" +
                "  .encabezado p { margin: 2px 0; color: #555; }" +
                "  .linea { border-top: 1px dashed #999; margin: 12px 0; }" +
                "  table { width: 100%; border-collapse: collapse; margin-top: 10px; }" +
                "  th { text-align: left; border-bottom: 1px solid #333; padding: 6px 4px; font-size: 11px; }" +
                "  td { padding: 6px 4px; border-bottom: 1px solid #eee; font-size: 11px; }" +
                "  .centro { text-align: center; }" +
                "  .derecha { text-align: right; }" +
                "  .datos-venta td { border: none; padding: 2px 4px; }" +
                "  .total { font-size: 15px; font-weight: bold; text-align: right; margin-top: 10px; }" +
                "  .pie { text-align: center; margin-top: 25px; font-size: 10px; color: #777; }" +
                "</style></head><body>" +
                "<div class='encabezado'>" +
                "  <h1>" + escapar(tiendaNombre) + "</h1>" +
                "  <p>" + escapar(tiendaDireccion) + "</p>" +
                "  <p>RUC: " + escapar(tiendaRuc) + "</p>" +
                "</div>" +
                "<div class='linea'></div>" +
                "<table class='datos-venta'>" +
                "  <tr><td><b>Comprobante N°:</b></td><td>" + String.format("%06d", venta.getId()) + "</td>" +
                "      <td><b>Fecha:</b></td><td>" + venta.getFechaHora().format(FORMATO_FECHA) + "</td></tr>" +
                "  <tr><td><b>Vendedor:</b></td><td>" + escapar(venta.getVendedorNombre()) + "</td>" +
                "      <td><b>Hora:</b></td><td>" + venta.getFechaHora().format(FORMATO_HORA) + "</td></tr>" +
                "  <tr><td><b>Método de pago:</b></td><td colspan='3'>" + escapar(venta.getTipoPagoNombre()) + "</td></tr>" +
                "</table>" +
                "<div class='linea'></div>" +
                "<table>" +
                "  <thead><tr><th>Producto</th><th class='centro'>Cant.</th><th class='derecha'>P. Unit.</th><th class='derecha'>Subtotal</th></tr></thead>" +
                "  <tbody>" + filas + "</tbody>" +
                "</table>" +
                "<div class='total'>TOTAL: S/ " + formatear(venta.getTotal()) + "</div>" +
                "<div class='pie'>Gracias por su compra. Conserve este comprobante.</div>" +
                "</body></html>";
    }

    private String formatear(BigDecimal valor) {
        return valor.setScale(2, java.math.RoundingMode.HALF_UP).toString();
    }

    private String escapar(String texto) {
        if (texto == null) return "";
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
