/**
 * Inyecta el sidebar fijo en el contenedor #sidebar-container.
 * Marca automáticamente como activo el enlace de la página actual
 * y oculta los módulos exclusivos de administrador si corresponde
 * (protegerPagina() ya se encarga de esto último vía [data-solo-admin]).
 */

const ENLACES_SIDEBAR = [
    {
        href: 'dashboard.html',
        etiqueta: 'Dashboard',
        soloAdmin: true,
        icono: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="3" width="7" height="9" rx="1.5"/><rect x="14" y="3" width="7" height="5" rx="1.5"/><rect x="14" y="12" width="7" height="9" rx="1.5"/><rect x="3" y="16" width="7" height="5" rx="1.5"/></svg>'
    },
    {
        href: 'productos.html',
        etiqueta: 'Productos',
        soloAdmin: false,
        icono: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M21 8l-9-5-9 5 9 5 9-5z"/><path d="M3 8v8l9 5 9-5V8"/><path d="M12 13v8"/></svg>'
    },
    {
        href: 'categorias.html',
        etiqueta: 'Categorías',
        soloAdmin: false,
        icono: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="3" width="8" height="8" rx="1.5"/><rect x="13" y="3" width="8" height="8" rx="1.5"/><rect x="3" y="13" width="8" height="8" rx="1.5"/><rect x="13" y="13" width="8" height="8" rx="1.5"/></svg>'
    },
    {
        href: 'ventas.html',
        etiqueta: 'Ventas',
        soloAdmin: false,
        icono: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="9" cy="20" r="1.4"/><circle cx="18" cy="20" r="1.4"/><path d="M2 3h2l2.6 12.6a2 2 0 0 0 2 1.6h8.8a2 2 0 0 0 2-1.6L21 7H6"/></svg>'
    },
    {
        href: 'historial-ventas.html',
        etiqueta: 'Historial',
        soloAdmin: false,
        icono: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 3"/></svg>'
    },
    {
        href: 'reportes.html',
        etiqueta: 'Reportes',
        soloAdmin: true,
        icono: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M3 3v18h18"/><rect x="7" y="12" width="3" height="6"/><rect x="12" y="8" width="3" height="10"/><rect x="17" y="5" width="3" height="13"/></svg>'
    },
    {
        href: 'usuarios.html',
        etiqueta: 'Usuarios',
        soloAdmin: true,
        icono: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="8" r="4"/><path d="M4 21c0-4.4 3.6-8 8-8s8 3.6 8 8"/></svg>'
    }
];

function inicializarSidebar() {
    const contenedor = document.getElementById('sidebar-container');
    if (!contenedor) return;

    const paginaActual = window.location.pathname.split('/').pop();

    const enlacesHtml = ENLACES_SIDEBAR.map(enlace => {
        const activo = paginaActual === enlace.href ? ' activo' : '';
        const atributoAdmin = enlace.soloAdmin ? ' data-solo-admin' : '';
        return `
            <a href="${enlace.href}" class="sidebar__link${activo}"${atributoAdmin}>
                ${enlace.icono}
                <span>${enlace.etiqueta}</span>
            </a>`;
    }).join('');

    contenedor.innerHTML = `
        <aside class="sidebar">
            <div class="sidebar__logo">
                <div class="sidebar__logo-mark">G</div>
                <div class="sidebar__logo-text">
                    Guadalupe
                    <span>Sistema POS</span>
                </div>
            </div>
            <nav class="sidebar__nav">
                ${enlacesHtml}
            </nav>
            <div class="sidebar__footer">
                <div class="sidebar__usuario">
                    <div class="sidebar__avatar" id="sidebar-usuario-avatar">?</div>
                    <div class="sidebar__usuario-info">
                        <div class="sidebar__usuario-nombre" id="sidebar-usuario-nombre">Cargando...</div>
                        <div class="sidebar__usuario-rol" id="sidebar-usuario-rol"></div>
                    </div>
                </div>
                <button type="button" class="sidebar__logout" id="btn-cerrar-sesion">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><path d="M16 17l5-5-5-5"/><path d="M21 12H9"/></svg>
                    <span>Cerrar sesión</span>
                </button>
            </div>
        </aside>`;

    document.getElementById('btn-cerrar-sesion').addEventListener('click', cerrarSesion);
}

document.addEventListener('DOMContentLoaded', inicializarSidebar);
