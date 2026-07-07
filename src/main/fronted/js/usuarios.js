/**
 * Módulo de Usuarios: CRUD completo. Al editar, la contraseña es opcional
 * (si se deja en blanco, el backend conserva la actual).
 */

let usuariosCache = [];
let modalUsuario;
let usuarioSesionActual = null;

document.addEventListener('DOMContentLoaded', async () => {
    usuarioSesionActual = protegerPagina({ soloAdministrador: true });
    if (!usuarioSesionActual) return;

    modalUsuario = new bootstrap.Modal(document.getElementById('modal-usuario'));

    await cargarUsuarios();

    document.getElementById('btn-nuevo-usuario').addEventListener('click', abrirModalNuevoUsuario);
    document.getElementById('form-usuario').addEventListener('submit', guardarUsuario);
    document.getElementById('buscador-usuarios').addEventListener('input', filtrarYRenderizarUsuarios);
});

async function cargarUsuarios() {
    const tbody = document.getElementById('tabla-usuarios-body');
    tbody.innerHTML = '<tr><td colspan="5"><div class="spinner-pos"></div></td></tr>';

    try {
        usuariosCache = await apiFetch('/usuarios');
        filtrarYRenderizarUsuarios();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

function filtrarYRenderizarUsuarios() {
    const texto = document.getElementById('buscador-usuarios').value.trim().toLowerCase();
    const filtrados = texto
        ? usuariosCache.filter(u => u.nombre.toLowerCase().includes(texto) || u.usuario.toLowerCase().includes(texto))
        : usuariosCache;
    renderizarTablaUsuarios(filtrados);
}

function renderizarTablaUsuarios(usuarios) {
    const tbody = document.getElementById('tabla-usuarios-body');

    if (usuarios.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5"><div class="estado-vacio"><p>No hay usuarios registrados</p></div></td></tr>';
        return;
    }

    tbody.innerHTML = usuarios.map(u => `
        <tr>
            <td><strong>${escaparHtmlU(u.nombre)}</strong></td>
            <td>${escaparHtmlU(u.usuario)}</td>
            <td><span class="badge-pos ${u.rol === 'ADMINISTRADOR' ? 'badge-pos--exito' : 'badge-pos--neutro'}">${u.rol === 'ADMINISTRADOR' ? 'Administrador' : 'Vendedor'}</span></td>
            <td><span class="badge-pos ${u.activo ? 'badge-pos--exito' : 'badge-pos--peligro'}">${u.activo ? 'Activo' : 'Inactivo'}</span></td>
            <td>
                <div class="d-flex gap-1">
                    <button class="btn btn-sm btn-pos-secundario" onclick="abrirModalEditarUsuario(${u.id})" title="Editar">✏️</button>
                    ${u.activo ? `<button class="btn btn-sm btn-pos-peligro" onclick="confirmarEliminarUsuario(${u.id}, '${escaparHtmlU(u.nombre)}')" title="Desactivar">🗑️</button>` : ''}
                </div>
            </td>
        </tr>
    `).join('');
}

function abrirModalNuevoUsuario() {
    document.getElementById('modal-usuario-titulo').textContent = 'Nuevo usuario';
    document.getElementById('usuario-id').value = '';
    document.getElementById('usuario-nombre').value = '';
    document.getElementById('usuario-usuario').value = '';
    document.getElementById('usuario-password').value = '';
    document.getElementById('usuario-password').required = true;
    document.getElementById('ayuda-password').textContent = 'Obligatoria al crear un usuario nuevo.';
    document.getElementById('usuario-rol').value = 'VENDEDOR';
    modalUsuario.show();
}

function abrirModalEditarUsuario(id) {
    const usuario = usuariosCache.find(u => u.id === id);
    if (!usuario) return;

    document.getElementById('modal-usuario-titulo').textContent = 'Editar usuario';
    document.getElementById('usuario-id').value = usuario.id;
    document.getElementById('usuario-nombre').value = usuario.nombre;
    document.getElementById('usuario-usuario').value = usuario.usuario;
    document.getElementById('usuario-password').value = '';
    document.getElementById('usuario-password').required = false;
    document.getElementById('ayuda-password').textContent = 'Deja este campo en blanco para mantener la contraseña actual.';
    document.getElementById('usuario-rol').value = usuario.rol;
    modalUsuario.show();
}

async function guardarUsuario(evento) {
    evento.preventDefault();

    const id = document.getElementById('usuario-id').value;
    const payload = {
        nombre: document.getElementById('usuario-nombre').value.trim(),
        usuario: document.getElementById('usuario-usuario').value.trim(),
        password: document.getElementById('usuario-password').value,
        rol: document.getElementById('usuario-rol').value
    };

    try {
        if (id) {
            await apiFetch(`/usuarios/${id}`, { method: 'PUT', body: payload });
            mostrarToast('Usuario actualizado correctamente', 'exito');
        } else {
            await apiFetch('/usuarios', { method: 'POST', body: payload });
            mostrarToast('Usuario creado correctamente', 'exito');
        }
        modalUsuario.hide();
        await cargarUsuarios();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

async function confirmarEliminarUsuario(id, nombre) {
    if (!confirm(`¿Desactivar al usuario "${nombre}"? No podrá iniciar sesión, pero su historial de ventas se conserva.`)) return;

    try {
        await apiFetch(`/usuarios/${id}`, { method: 'DELETE' });
        mostrarToast('Usuario desactivado', 'exito');
        await cargarUsuarios();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

function escaparHtmlU(texto) {
    const div = document.createElement('div');
    div.textContent = texto == null ? '' : texto;
    return div.innerHTML;
}
