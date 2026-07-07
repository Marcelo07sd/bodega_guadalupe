/**
 * Wrapper de Fetch API para consumir el backend.
 * Agrega automáticamente el header Authorization con el JWT guardado
 * en localStorage (ver auth.js para el porqué de localStorage y cómo
 * se compensa su persistencia con logout por inactividad), y centraliza
 * el manejo de errores HTTP.
 */

function obtenerToken() {
    return localStorage.getItem('pos_token');
}

/**
 * Realiza una petición a la API.
 * @param {string} endpoint - ruta relativa, ej: '/productos'
 * @param {object} opciones - { method, body, isFormData }
 */
async function apiFetch(endpoint, opciones = {}) {
    const token = obtenerToken();
    const headers = opciones.headers || {};

    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    // Si el body no es FormData, se envía como JSON
    let body = opciones.body;
    if (body && !(body instanceof FormData)) {
        headers['Content-Type'] = 'application/json';
        body = JSON.stringify(body);
    }

    const respuesta = await fetch(API_BASE_URL + endpoint, {
        method: opciones.method || 'GET',
        headers,
        body
    });

    // Sesión expirada o token inválido
    if (respuesta.status === 401) {
        cerrarSesion();
        throw new Error('Sesión expirada. Vuelve a iniciar sesión.');
    }

    if (respuesta.status === 403) {
        throw new Error('No tienes permisos para realizar esta acción.');
    }

    if (respuesta.status === 204) {
        return null; // sin contenido (ej. DELETE exitoso)
    }

    const contentType = respuesta.headers.get('content-type') || '';

    if (!respuesta.ok) {
        if (contentType.includes('application/json')) {
            const error = await respuesta.json();
            throw new Error(error.mensaje || 'Ocurrió un error inesperado');
        }
        throw new Error('Ocurrió un error inesperado (' + respuesta.status + ')');
    }

    if (contentType.includes('application/json')) {
        return respuesta.json();
    }

    return respuesta; // para descargas de PDF u otros binarios
}

/** Descarga un PDF devuelto por el backend y dispara la descarga en el navegador. */
async function descargarPdf(endpoint, nombreArchivoSugerido) {
    const token = obtenerToken();
    const respuesta = await fetch(API_BASE_URL + endpoint, {
        headers: token ? { 'Authorization': 'Bearer ' + token } : {}
    });

    if (!respuesta.ok) {
        throw new Error('No se pudo generar el PDF');
    }

    const blob = await respuesta.blob();
    const url = window.URL.createObjectURL(blob);
    const enlace = document.createElement('a');
    enlace.href = url;
    enlace.download = nombreArchivoSugerido;
    document.body.appendChild(enlace);
    enlace.click();
    enlace.remove();
    window.URL.revokeObjectURL(url);
}
