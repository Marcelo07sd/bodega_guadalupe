/**
 * Módulo de Ventas (pantalla de punto de venta).
 * - La lectora USB actúa como teclado: al escanear, el código llega al input
 *   y dispara un Enter automáticamente, por lo que basta con escuchar 'keydown'.
 * - El carrito se mantiene en memoria (array de líneas) hasta finalizar la venta.
 * - Al finalizar, se registra la venta (POST /api/ventas) y se descarga el
 *   comprobante en PDF automáticamente.
 */

let carrito = []; // [{ productoId, nombre, imagenUrl, precio, cantidad, stockDisponible }]
let tiposPagoDisponibles = [];

document.addEventListener('DOMContentLoaded', async () => {
    const usuario = protegerPagina();
    if (!usuario) return;

    await cargarTiposPago();

    const inputCodigo = document.getElementById('input-codigo-barras');
    inputCodigo.addEventListener('keydown', async (evento) => {
        if (evento.key === 'Enter') {
            evento.preventDefault();
            const codigo = inputCodigo.value.trim();
            if (codigo) {
                await agregarProductoPorCodigo(codigo);
                inputCodigo.value = '';
            }
        }
    });
    inputCodigo.focus();

    const inputBuscar = document.getElementById('input-buscar-producto');
    let temporizador = null;
    inputBuscar.addEventListener('input', () => {
        clearTimeout(temporizador);
        const texto = inputBuscar.value.trim();
        if (!texto) {
            document.getElementById('resultados-busqueda').innerHTML = '';
            return;
        }
        temporizador = setTimeout(() => buscarProductosManual(texto), 300);
    });

    document.getElementById('btn-finalizar-venta').addEventListener('click', finalizarVenta);
    document.getElementById('btn-vaciar-carrito').addEventListener('click', () => {
        if (carrito.length === 0) return;
        if (confirm('¿Vaciar todo el carrito?')) {
            carrito = [];
            renderizarCarrito();
        }
    });
});

async function cargarTiposPago() {
    try {
        tiposPagoDisponibles = await apiFetch('/tipos-pago');
        const select = document.getElementById('select-tipo-pago');
        select.innerHTML = tiposPagoDisponibles.map(tp => `<option value="${tp.id}">${tp.nombre}</option>`).join('');
    } catch (error) {
        mostrarToast('No se pudieron cargar los métodos de pago', 'error');
    }
}

async function agregarProductoPorCodigo(codigo) {
    try {
        const producto = await apiFetch(`/productos/codigo-barras/${encodeURIComponent(codigo)}`);
        agregarAlCarrito(producto);
    } catch (error) {
        mostrarToast(`Producto no encontrado para el código "${codigo}"`, 'error');
    }
}

async function buscarProductosManual(texto) {
    const contenedor = document.getElementById('resultados-busqueda');
    try {
        const datos = await apiFetch(`/productos?buscar=${encodeURIComponent(texto)}&pagina=0&tamanio=6`);
        if (datos.content.length === 0) {
            contenedor.innerHTML = `<div class="list-group-item text-muted small">Sin resultados</div>`;
            return;
        }
        contenedor.innerHTML = datos.content.map(p => `
            <button type="button" class="list-group-item list-group-item-action d-flex justify-content-between align-items-center"
                    onclick='seleccionarProductoBusqueda(${JSON.stringify(p).replace(/'/g, "&apos;")})'>
                <span>${escaparHtmlV(p.nombre)}</span>
                <span class="text-muted small">${formatearMoneda(p.precio)} · stock ${p.stock}</span>
            </button>
        `).join('');
    } catch (error) {
        contenedor.innerHTML = '';
    }
}

function seleccionarProductoBusqueda(producto) {
    agregarAlCarrito(producto);
    document.getElementById('input-buscar-producto').value = '';
    document.getElementById('resultados-busqueda').innerHTML = '';
}

function agregarAlCarrito(producto) {
    if (producto.stock <= 0) {
        mostrarToast(`"${producto.nombre}" no tiene stock disponible`, 'error');
        return;
    }

    const lineaExistente = carrito.find(l => l.productoId === producto.id);

    if (lineaExistente) {
        if (lineaExistente.cantidad + 1 > producto.stock) {
            mostrarToast(`Stock máximo alcanzado para "${producto.nombre}"`, 'error');
            return;
        }
        lineaExistente.cantidad += 1;
    } else {
        carrito.push({
            productoId: producto.id,
            nombre: producto.nombre,
            imagenUrl: producto.imagenUrl,
            precio: producto.precio,
            cantidad: 1,
            stockDisponible: producto.stock
        });
    }

    renderizarCarrito();
}

function cambiarCantidad(productoId, delta) {
    const linea = carrito.find(l => l.productoId === productoId);
    if (!linea) return;

    const nuevaCantidad = linea.cantidad + delta;

    if (nuevaCantidad <= 0) {
        carrito = carrito.filter(l => l.productoId !== productoId);
    } else if (nuevaCantidad > linea.stockDisponible) {
        mostrarToast(`Stock máximo alcanzado para "${linea.nombre}"`, 'error');
        return;
    } else {
        linea.cantidad = nuevaCantidad;
    }

    renderizarCarrito();
}

function quitarDelCarrito(productoId) {
    carrito = carrito.filter(l => l.productoId !== productoId);
    renderizarCarrito();
}

function renderizarCarrito() {
    const contenedor = document.getElementById('carrito-contenedor');
    const btnFinalizar = document.getElementById('btn-finalizar-venta');

    if (carrito.length === 0) {
        contenedor.innerHTML = `
            <div class="estado-vacio">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="9" cy="20" r="1.4"/><circle cx="18" cy="20" r="1.4"/><path d="M2 3h2l2.6 12.6a2 2 0 0 0 2 1.6h8.8a2 2 0 0 0 2-1.6L21 7H6"/></svg>
                <p>El carrito está vacío. Escanea un producto para empezar.</p>
            </div>`;
        actualizarResumen(0, 0);
        btnFinalizar.disabled = true;
        return;
    }

    contenedor.innerHTML = carrito.map(linea => {
        const subtotal = linea.precio * linea.cantidad;
        const restante = linea.stockDisponible - linea.cantidad;
        return `
            <div class="carrito-item">
                ${linea.imagenUrl
                    ? `<img src="${linea.imagenUrl}" alt="${escaparHtmlV(linea.nombre)}">`
                    : `<div class="carrito-item__placeholder">📦</div>`}
                <div class="carrito-item__info">
                    <div class="carrito-item__nombre">${escaparHtmlV(linea.nombre)}</div>
                    <div class="carrito-item__precio">${formatearMoneda(linea.precio)} c/u · quedan ${restante} en stock</div>
                </div>
                <div class="carrito-item__cantidad">
                    <button type="button" onclick="cambiarCantidad(${linea.productoId}, -1)">−</button>
                    <span>${linea.cantidad}</span>
                    <button type="button" onclick="cambiarCantidad(${linea.productoId}, 1)">+</button>
                </div>
                <div class="carrito-item__subtotal">${formatearMoneda(subtotal)}</div>
                <button type="button" class="btn btn-sm text-danger" onclick="quitarDelCarrito(${linea.productoId})" title="Quitar">✕</button>
            </div>`;
    }).join('');

    const totalItems = carrito.reduce((acc, l) => acc + l.cantidad, 0);
    const total = carrito.reduce((acc, l) => acc + l.precio * l.cantidad, 0);
    actualizarResumen(totalItems, total);
    btnFinalizar.disabled = false;
}

function actualizarResumen(totalItems, total) {
    document.getElementById('cantidad-items-label').textContent =
        totalItems === 1 ? '1 producto' : `${totalItems} productos`;
    document.getElementById('total-venta').textContent = formatearMoneda(total);
}

async function finalizarVenta() {
    if (carrito.length === 0) return;

    const btn = document.getElementById('btn-finalizar-venta');
    btn.disabled = true;
    btn.textContent = 'Procesando...';

    const request = {
        tipoPagoId: parseInt(document.getElementById('select-tipo-pago').value, 10),
        items: carrito.map(l => ({ productoId: l.productoId, cantidad: l.cantidad }))
    };

    try {
        const venta = await apiFetch('/ventas', { method: 'POST', body: request });

        mostrarToast('Venta registrada correctamente. Descargando comprobante...', 'exito');

        // Descarga automática del comprobante PDF al finalizar la venta
        await descargarPdf(`/ventas/${venta.id}/comprobante`, `comprobante-${String(venta.id).padStart(6, '0')}.pdf`);

        carrito = [];
        renderizarCarrito();
        document.getElementById('input-codigo-barras').focus();
    } catch (error) {
        mostrarToast(error.message || 'No se pudo registrar la venta', 'error');
    } finally {
        btn.disabled = false;
        btn.textContent = 'Finalizar venta';
    }
}

function escaparHtmlV(texto) {
    const div = document.createElement('div');
    div.textContent = texto == null ? '' : texto;
    return div.innerHTML;
}
