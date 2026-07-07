/**
 * Lógica de la página de login.
 * Si ya hay una sesión activa, redirige directamente al dashboard/ventas.
 */

(function inicializar() {
    const usuario = obtenerUsuarioSesion();
    if (usuario) {
        window.location.href = usuario.rol === 'ADMINISTRADOR' ? 'dashboard.html' : 'ventas.html';
    }
})();

const formLogin = document.getElementById('form-login');
const btnLogin = document.getElementById('btn-login');
const divError = document.getElementById('login-error');

formLogin.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    ocultarError();

    const usuario = document.getElementById('usuario').value.trim();
    const password = document.getElementById('password').value;

    if (!usuario || !password) {
        mostrarError('Ingresa tu usuario y contraseña.');
        return;
    }

    btnLogin.disabled = true;
    btnLogin.textContent = 'Ingresando...';

    try {
        const respuesta = await apiFetch('/auth/login', {
            method: 'POST',
            body: { usuario, password }
        });

        guardarSesion(respuesta);
        window.location.href = respuesta.rol === 'ADMINISTRADOR' ? 'dashboard.html' : 'ventas.html';
    } catch (error) {
        mostrarError(error.message || 'Usuario o contraseña incorrectos');
    } finally {
        btnLogin.disabled = false;
        btnLogin.textContent = 'Ingresar';
    }
});

function mostrarError(mensaje) {
    divError.textContent = mensaje;
    divError.hidden = false;
}

function ocultarError() {
    divError.hidden = true;
}
