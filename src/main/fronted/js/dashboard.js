/**
 * Lógica del Dashboard administrativo: carga los indicadores (/api/dashboard)
 * y dos gráficos con Chart.js (ventas de la semana y ventas por tipo de pago).
 */

document.addEventListener('DOMContentLoaded', async () => {
    const usuario = protegerPagina({ soloAdministrador: true });
    if (!usuario) return;

    await cargarIndicadores();
    await cargarGraficoVentasSemana();
    await cargarGraficoTipoPago();
});

async function cargarIndicadores() {
    const contenedor = document.getElementById('kpis-contenedor');
    mostrarCargando(contenedor);

    try {
        const datos = await apiFetch('/dashboard');

        contenedor.innerHTML = `
            ${tarjetaKpi('Total de productos', datos.totalProductos, iconoCaja(), false)}
            ${tarjetaKpi('Productos con stock bajo', datos.productosStockBajo, iconoAlerta(), true)}
            ${tarjetaKpi('Ventas del día', datos.ventasDelDia, iconoTicket(), false)}
            ${tarjetaKpi('Ingresos del día', formatearMoneda(datos.ingresosDelDia), iconoMoneda(), false)}
            ${tarjetaKpi('Ventas del mes', datos.ventasDelMes, iconoTicket(), false)}
            ${tarjetaKpi('Ingresos del mes', formatearMoneda(datos.ingresosDelMes), iconoMoneda(), false)}
        `;
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

function tarjetaKpi(etiqueta, valor, icono, esAlerta) {
    return `
        <div class="kpi ${esAlerta ? 'kpi--alerta' : ''}">
            <div class="kpi__icono">${icono}</div>
            <div class="kpi__valor">${valor}</div>
            <div class="kpi__etiqueta">${etiqueta}</div>
        </div>`;
}

async function cargarGraficoVentasSemana() {
    try {
        const desde = fechaHaceDiasISO(6);
        const hasta = fechaHoyISO();
        const datos = await apiFetch(`/reportes/ventas-diarias?desde=${desde}&hasta=${hasta}`);

        const etiquetas = datos.map(d => formatearFecha(d.periodo + 'T00:00:00'));
        const valores = datos.map(d => d.total);

        new Chart(document.getElementById('grafico-ventas-semana'), {
            type: 'bar',
            data: {
                labels: etiquetas,
                datasets: [{
                    label: 'Ventas (S/)',
                    data: valores,
                    backgroundColor: '#2F6F4E',
                    borderRadius: 6,
                    maxBarThickness: 42
                }]
            },
            options: {
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false },
                    tooltip: { callbacks: { label: (ctx) => formatearMoneda(ctx.parsed.y) } }
                },
                scales: { y: { beginAtZero: true } }
            }
        });
    } catch (error) {
        mostrarToast('No se pudo cargar el gráfico de ventas', 'error');
    }
}

async function cargarGraficoTipoPago() {
    try {
        const hoy = new Date();
        const desde = new Date(hoy.getFullYear(), hoy.getMonth(), 1).toISOString().split('T')[0];
        const hasta = fechaHoyISO();
        const datos = await apiFetch(`/reportes/tipo-pago?desde=${desde}&hasta=${hasta}`);

        const etiquetas = datos.map(d => d.tipoPago);
        const valores = datos.map(d => d.total);

        new Chart(document.getElementById('grafico-tipo-pago'), {
            type: 'doughnut',
            data: {
                labels: etiquetas,
                datasets: [{
                    data: valores,
                    backgroundColor: coloresParaTiposPago(etiquetas),
                    borderWidth: 2,
                    borderColor: '#ffffff'
                }]
            },
            options: {
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false }, // se reemplaza por la leyenda propia con íconos
                    tooltip: { callbacks: { label: (ctx) => `${ctx.label}: ${formatearMoneda(ctx.parsed)}` } }
                }
            },
            plugins: [pluginIconosPago(etiquetas)]
        });

        renderizarLeyendaPagos(document.getElementById('leyenda-tipo-pago'), datos);
    } catch (error) {
        mostrarToast('No se pudo cargar el gráfico de métodos de pago', 'error');
    }
}

function iconoCaja() { return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M21 8l-9-5-9 5 9 5 9-5z"/><path d="M3 8v8l9 5 9-5V8"/></svg>'; }
function iconoAlerta() { return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M12 9v4"/><path d="M12 17h.01"/><path d="M10.3 3.9L1.8 18a2 2 0 0 0 1.7 3h17a2 2 0 0 0 1.7-3L13.7 3.9a2 2 0 0 0-3.4 0z"/></svg>'; }
function iconoTicket() { return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="9" cy="20" r="1.4"/><circle cx="18" cy="20" r="1.4"/><path d="M2 3h2l2.6 12.6a2 2 0 0 0 2 1.6h8.8a2 2 0 0 0 2-1.6L21 7H6"/></svg>'; }
function iconoMoneda() { return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="12" r="9"/><path d="M12 7v10M9.5 9.5c0-1.4 1.1-2.5 2.5-2.5s2.5 .9 2.5 2c0 3-5 1.5-5 4.5 0 1.1 1.1 2 2.5 2s2.5-1.1 2.5-2.5"/></svg>'; }
