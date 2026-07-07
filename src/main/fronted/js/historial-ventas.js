/**
 * Módulo de Historial de Ventas.
 * El filtrado por rol (administrador ve todas, vendedor solo las suyas) se
 * resuelve enteramente en el backend (VentaService.listarPorRango) — este
 * archivo no necesita saber el rol para decidir qué mostrar, solo pide los
 * datos y el backend ya devuelve el subconjunto correcto.
 */

let paginaActualHistorial = 0;
let modalDetalleVenta;
let ventasCacheHistorial = []; // ventas de la página actual, para poder abrir el detalle sin otra llamada

document.addEventListener('DOMContentLoaded', async () => {
    const usuario = protegerPagina();
    if (!usuario) return;

    document.getElementById('subtitulo-historial').textContent = esAdministrador()
        ? 'Consulta todas las ventas registradas por el equipo'
        : 'Consulta tus propias ventas registradas';

    modalDetalleVenta = new bootstrap.Modal(document.getElementById('modal-detalle-venta'));

    document.getElementById('historial-desde').value = fechaHaceDiasISO(30);
    document.getElementById('historial-hasta').value = fechaHoyISO();

    document.getElementById('historial-desde').addEventListener('change', () => cargarHistorial(0));
    document.getElementById('historial-hasta').addEventListener('change', () => cargarHistorial(0));

    await cargarHistorial(0);
});

async function cargarHistorial(pagina) {
    paginaActualHistorial = pagina;
    const tbody = document.getElementById('tabla-historial-body');
    const colspan = esAdministrador() ? 6 : 5;
    tbody.innerHTML = `<tr><td colspan="${colspan}"><div class="spinner-pos"></div></td></tr>`;

    try {
        const desde = document.getElementById('historial-desde').value;
        const hasta = document.getElementById('historial-hasta').value;
        const params = new URLSearchParams({ desde, hasta, pagina: String(pagina), tamanio: '10' });

        const datos = await apiFetch(`/ventas?${params.toString()}`);
        ventasCacheHistorial = datos.content;

        renderizarTablaHistorial(datos.content);
        renderizarPaginacion(
            document.getElementById('paginacion-historial'),
            { page: datos.number, totalPages: datos.totalPages },
            cargarHistorial
        );
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

function renderizarTablaHistorial(ventas) {
    const tbody = document.getElementById('tabla-historial-body');
    const esAdmin = esAdministrador();
    const colspan = esAdmin ? 6 : 5;

    if (ventas.length === 0) {
        tbody.innerHTML = `<tr><td colspan="${colspan}"><div class="estado-vacio"><p>No hay ventas registradas en este rango de fechas</p></div></td></tr>`;
        return;
    }

    tbody.innerHTML = ventas.map(v => `
        <tr>
            <td><code>#${String(v.id).padStart(6, '0')}</code></td>
            <td>${formatearFechaHora(v.fechaHora)}</td>
            ${esAdmin ? `<td>${escaparHtmlH(v.vendedorNombre)}</td>` : ''}
            <td>${escaparHtmlH(v.tipoPagoNombre)}</td>
            <td><strong>${formatearMoneda(v.total)}</strong></td>
            <td>
                <div class="d-flex gap-1">
                    <button class="btn btn-sm btn-pos-secundario" onclick="verDetalleVenta(${v.id})" title="Ver detalle">👁️</button>
                    <button class="btn btn-sm btn-pos-primario" onclick="descargarComprobanteHistorial(${v.id})" title="Descargar comprobante">⬇</button>
                </div>
            </td>
        </tr>
    `).join('');
}

function verDetalleVenta(ventaId) {
    const venta = ventasCacheHistorial.find(v => v.id === ventaId);
    if (!venta) return;

    document.getElementById('modal-detalle-titulo').textContent = `Venta #${String(venta.id).padStart(6, '0')}`;
    document.getElementById('detalle-vendedor').textContent = venta.vendedorNombre;
    document.getElementById('detalle-tipo-pago').textContent = venta.tipoPagoNombre;
    document.getElementById('detalle-fecha').textContent = formatearFechaHora(venta.fechaHora);
    document.getElementById('detalle-total').textContent = formatearMoneda(venta.total);

    document.getElementById('detalle-productos-body').innerHTML = venta.detalles.map(d => `
        <tr>
            <td>${escaparHtmlH(d.productoNombre)}</td>
            <td>${d.cantidad}</td>
            <td>${formatearMoneda(d.precio)}</td>
            <td>${formatearMoneda(d.subtotal)}</td>
        </tr>
    `).join('');

    document.getElementById('btn-descargar-comprobante-modal').onclick = () => descargarComprobanteHistorial(venta.id);

    modalDetalleVenta.show();
}

async function descargarComprobanteHistorial(ventaId) {
    try {
        await descargarPdf(`/ventas/${ventaId}/comprobante`, `comprobante-${String(ventaId).padStart(6, '0')}.pdf`);
    } catch (error) {
        mostrarToast('No se pudo descargar el comprobante', 'error');
    }
}

function escaparHtmlH(texto) {
    const div = document.createElement('div');
    div.textContent = texto == null ? '' : texto;
    return div.innerHTML;
}
