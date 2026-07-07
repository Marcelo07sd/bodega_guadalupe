/**
 * Módulo de Categorías: listado con buscador (filtro en cliente, ya que
 * el backend devuelve todas las categorías de una vez) y CRUD vía modal.
 */

let categoriasCache = [];
let modalCategoria;

document.addEventListener('DOMContentLoaded', async () => {
    const usuario = protegerPagina();
    if (!usuario) return;

    modalCategoria = new bootstrap.Modal(document.getElementById('modal-categoria'));

    await cargarCategorias();

    // El botón "Nueva categoría" tiene [data-solo-admin]: si el usuario es
    // vendedor, protegerPagina() ya lo eliminó del DOM, así que puede no existir.
    const btnNueva = document.getElementById('btn-nueva-categoria');
    if (btnNueva) btnNueva.addEventListener('click', abrirModalNueva);

    document.getElementById('form-categoria').addEventListener('submit', guardarCategoria);
    document.getElementById('buscador-categorias').addEventListener('input', filtrarYRenderizar);
});

async function cargarCategorias() {
    const tbody = document.getElementById('tabla-categorias-body');
    tbody.innerHTML = '<tr><td colspan="4"><div class="spinner-pos"></div></td></tr>';

    try {
        categoriasCache = await apiFetch('/categorias');
        filtrarYRenderizar();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

function filtrarYRenderizar() {
    const texto = document.getElementById('buscador-categorias').value.trim().toLowerCase();
    const filtradas = texto
        ? categoriasCache.filter(c => c.nombre.toLowerCase().includes(texto))
        : categoriasCache;

    renderizarTabla(filtradas);
}

function renderizarTabla(categorias) {
    const tbody = document.getElementById('tabla-categorias-body');
    const esAdmin = esAdministrador();

    if (categorias.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4"><div class="estado-vacio"><p>No hay categorías registradas</p></div></td></tr>';
        return;
    }

    tbody.innerHTML = categorias.map(c => `
        <tr>
            <td><strong>${escaparHtml(c.nombre)}</strong></td>
            <td class="text-muted">${escaparHtml(c.descripcion || '-')}</td>
            <td><span class="badge-pos ${c.cantidadProductos > 0 ? 'badge-pos--exito' : 'badge-pos--neutro'}">${c.cantidadProductos ?? 0}</span></td>
            ${esAdmin ? `
            <td>
                <div class="d-flex gap-1">
                    <button class="btn btn-sm btn-pos-secundario" onclick="abrirModalEditar(${c.id})" title="Editar">✏️</button>
                    <button class="btn btn-sm btn-pos-peligro" onclick="confirmarEliminar(${c.id}, '${escaparHtml(c.nombre)}')" title="Eliminar">🗑️</button>
                </div>
            </td>` : ''}
        </tr>
    `).join('');
}

function abrirModalNueva() {
    document.getElementById('modal-categoria-titulo').textContent = 'Nueva categoría';
    document.getElementById('categoria-id').value = '';
    document.getElementById('categoria-nombre').value = '';
    document.getElementById('categoria-descripcion').value = '';
    modalCategoria.show();
}

function abrirModalEditar(id) {
    const categoria = categoriasCache.find(c => c.id === id);
    if (!categoria) return;

    document.getElementById('modal-categoria-titulo').textContent = 'Editar categoría';
    document.getElementById('categoria-id').value = categoria.id;
    document.getElementById('categoria-nombre').value = categoria.nombre;
    document.getElementById('categoria-descripcion').value = categoria.descripcion || '';
    modalCategoria.show();
}

async function guardarCategoria(evento) {
    evento.preventDefault();

    const id = document.getElementById('categoria-id').value;
    const payload = {
        nombre: document.getElementById('categoria-nombre').value.trim(),
        descripcion: document.getElementById('categoria-descripcion').value.trim()
    };

    try {
        if (id) {
            await apiFetch(`/categorias/${id}`, { method: 'PUT', body: payload });
            mostrarToast('Categoría actualizada correctamente', 'exito');
        } else {
            await apiFetch('/categorias', { method: 'POST', body: payload });
            mostrarToast('Categoría creada correctamente', 'exito');
        }
        modalCategoria.hide();
        await cargarCategorias();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

async function confirmarEliminar(id, nombre) {
    if (!confirm(`¿Eliminar la categoría "${nombre}"? Esta acción no se puede deshacer.`)) return;

    try {
        await apiFetch(`/categorias/${id}`, { method: 'DELETE' });
        mostrarToast('Categoría eliminada', 'exito');
        await cargarCategorias();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

function escaparHtml(texto) {
    const div = document.createElement('div');
    div.textContent = texto;
    return div.innerHTML;
}
