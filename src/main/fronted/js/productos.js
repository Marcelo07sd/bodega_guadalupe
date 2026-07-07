/**
 * Módulo de Productos: listado paginado (server-side) con buscador,
 * y CRUD completo vía modal, incluyendo subida de imagen (multipart/form-data).
 */

let modalProducto;
let categoriasDisponibles = [];
let paginaActualProductos = 0;
let textoBusquedaActual = '';
let temporizadorBusqueda = null;
let usuarioActualProductos = null;

document.addEventListener('DOMContentLoaded', async () => {
    usuarioActualProductos = protegerPagina();
    if (!usuarioActualProductos) return;

    modalProducto = new bootstrap.Modal(document.getElementById('modal-producto'));

    await cargarCategoriasParaSelect();
    await cargarProductos(0);

    const btnNuevo = document.getElementById('btn-nuevo-producto');
    if (btnNuevo) btnNuevo.addEventListener('click', abrirModalNuevoProducto);

    document.getElementById('form-producto').addEventListener('submit', guardarProducto);

    document.getElementById('producto-imagen').addEventListener('change', previsualizarImagen);

    document.getElementById('buscador-productos').addEventListener('input', (e) => {
        clearTimeout(temporizadorBusqueda);
        temporizadorBusqueda = setTimeout(() => {
            textoBusquedaActual = e.target.value.trim();
            cargarProductos(0);
        }, 350);
    });

    document.getElementById('filtro-categoria').addEventListener('change', () => cargarProductos(0));
    document.getElementById('filtro-estado-stock').addEventListener('change', () => cargarProductos(0));
    document.getElementById('filtro-orden').addEventListener('change', () => cargarProductos(0));
});

async function cargarCategoriasParaSelect() {
    try {
        categoriasDisponibles = await apiFetch('/categorias');
        const select = document.getElementById('producto-categoria');
        select.innerHTML = categoriasDisponibles.map(c => `<option value="${c.id}">${escaparHtmlP(c.nombre)}</option>`).join('');

        const filtro = document.getElementById('filtro-categoria');
        filtro.innerHTML = '<option value="">Todas las categorías</option>' +
            categoriasDisponibles.map(c => `<option value="${c.id}">${escaparHtmlP(c.nombre)}</option>`).join('');
    } catch (error) {
        mostrarToast('No se pudieron cargar las categorías', 'error');
    }
}

async function cargarProductos(pagina) {
    paginaActualProductos = pagina;
    const tbody = document.getElementById('tabla-productos-body');
    tbody.innerHTML = '<tr><td colspan="6"><div class="spinner-pos"></div></td></tr>';

    try {
        const params = new URLSearchParams({ pagina: String(pagina), tamanio: '10' });
        if (textoBusquedaActual) params.set('buscar', textoBusquedaActual);

        const categoriaId = document.getElementById('filtro-categoria').value;
        if (categoriaId) params.set('categoriaId', categoriaId);

        const estadoStock = document.getElementById('filtro-estado-stock').value;
        if (estadoStock && estadoStock !== 'todos') params.set('estadoStock', estadoStock);

        const orden = document.getElementById('filtro-orden').value;
        if (orden) params.set('orden', orden);

        const datos = await apiFetch(`/productos?${params.toString()}`);
        renderizarTablaProductos(datos.content);
        renderizarPaginacion(
            document.getElementById('paginacion-productos'),
            { page: datos.number, totalPages: datos.totalPages },
            cargarProductos
        );
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

function renderizarTablaProductos(productos) {
    const tbody = document.getElementById('tabla-productos-body');
    const esAdmin = esAdministrador();

    if (productos.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6"><div class="estado-vacio"><p>No se encontraron productos</p></div></td></tr>`;
        return;
    }

    tbody.innerHTML = productos.map(p => `
        <tr>
            <td>
                <div class="celda-producto">
                    ${p.imagenUrl
                        ? `<img src="${p.imagenUrl}" alt="${escaparHtmlP(p.nombre)}">`
                        : `<div class="celda-producto__placeholder">📦</div>`}
                    <span>${escaparHtmlP(p.nombre)}</span>
                </div>
            </td>
            <td><code>${escaparHtmlP(p.codigoBarras)}</code></td>
            <td>${escaparHtmlP(p.categoriaNombre)}</td>
            <td>${formatearMoneda(p.precio)}</td>
            <td>${badgeStock(p.stock)}</td>
            ${esAdmin ? `
            <td>
                <div class="d-flex gap-1">
                    <button class="btn btn-sm btn-pos-secundario" onclick="abrirModalEditarProducto(${p.id})" title="Editar">✏️</button>
                    <button class="btn btn-sm btn-pos-peligro" onclick="confirmarEliminarProducto(${p.id}, '${escaparHtmlP(p.nombre)}')" title="Eliminar">🗑️</button>
                </div>
            </td>` : ''}
        </tr>
    `).join('');
}

function badgeStock(stock) {
    if (stock === 0) return `<span class="badge-pos badge-pos--peligro">Sin stock</span>`;
    if (stock <= 5) return `<span class="badge-pos badge-pos--alerta">${stock} unid. (bajo)</span>`;
    return `<span class="badge-pos badge-pos--exito">${stock} unid.</span>`;
}

function abrirModalNuevoProducto() {
    document.getElementById('modal-producto-titulo').textContent = 'Nuevo producto';
    document.getElementById('producto-id').value = '';
    document.getElementById('producto-codigo').value = '';
    document.getElementById('producto-nombre').value = '';
    document.getElementById('producto-descripcion').value = '';
    document.getElementById('producto-precio').value = '';
    document.getElementById('producto-stock').value = '';
    document.getElementById('producto-imagen').value = '';
    const preview = document.getElementById('producto-preview');
    preview.style.display = 'none';
    preview.src = '';
    modalProducto.show();
}

async function abrirModalEditarProducto(id) {
    try {
        const p = await apiFetch(`/productos/${id}`);
        document.getElementById('modal-producto-titulo').textContent = 'Editar producto';
        document.getElementById('producto-id').value = p.id;
        document.getElementById('producto-codigo').value = p.codigoBarras;
        document.getElementById('producto-categoria').value = p.categoriaId;
        document.getElementById('producto-nombre').value = p.nombre;
        document.getElementById('producto-descripcion').value = p.descripcion || '';
        document.getElementById('producto-precio').value = p.precio;
        document.getElementById('producto-stock').value = p.stock;
        document.getElementById('producto-imagen').value = '';

        const preview = document.getElementById('producto-preview');
        if (p.imagenUrl) {
            preview.src = p.imagenUrl;
            preview.style.display = 'block';
        } else {
            preview.style.display = 'none';
        }

        modalProducto.show();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

function previsualizarImagen(evento) {
    const archivo = evento.target.files[0];
    if (!archivo) return;

    const preview = document.getElementById('producto-preview');
    preview.src = URL.createObjectURL(archivo);
    preview.style.display = 'block';
}

async function guardarProducto(evento) {
    evento.preventDefault();

    const id = document.getElementById('producto-id').value;
    const request = {
        codigoBarras: document.getElementById('producto-codigo').value.trim(),
        nombre: document.getElementById('producto-nombre').value.trim(),
        descripcion: document.getElementById('producto-descripcion').value.trim(),
        precio: parseFloat(document.getElementById('producto-precio').value),
        stock: parseInt(document.getElementById('producto-stock').value, 10),
        categoriaId: parseInt(document.getElementById('producto-categoria').value, 10)
    };

    const formData = new FormData();
    formData.append('producto', new Blob([JSON.stringify(request)], { type: 'application/json' }));

    const archivoImagen = document.getElementById('producto-imagen').files[0];
    if (archivoImagen) {
        formData.append('imagen', archivoImagen);
    }

    try {
        if (id) {
            await apiFetch(`/productos/${id}`, { method: 'PUT', body: formData });
            mostrarToast('Producto actualizado correctamente', 'exito');
        } else {
            await apiFetch('/productos', { method: 'POST', body: formData });
            mostrarToast('Producto creado correctamente', 'exito');
        }
        modalProducto.hide();
        await cargarProductos(paginaActualProductos);
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

async function confirmarEliminarProducto(id, nombre) {
    if (!confirm(`¿Eliminar el producto "${nombre}"?`)) return;

    try {
        await apiFetch(`/productos/${id}`, { method: 'DELETE' });
        mostrarToast('Producto eliminado', 'exito');
        await cargarProductos(paginaActualProductos);
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

function escaparHtmlP(texto) {
    const div = document.createElement('div');
    div.textContent = texto == null ? '' : texto;
    return div.innerHTML;
}
