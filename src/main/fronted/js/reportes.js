/**
 * Módulo de Reportes.
 * - Sección superior: 4 gráficos fijos con Chart.js (ventas por mes, por tipo
 *   de pago, top 10 productos, ventas por categoría).
 * - Sección inferior: tabla dinámica que cambia de columnas según el tipo de
 *   reporte elegido, reutilizando los mismos endpoints con ?pdf=true para exportar.
 */

// Definición de cada tipo de reporte: endpoint, columnas de la tabla y si necesita rango de fechas
const DEFINICION_REPORTES = {
    'ventas-diarias': { titulo: 'Ventas diarias', endpoint: '/reportes/ventas-diarias', requiereFechas: true,
        columnas: [{ label: 'Fecha', key: 'periodo' }, { label: 'N° Ventas', key: 'cantidadVentas' }, { label: 'Total', key: 'total', money: true }] },
    'ventas-mensuales': { titulo: 'Ventas mensuales', endpoint: '/reportes/ventas-mensuales', requiereFechas: true,
        columnas: [{ label: 'Mes', key: 'periodo' }, { label: 'N° Ventas', key: 'cantidadVentas' }, { label: 'Total', key: 'total', money: true }] },
    'ventas-anuales': { titulo: 'Ventas anuales', endpoint: '/reportes/ventas-anuales', requiereFechas: true,
        columnas: [{ label: 'Año', key: 'periodo' }, { label: 'N° Ventas', key: 'cantidadVentas' }, { label: 'Total', key: 'total', money: true }] },
    'por-vendedor': { titulo: 'Ventas por vendedor', endpoint: '/reportes/por-vendedor', requiereFechas: true,
        columnas: [{ label: 'Vendedor', key: 'vendedor' }, { label: 'N° Ventas', key: 'cantidadVentas' }, { label: 'Total', key: 'total', money: true }] },
    'por-categoria': { titulo: 'Ventas por categoría', endpoint: '/reportes/por-categoria', requiereFechas: true,
        columnas: [{ label: 'Categoría', key: 'categoria' }, { label: 'Unidades vendidas', key: 'unidadesVendidas' }, { label: 'Total', key: 'total', money: true }] },
    'tipo-pago': { titulo: 'Ventas por tipo de pago', endpoint: '/reportes/tipo-pago', requiereFechas: true,
        columnas: [{ label: 'Método de pago', key: 'tipoPago' }, { label: 'N° Ventas', key: 'cantidadVentas' }, { label: 'Total', key: 'total', money: true }, { label: '% del total', key: 'porcentaje', sufijo: '%' }] },
    'productos-mas-vendidos': { titulo: 'Productos más vendidos', endpoint: '/reportes/productos-mas-vendidos', requiereFechas: true,
        columnas: [{ label: 'Producto', key: 'producto' }, { label: 'Unidades vendidas', key: 'unidadesVendidas' }, { label: 'Ingresos', key: 'totalIngresos', money: true }] },
    'productos-menos-vendidos': { titulo: 'Productos menos vendidos', endpoint: '/reportes/productos-menos-vendidos', requiereFechas: true,
        columnas: [{ label: 'Producto', key: 'producto' }, { label: 'Unidades vendidas', key: 'unidadesVendidas' }, { label: 'Ingresos', key: 'totalIngresos', money: true }] },
    'productos-sin-stock': { titulo: 'Productos sin stock', endpoint: '/reportes/productos-sin-stock', requiereFechas: false,
        columnas: [{ label: 'Producto', key: 'producto' }, { label: 'Código de barras', key: 'codigoBarras' }, { label: 'Stock', key: 'stock' }] },
    'productos-stock-bajo': { titulo: 'Productos con stock bajo', endpoint: '/reportes/productos-stock-bajo', requiereFechas: false,
        columnas: [{ label: 'Producto', key: 'producto' }, { label: 'Código de barras', key: 'codigoBarras' }, { label: 'Stock', key: 'stock' }] },
    'ingresos-diarios': { titulo: 'Ingresos diarios', endpoint: '/reportes/ingresos-diarios', requiereFechas: true,
        columnas: [{ label: 'Fecha', key: 'periodo' }, { label: 'N° Ventas', key: 'cantidadVentas' }, { label: 'Ingresos', key: 'total', money: true }] },
    'ingresos-mensuales': { titulo: 'Ingresos mensuales', endpoint: '/reportes/ingresos-mensuales', requiereFechas: true,
        columnas: [{ label: 'Mes', key: 'periodo' }, { label: 'N° Ventas', key: 'cantidadVentas' }, { label: 'Ingresos', key: 'total', money: true }] }
};

let filasReporteActual = [];
let paginaActualReporte = 0;
const FILAS_POR_PAGINA_REPORTE = 10;

document.addEventListener('DOMContentLoaded', async () => {
    const usuario = protegerPagina({ soloAdministrador: true });
    if (!usuario) return;

    // Precarga de filtros de fecha: último mes
    document.getElementById('graficos-desde').value = fechaHaceDiasISO(180);
    document.getElementById('graficos-hasta').value = fechaHoyISO();
    document.getElementById('reporte-desde').value = fechaHaceDiasISO(30);
    document.getElementById('reporte-hasta').value = fechaHoyISO();

    document.getElementById('btn-actualizar-graficos').addEventListener('click', cargarTodosLosGraficos);
    document.getElementById('btn-exportar-pdf').addEventListener('click', exportarReportePdf);

    // La tabla se regenera sola al cambiar el tipo de reporte o el rango de
    // fechas, sin necesidad de un botón "Generar" aparte.
    document.getElementById('select-tipo-reporte').addEventListener('change', () => {
        actualizarVisibilidadFiltroFechas();
        generarReporte();
    });
    document.getElementById('reporte-desde').addEventListener('change', generarReporte);
    document.getElementById('reporte-hasta').addEventListener('change', generarReporte);

    actualizarVisibilidadFiltroFechas();
    await cargarTodosLosGraficos();
    await generarReporte();
});

function actualizarVisibilidadFiltroFechas() {
    const definicion = DEFINICION_REPORTES[document.getElementById('select-tipo-reporte').value];
    document.getElementById('filtros-fecha-reporte').style.display = definicion.requiereFechas ? 'flex' : 'none';
}

// ============================== TABLA DINÁMICA (con paginación en el cliente) ==============================

async function generarReporte() {
    const tipo = document.getElementById('select-tipo-reporte').value;
    const definicion = DEFINICION_REPORTES[tipo];

    const thead = document.getElementById('tabla-reporte-head');
    const tbody = document.getElementById('tabla-reporte-body');

    thead.innerHTML = `<tr>${definicion.columnas.map(c => `<th>${c.label}</th>`).join('')}</tr>`;
    tbody.innerHTML = `<tr><td colspan="${definicion.columnas.length}"><div class="spinner-pos"></div></td></tr>`;
    document.getElementById('paginacion-reporte').innerHTML = '';

    try {
        const url = definicion.requiereFechas
            ? `${definicion.endpoint}?desde=${document.getElementById('reporte-desde').value}&hasta=${document.getElementById('reporte-hasta').value}`
            : definicion.endpoint;

        // Estos endpoints devuelven la lista completa (no paginada desde el
        // backend); como el volumen típico de estos reportes es acotado, la
        // paginación se resuelve del lado del cliente: se trae todo una vez
        // y se muestra de a 10 filas.
        filasReporteActual = await apiFetch(url);
        paginaActualReporte = 0;

        renderizarPaginaDeTabla();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

function renderizarPaginaDeTabla() {
    const tipo = document.getElementById('select-tipo-reporte').value;
    const definicion = DEFINICION_REPORTES[tipo];
    const tbody = document.getElementById('tabla-reporte-body');

    if (filasReporteActual.length === 0) {
        tbody.innerHTML = `<tr><td colspan="${definicion.columnas.length}"><div class="estado-vacio"><p>No hay datos para el rango seleccionado</p></div></td></tr>`;
        document.getElementById('paginacion-reporte').innerHTML = '';
        return;
    }

    const inicio = paginaActualReporte * FILAS_POR_PAGINA_REPORTE;
    const filasDeEstaPagina = filasReporteActual.slice(inicio, inicio + FILAS_POR_PAGINA_REPORTE);

    tbody.innerHTML = filasDeEstaPagina.map(fila => `
        <tr>${definicion.columnas.map(c => `<td>${formatearCelda(fila[c.key], c)}</td>`).join('')}</tr>
    `).join('');

    // Solo se muestra paginación si hay más de 10 filas (renderizarPaginacion
    // ya no dibuja nada si totalPages <= 1, así que es seguro llamarla siempre).
    const totalPages = Math.ceil(filasReporteActual.length / FILAS_POR_PAGINA_REPORTE);
    renderizarPaginacion(
        document.getElementById('paginacion-reporte'),
        { page: paginaActualReporte, totalPages },
        (nuevaPagina) => {
            paginaActualReporte = nuevaPagina;
            renderizarPaginaDeTabla();
        }
    );
}

function formatearCelda(valor, columna) {
    if (columna.money) return formatearMoneda(valor);
    if (columna.sufijo) return `${valor}${columna.sufijo}`;
    return valor;
}

async function exportarReportePdf() {
    const tipo = document.getElementById('select-tipo-reporte').value;
    const definicion = DEFINICION_REPORTES[tipo];

    try {
        const url = definicion.requiereFechas
            ? `${definicion.endpoint}?desde=${document.getElementById('reporte-desde').value}&hasta=${document.getElementById('reporte-hasta').value}&pdf=true`
            : `${definicion.endpoint}?pdf=true`;

        await descargarPdf(url, `${tipo}.pdf`);
        mostrarToast('Reporte exportado correctamente', 'exito');
    } catch (error) {
        mostrarToast('No se pudo exportar el reporte', 'error');
    }
}

// ============================== GRÁFICOS ==============================

let chartVentasMes, chartTipoPago, chartTopProductos, chartPorCategoria, chartPorVendedor;

async function cargarTodosLosGraficos() {
    const desde = document.getElementById('graficos-desde').value;
    const hasta = document.getElementById('graficos-hasta').value;

    await Promise.all([
        cargarGraficoVentasMes(desde, hasta),
        cargarGraficoTipoPagoReportes(desde, hasta),
        cargarGraficoTopProductos(desde, hasta),
        cargarGraficoPorCategoria(desde, hasta),
        cargarGraficoPorVendedor(desde, hasta)
    ]);
}

async function cargarGraficoVentasMes(desde, hasta) {
    try {
        const datos = await apiFetch(`/reportes/ventas-mensuales?desde=${desde}&hasta=${hasta}`);
        if (chartVentasMes) chartVentasMes.destroy();
        chartVentasMes = new Chart(document.getElementById('grafico-ventas-mes'), {
            type: 'line',
            data: {
                labels: datos.map(d => d.periodo),
                datasets: [{
                    label: 'Total (S/)',
                    data: datos.map(d => d.total),
                    borderColor: '#2F6F4E',
                    backgroundColor: 'rgba(47,111,78,0.12)',
                    tension: 0.3,
                    fill: true
                }]
            },
            options: { maintainAspectRatio: false, plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true } } }
        });
    } catch (error) { /* silencioso: el gráfico simplemente no se muestra */ }
}

async function cargarGraficoTipoPagoReportes(desde, hasta) {
    try {
        const datos = await apiFetch(`/reportes/tipo-pago?desde=${desde}&hasta=${hasta}`);
        if (chartTipoPago) chartTipoPago.destroy();

        const etiquetas = datos.map(d => d.tipoPago);

        chartTipoPago = new Chart(document.getElementById('grafico-tipo-pago-reportes'), {
            type: 'doughnut',
            data: {
                labels: etiquetas,
                datasets: [{
                    data: datos.map(d => d.total),
                    backgroundColor: coloresParaTiposPago(etiquetas),
                    borderWidth: 2,
                    borderColor: '#ffffff'
                }]
            },
            options: {
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false },
                    tooltip: { callbacks: { label: (ctx) => `${ctx.label}: ${formatearMoneda(ctx.parsed)}` } }
                }
            },
            plugins: [pluginIconosPago(etiquetas)]
        });

        renderizarLeyendaPagos(document.getElementById('leyenda-tipo-pago-reportes'), datos);
    } catch (error) { /* silencioso */ }
}

async function cargarGraficoTopProductos(desde, hasta) {
    try {
        const datos = await apiFetch(`/reportes/productos-mas-vendidos?desde=${desde}&hasta=${hasta}&limite=10`);
        if (chartTopProductos) chartTopProductos.destroy();
        chartTopProductos = new Chart(document.getElementById('grafico-top-productos'), {
            type: 'bar',
            data: {
                labels: datos.map(d => d.producto),
                datasets: [{ label: 'Unidades vendidas', data: datos.map(d => d.unidadesVendidas), backgroundColor: '#E8A33D', borderRadius: 6 }]
            },
            options: { maintainAspectRatio: false, indexAxis: 'y', plugins: { legend: { display: false } } }
        });
    } catch (error) { /* silencioso */ }
}

async function cargarGraficoPorCategoria(desde, hasta) {
    try {
        const datos = await apiFetch(`/reportes/por-categoria?desde=${desde}&hasta=${hasta}`);
        if (chartPorCategoria) chartPorCategoria.destroy();
        chartPorCategoria = new Chart(document.getElementById('grafico-por-categoria'), {
            type: 'bar',
            data: {
                labels: datos.map(d => d.categoria),
                datasets: [{ label: 'Total (S/)', data: datos.map(d => d.total), backgroundColor: '#2F6F4E', borderRadius: 6 }]
            },
            options: { maintainAspectRatio: false, plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true } } }
        });
    } catch (error) { /* silencioso */ }
}

async function cargarGraficoPorVendedor(desde, hasta) {
    try {
        const datos = await apiFetch(`/reportes/por-vendedor?desde=${desde}&hasta=${hasta}`);
        if (chartPorVendedor) chartPorVendedor.destroy();
        chartPorVendedor = new Chart(document.getElementById('grafico-por-vendedor'), {
            type: 'bar',
            data: {
                labels: datos.map(d => d.vendedor),
                datasets: [
                    {
                        label: 'Total vendido (S/)',
                        data: datos.map(d => d.total),
                        backgroundColor: '#E8A33D',
                        borderRadius: 6,
                        yAxisID: 'y'
                    },
                    {
                        label: 'N° de ventas',
                        data: datos.map(d => d.cantidadVentas),
                        backgroundColor: '#2F6F4E',
                        borderRadius: 6,
                        yAxisID: 'y1'
                    }
                ]
            },
            options: {
                maintainAspectRatio: false,
                plugins: {
                    legend: { position: 'bottom' },
                    tooltip: {
                        callbacks: {
                            label: (ctx) => ctx.dataset.yAxisID === 'y'
                                ? `${ctx.dataset.label}: ${formatearMoneda(ctx.parsed.y)}`
                                : `${ctx.dataset.label}: ${ctx.parsed.y}`
                        }
                    }
                },
                scales: {
                    y: { type: 'linear', position: 'left', beginAtZero: true, title: { display: true, text: 'Soles (S/)' } },
                    y1: { type: 'linear', position: 'right', beginAtZero: true, grid: { drawOnChartArea: false }, title: { display: true, text: 'N° de ventas' } }
                }
            }
        });
    } catch (error) { /* silencioso */ }
}
