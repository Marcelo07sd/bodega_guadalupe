# Frontend - Sistema Web POS (Tienda de Abarrotes)

HTML5 + CSS3 (Bootstrap 5 + estilos propios) + JavaScript Vanilla.
Consume la API REST del backend Spring Boot mediante Fetch API.
No usa React, Angular ni Vue.

## Estructura

```
frontend/
├── index.html          -> redirige a login o al módulo según la sesión
├── login.html           
├── dashboard.html        (solo administrador)
├── productos.html
├── categorias.html       (solo administrador)
├── ventas.html            <- pantalla de punto de venta (lectora de código de barras)
├── usuarios.html          (solo administrador)
├── reportes.html          (solo administrador)
├── css/
│   └── style.css         -> personalización sobre Bootstrap 5 (paleta, tipografía, componentes)
├── js/
│   ├── config.js          -> URL base de la API (cambiar aquí si el backend corre en otro host/puerto)
│   ├── api.js              -> wrapper de Fetch API, agrega el header Authorization automáticamente
│   ├── auth.js             -> guarda/lee la sesión en localStorage, controla inactividad y sincroniza logout entre pestañas, protege páginas por rol
│   ├── ui.js                -> toasts, formateo de moneda/fecha, paginación
│   ├── sidebar.js           -> genera el sidebar fijo y marca el enlace activo
│   ├── login.js
│   ├── dashboard.js         -> tarjetas KPI + gráficos Chart.js
│   ├── productos.js
│   ├── categorias.js
│   ├── ventas.js             -> carrito, escaneo por código de barras, checkout + descarga de PDF
│   ├── usuarios.js
│   └── reportes.js           -> tabla dinámica por tipo de reporte + 4 gráficos + exportar PDF
└── img/                      -> (vacío) coloca aquí el logo si quieres reemplazar el ícono "A"
```

## Cómo ejecutar

1. Asegúrate de que el backend Spring Boot esté corriendo (por defecto en `http://localhost:8080`).
   Si usas otro puerto/host, edítalo en `js/config.js`:
   ```js
   const API_BASE_URL = 'http://localhost:8080/api';
   ```
2. Sirve esta carpeta con un servidor estático (recomendado, evita problemas de origen "null"):
   ```bash
   cd frontend
   python3 -m http.server 5500
   ```
   Y abre `http://localhost:5500/login.html` en el navegador.

   (También puedes abrir `login.html` directamente con doble clic, pero se recomienda
   un servidor local como el de arriba, o la extensión "Live Server" de VS Code.)

3. Inicia sesión con el usuario administrador creado por el script SQL del backend:
   - Usuario: `admin`
   - Contraseña: `admin123`

## Notas de diseño

- Sidebar izquierdo fijo, generado dinámicamente por `js/sidebar.js` (mismo componente en
  todas las páginas, evita duplicar HTML).
- Los enlaces marcados como exclusivos de administrador (Dashboard, Categorías, Usuarios,
  Reportes) se ocultan automáticamente en el sidebar y en botones de acción si el usuario
  que inició sesión es Vendedor (ver atributo `data-solo-admin`).
- El JWT se guarda en `localStorage` (se comparte entre pestañas del mismo
  navegador). Se compensa con auto-logout por inactividad (15 min) y
  sincronización de logout entre pestañas — ver detalle en el README raíz,
  sección 3.3.
- La pantalla de Ventas escucha la tecla Enter en el campo de código de barras: la lectora
  USB actúa como teclado, escribe el código y "presiona" Enter automáticamente.
