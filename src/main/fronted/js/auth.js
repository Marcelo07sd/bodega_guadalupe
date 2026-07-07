/**
 * Utilidades de autenticación.
 *
 * Diseño (localStorage + seguridad):
 * - La sesión se guarda en localStorage (no sessionStorage), por lo que se
 *   comparte entre pestañas del mismo navegador: iniciar sesión en una
 *   pestaña y abrir otra (incluso con clic central / "abrir en pestaña
 *   nueva") ya no vuelve a pedir credenciales.
 * - Para compensar que localStorage no expira solo al cerrar la pestaña,
 *   se implementa un cierre de sesión automático por inactividad: si no hay
 *   ninguna interacción del usuario (clic, tecla, scroll, movimiento del
 *   mouse) durante INACTIVIDAD_LIMITE_MS, la sesión se cierra sola.
 * - Cierre de sesión sincronizado entre pestañas: si el usuario cierra
 *   sesión en una pestaña, las demás pestañas abiertas del sistema lo
 *   detectan automáticamente (evento 'storage') y también redirigen a login,
 *   evitando que quede una pestaña "viva" con una sesión que ya no existe.
 * - El JWT en sí también expira del lado del servidor a las 8 horas
 *   (app.jwt.expiration-ms en el backend), independientemente de esto.
 */

const CLAVE_TOKEN = 'pos_token';
const CLAVE_USUARIO = 'pos_usuario';
const CLAVE_ULTIMA_ACTIVIDAD = 'pos_ultima_actividad';

// Tiempo de inactividad antes de cerrar sesión automáticamente (15 minutos)
const INACTIVIDAD_LIMITE_MS = 15 * 60 * 1000;

function guardarSesion(loginResponse) {
    localStorage.setItem(CLAVE_TOKEN, loginResponse.token);
    localStorage.setItem(CLAVE_USUARIO, JSON.stringify({
        id: loginResponse.id,
        nombre: loginResponse.nombre,
        usuario: loginResponse.usuario,
        rol: loginResponse.rol
    }));
    registrarActividad();
}

function obtenerUsuarioSesion() {
    const datos = localStorage.getItem(CLAVE_USUARIO);
    return datos ? JSON.parse(datos) : null;
}

function esAdministrador() {
    const usuario = obtenerUsuarioSesion();
    return usuario && usuario.rol === 'ADMINISTRADOR';
}

function cerrarSesion() {
    localStorage.removeItem(CLAVE_TOKEN);
    localStorage.removeItem(CLAVE_USUARIO);
    localStorage.removeItem(CLAVE_ULTIMA_ACTIVIDAD);
    window.location.href = 'login.html';
}

/**
 * Debe llamarse al inicio de cada página protegida.
 * Si no hay sesión, redirige al login. Si la página requiere rol ADMINISTRADOR
 * y el usuario es VENDEDOR, redirige a ventas.html.
 */
function protegerPagina({ soloAdministrador = false } = {}) {
    const usuario = obtenerUsuarioSesion();
    const token = localStorage.getItem(CLAVE_TOKEN);

    if (!usuario || !token) {
        window.location.href = 'login.html';
        return null;
    }

    if (soloAdministrador && usuario.rol !== 'ADMINISTRADOR') {
        window.location.href = 'ventas.html';
        return null;
    }

    pintarUsuarioEnSidebar(usuario);
    iniciarControlDeInactividad();
    escucharCierreDeSesionEnOtrasPestanas();

    return usuario;
}

function pintarUsuarioEnSidebar(usuario) {
    const nombreEl = document.getElementById('sidebar-usuario-nombre');
    const rolEl = document.getElementById('sidebar-usuario-rol');
    const avatarEl = document.getElementById('sidebar-usuario-avatar');

    if (nombreEl) nombreEl.textContent = usuario.nombre;
    if (rolEl) rolEl.textContent = usuario.rol === 'ADMINISTRADOR' ? 'Administrador' : 'Vendedor';
    if (avatarEl) avatarEl.textContent = usuario.nombre.trim().charAt(0).toUpperCase();

    // Oculta del sidebar los enlaces exclusivos de administrador si el usuario es vendedor
    if (usuario.rol !== 'ADMINISTRADOR') {
        document.querySelectorAll('[data-solo-admin]').forEach(el => el.remove());
    }
}

// ============================== Inactividad ==============================

function registrarActividad() {
    localStorage.setItem(CLAVE_ULTIMA_ACTIVIDAD, String(Date.now()));
}

/**
 * Arranca el temporizador de inactividad para la pestaña actual:
 * - Escucha eventos de interacción del usuario para "resetear el reloj".
 * - Cada 30s revisa si ya pasó el límite de inactividad; si es así, cierra sesión.
 * Como CLAVE_ULTIMA_ACTIVIDAD vive en localStorage, la actividad en
 * CUALQUIER pestaña cuenta como actividad para todas (comportamiento esperado:
 * si estás trabajando en una pestaña, las demás no deben cerrar sesión solas).
 */
function iniciarControlDeInactividad() {
    if (window.__controlInactividadActivo) return; // evita registrar el intervalo más de una vez por pestaña
    window.__controlInactividadActivo = true;

    registrarActividad();

    const eventosDeActividad = ['click', 'keydown', 'mousemove', 'scroll', 'touchstart'];
    let ultimoRegistro = 0;

    eventosDeActividad.forEach(evento => {
        document.addEventListener(evento, () => {
            // Throttle: como mucho una escritura a localStorage cada 5s,
            // para no golpear el storage en cada micro-movimiento del mouse
            const ahora = Date.now();
            if (ahora - ultimoRegistro > 5000) {
                ultimoRegistro = ahora;
                registrarActividad();
            }
        }, { passive: true });
    });

    setInterval(() => {
        const ultimaActividad = Number(localStorage.getItem(CLAVE_ULTIMA_ACTIVIDAD) || 0);
        const inactivoPorMs = Date.now() - ultimaActividad;

        if (inactivoPorMs > INACTIVIDAD_LIMITE_MS) {
            alert('Tu sesión se cerró automáticamente por inactividad.');
            cerrarSesion();
        }
    }, 30 * 1000);
}

// ============================== Sincronización entre pestañas ==============================

/**
 * Si el usuario cierra sesión en OTRA pestaña (o el token se limpia por
 * cualquier motivo), esta pestaña lo detecta vía el evento 'storage' del
 * navegador (se dispara en todas las pestañas del mismo origen excepto en
 * la que hizo el cambio) y redirige a login para no dejar una sesión
 * "fantasma" abierta.
 */
function escucharCierreDeSesionEnOtrasPestanas() {
    if (window.__escuchandoLogoutOtrasPestanas) return;
    window.__escuchandoLogoutOtrasPestanas = true;

    window.addEventListener('storage', (evento) => {
        if (evento.key === CLAVE_TOKEN && !evento.newValue) {
            window.location.href = 'login.html';
        }
    });
}
