# Despliegue en producción

Ya no necesitas ejecutar ningún script `.sql` a mano. Al arrancar, la
aplicación:

1. Crea/actualiza las tablas automáticamente (Hibernate, a partir de las
   clases `@Entity`).
2. Siembra los datos iniciales (usuarios, categorías, productos, tipos de
   pago y unas ventas de ejemplo) solo si las tablas están vacías —
   `DataSeeder.java`. En cualquier reinicio o redeploy posterior, detecta
   que ya hay datos y no hace nada (no falla, no duplica).

## Variables de entorno a configurar en el servidor (Render u otro)

| Variable | Obligatoria | Ejemplo | Notas |
|---|---|---|---|
| `DATASOURCE_URL` | Sí | `jdbc:postgresql://host:5432/pos_abarrotes` o `jdbc:mysql://host:3306/pos_abarrotes` | El proyecto trae driver de MySQL y de PostgreSQL, funciona con cualquiera de los dos según el prefijo de la URL |
| `DATASOURCE_USERNAME` | Sí | `usuario_bd` | |
| `DATASOURCE_PASSWORD` | Sí | `••••••` | |
| `JWT_SECRET` | Sí | cadena aleatoria de 32+ caracteres | No uses el valor de ejemplo del código en producción |
| `CLOUDINARY_CLOUD_NAME` | Solo si usas imágenes de productos | | |
| `CLOUDINARY_API_KEY` | Solo si usas imágenes de productos | | |
| `CLOUDINARY_API_SECRET` | Solo si usas imágenes de productos | | |
| `PORT` | No | — | Casi todos los proveedores (Render incluido) la definen solos |

## Credenciales iniciales creadas por el DataSeeder

| Usuario | Contraseña | Rol |
|---|---|---|
| admin | admin123 | ADMINISTRADOR |
| maria | maria123 | VENDEDOR |
| carlos | carlos123 | VENDEDOR |

**Cambia estas contraseñas desde el propio sistema (módulo Usuarios) apenas
entres por primera vez en producción.**

## Pasos típicos en Render

1. Crear la base de datos (PostgreSQL, plan gratuito) desde el panel de Render.
   Render te da la `Internal Database URL`; a partir de ahí arma tu
   `DATASOURCE_URL` con el formato `jdbc:postgresql://...` (mismo host,
   puerto, usuario, password y nombre de base que te dio Render).
2. Crear el Web Service apuntando a este repo/zip, build command
   `mvn clean package -DskipTests`, start command
   `java -jar target/pos-abarrotes-1.0.0.jar`.
3. Cargar las variables de entorno de la tabla de arriba.
4. Desplegar. En el primer arranque verás en los logs
   "Sembrando usuarios iniciales...", "Sembrando categorías...", etc.
   En el segundo arranque en adelante, no verás esas líneas: ya detectó
   que los datos existen.
5. En el frontend, edita **una sola línea** en `js/config.js`
   (`PRODUCTION_API_URL`) con la URL pública que te dio Render para el
   backend, y sube el frontend a donde lo vayas a alojar (Render static
   site, Netlify, GitHub Pages, etc.).
