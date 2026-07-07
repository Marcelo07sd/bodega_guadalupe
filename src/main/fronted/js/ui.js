/**
 * Utilidades de interfaz compartidas por todos los módulos: toasts,
 * formateo de moneda/fecha, y helpers para armar paginación.
 */

function mostrarToast(mensaje, tipo = 'info') {
    let contenedor = document.getElementById('toast-container');
    if (!contenedor) {
        contenedor = document.createElement('div');
        contenedor.id = 'toast-container';
        document.body.appendChild(contenedor);
    }

    const toast = document.createElement('div');
    const clase = tipo === 'exito' ? 'toast-pos--exito' : (tipo === 'error' ? 'toast-pos--error' : '');
    toast.className = 'toast-pos ' + clase;
    toast.textContent = mensaje;
    contenedor.appendChild(toast);

    setTimeout(() => toast.remove(), 3500);
}

function formatearMoneda(valor) {
    const numero = Number(valor || 0);
    return 'S/ ' + numero.toFixed(2);
}

function formatearFechaHora(isoString) {
    if (!isoString) return '-';
    const fecha = new Date(isoString);
    return fecha.toLocaleString('es-PE', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' });
}

function formatearFecha(isoString) {
    if (!isoString) return '-';
    const fecha = new Date(isoString);
    return fecha.toLocaleDateString('es-PE', { day: '2-digit', month: '2-digit', year: 'numeric' });
}

/** Devuelve la fecha de hoy en formato yyyy-MM-dd, usada para precargar filtros de fecha. */
function fechaHoyISO() {
    const hoy = new Date();
    return hoy.toISOString().split('T')[0];
}

/** Devuelve la fecha de hace N días en formato yyyy-MM-dd. */
function fechaHaceDiasISO(dias) {
    const fecha = new Date();
    fecha.setDate(fecha.getDate() - dias);
    return fecha.toISOString().split('T')[0];
}

/**
 * Renderiza controles de paginación estilo Bootstrap dentro de un contenedor.
 * @param {HTMLElement} contenedor
 * @param {{page: number, totalPages: number}} datosPagina - page es 0-indexado
 * @param {(nuevaPagina:number)=>void} onCambiarPagina
 */
function renderizarPaginacion(contenedor, datosPagina, onCambiarPagina) {
    const { page, totalPages } = datosPagina;
    contenedor.innerHTML = '';
    if (totalPages <= 1) return;

    const nav = document.createElement('nav');
    const ul = document.createElement('ul');
    ul.className = 'pagination pagination-sm mb-0';

    const crearItem = (etiqueta, paginaDestino, deshabilitado, activo) => {
        const li = document.createElement('li');
        li.className = 'page-item' + (deshabilitado ? ' disabled' : '') + (activo ? ' active' : '');
        const a = document.createElement('a');
        a.className = 'page-link';
        a.href = '#';
        a.textContent = etiqueta;
        a.addEventListener('click', (e) => {
            e.preventDefault();
            if (!deshabilitado && !activo) onCambiarPagina(paginaDestino);
        });
        li.appendChild(a);
        return li;
    };

    ul.appendChild(crearItem('Anterior', page - 1, page === 0, false));

    for (let i = 0; i < totalPages; i++) {
        ul.appendChild(crearItem(String(i + 1), i, false, i === page));
    }

    ul.appendChild(crearItem('Siguiente', page + 1, page >= totalPages - 1, false));

    nav.appendChild(ul);
    contenedor.appendChild(nav);
}

/** Muestra un spinner centrado dentro de un contenedor mientras se carga data. */
function mostrarCargando(contenedor) {
    contenedor.innerHTML = '<div class="spinner-pos"></div>';
}

function mostrarEstadoVacio(contenedor, mensaje = 'No se encontraron resultados') {
    contenedor.innerHTML = `
        <div class="estado-vacio">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="11" cy="11" r="7"/><path d="M21 21l-4.3-4.3"/></svg>
            <p>${mensaje}</p>
        </div>`;
}

/* ===================== Colores e íconos de métodos de pago =====================
 * Yape = morado (color real de marca), Plin = turquesa (color real de marca),
 * Efectivo = verde (convención universal para dinero). Los valores hex viven
 * como variables CSS en style.css (:root) para tener una sola fuente de verdad.
 */
function colorMetodoPago(nombre) {
    const raiz = getComputedStyle(document.documentElement);
    const clave = (nombre || '').toLowerCase();
    if (clave.includes('yape')) return raiz.getPropertyValue('--color-yape').trim();
    if (clave.includes('plin')) return raiz.getPropertyValue('--color-plin').trim();
    if (clave.includes('efectivo')) return raiz.getPropertyValue('--color-efectivo').trim();
    return '#6B7280';
}

function letraMetodoPago(nombre) {
    const clave = (nombre || '').toLowerCase();
    if (clave.includes('yape')) return 'Y';
    if (clave.includes('plin')) return 'P';
    if (clave.includes('efectivo')) return '$';
    return '?';
}

/** Construye el arreglo de colores de fondo para un gráfico de tipos de pago, en el mismo orden que las etiquetas. */
function coloresParaTiposPago(etiquetas) {
    return etiquetas.map(colorMetodoPago);
}

/**
 * Plugin de Chart.js que dibuja una letra identificadora (Y / P / $) centrada
 * dentro de cada porción de un gráfico de pastel/dona, usando el mismo orden
 * de las etiquetas del dataset. Se pasa como `plugins: [pluginIconosPago(etiquetas)]`
 * al crear el Chart.
 */
function pluginIconosPago(etiquetas) {
    return {
        id: 'iconosPago',
        afterDatasetsDraw(chart) {
            const { ctx } = chart;
            const meta = chart.getDatasetMeta(0);
            meta.data.forEach((arco, indice) => {
                const posicion = arco.tooltipPosition();
                ctx.save();
                ctx.font = '700 13px Inter, sans-serif';
                ctx.fillStyle = '#ffffff';
                ctx.textAlign = 'center';
                ctx.textBaseline = 'middle';
                ctx.fillText(letraMetodoPago(etiquetas[indice]), posicion.x, posicion.y);
                ctx.restore();
            });
        }
    };
}

/** Renderiza una leyenda propia (círculo de color + letra + nombre + monto) para gráficos de método de pago. */
function renderizarLeyendaPagos(contenedor, datos) {
    if (!contenedor) return;
    contenedor.innerHTML = datos.map(d => `
        <div class="leyenda-pagos__item">
            <span class="leyenda-pagos__icono" style="background:${colorMetodoPago(d.tipoPago)}">${letraMetodoPago(d.tipoPago)}</span>
            <span>${d.tipoPago}: ${formatearMoneda(d.total)}</span>
        </div>
    `).join('');
}
