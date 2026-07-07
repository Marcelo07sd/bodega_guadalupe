/**
 * Configuración global del frontend.
 *
 * ⚠️ ÚNICA LÍNEA QUE DEBES EDITAR ANTES DE SUBIR A PRODUCCIÓN:
 * Reemplaza la URL de abajo por la URL pública real de tu backend
 * (por ejemplo, la que te da Render: https://tu-backend.onrender.com/api)
 */
const PRODUCTION_API_URL = 'https://CAMBIA-ESTO-por-tu-backend.onrender.com/api';

/**
 * No es necesario tocar nada más: si el frontend se abre en
 * localhost/127.0.0.1 usa el backend local automáticamente; en
 * cualquier otro dominio (el servidor real) usa PRODUCTION_API_URL.
 */
const API_BASE_URL = (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1')
    ? 'http://localhost:8080/api'
    : PRODUCTION_API_URL;
