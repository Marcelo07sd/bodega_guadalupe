# Sistema Web de Punto de Venta (POS) - Tienda de Abarrotes

## Entrega 1 de N (estructura base del backend)

Contenido de esta entrega:
- Estructura Maven completa (pom.xml con Spring Boot 3.3.4, Java 17).
- application.properties (MySQL, JWT, Cloudinary).
- Entidades JPA: Usuario, Categoria, Producto, TipoPago, Venta, DetalleVenta.
- Repositorios JpaRepository para las 6 entidades.
- DTOs de Categoria, Producto, Usuario, Login y manejo de errores (ApiError).
- Seguridad: JWT stateless (JwtUtil, JwtAuthFilter, SecurityConfig, UsuarioDetailsService).
- Módulo completo de Categorías (CRUD) y Productos (CRUD + búsqueda paginada +
  búsqueda por código de barras + subida de imagen a Cloudinary).
- Login (/api/auth/login).
- Manejador global de excepciones.

## Cómo ejecutar

1. Instalar MySQL y crear la base de datos:
   ```sql
   CREATE DATABASE pos_abarrotes;
   ```
2. Editar `src/main/resources/application.properties` con tus credenciales
   reales de MySQL y Cloudinary.
3. Compilar y ejecutar:
   ```bash
   mvn spring-boot:run
   ```
4. Hibernate creará las tablas automáticamente (`ddl-auto=update`).

## Crear el primer usuario administrador

Como las contraseñas se guardan cifradas con BCrypt, no se debe insertar el
usuario admin manualmente con un password en texto plano. En la siguiente
entrega se incluye el módulo de Usuarios con su controller; mientras tanto,
puedes generar un hash BCrypt y un INSERT de prueba, o esperar al módulo
completo de Usuarios (parte 2).

## Próximas entregas

- Parte 2: Módulo de Usuarios (controller + service), módulo de Ventas con
  descuento automático de inventario, métodos de pago.
- Parte 3: Generación de comprobante PDF con OpenHTMLtoPDF.
- Parte 4: Reportes (ventas, productos, ingresos) + gráficos Chart.js.
- Parte 5: Dashboard administrativo.
- Parte 6: Frontend HTML/CSS/JS vanilla (login, sidebar, todos los módulos).

## Entrega 2 (este paquete)

- Módulo de Usuarios: CRUD completo, passwords cifrados con BCrypt (`UsuarioService`, `UsuarioController`).
- Módulo de Ventas: registro transaccional (`@Transactional`) que valida stock,
  descuenta inventario automáticamente y arma el detalle (`VentaService`, `VentaController`).
- Módulo de Tipos de Pago: listado para el combo del frontend (`TipoPagoService`, `TipoPagoController`).
- `database/pos_abarrotes.sql`: script de creación de base de datos + tablas de referencia
  + datos iniciales obligatorios (tipos de pago y usuario admin).

### Cómo arrancar desde cero

1. En MySQL, ejecutar solo esta línea (o todo el script, ambas opciones sirven):
   ```sql
   CREATE DATABASE pos_abarrotes CHARACTER SET utf8mb4;
   ```
2. Ejecutar el resto de `database/pos_abarrotes.sql` para insertar tipos de pago
   y el usuario administrador (usuario: `admin`, password: `admin123`).
3. Ajustar usuario/password de MySQL en `application.properties` (líneas 11-14).
4. `mvn spring-boot:run`. Hibernate creará/verificará las tablas automáticamente.
5. Login: `POST /api/auth/login` con `{"usuario":"admin","password":"admin123"}`.

## Próximas entregas

- Parte 3: Generación de comprobante PDF con OpenHTMLtoPDF.
- Parte 4: Reportes (ventas, productos, ingresos) + gráficos Chart.js.
- Parte 5: Dashboard administrativo.
- Parte 6: Frontend HTML/CSS/JS vanilla (login, sidebar, todos los módulos).

## Entrega 3 (este paquete)

- `reportes/ComprobantePdfGenerator.java`: arma el HTML del comprobante (tienda,
  fecha/hora, N° de venta, productos, cantidades, precios, subtotales, total,
  método de pago, vendedor) y lo convierte a PDF con OpenHTMLtoPDF.
- `GET /api/ventas/{id}/comprobante`: descarga el PDF de una venta ya registrada.
  El frontend debe llamarlo justo después de un `POST /api/ventas` exitoso,
  usando el `id` que devuelve la respuesta, para que el PDF se descargue
  automáticamente al finalizar la venta.

## Próximas entregas

- Parte 4: Reportes (ventas, productos, ingresos) + gráficos Chart.js.
- Parte 5: Dashboard administrativo.
- Parte 6: Frontend HTML/CSS/JS vanilla (login, sidebar, todos los módulos).

## Entrega 4 (este paquete)

- `service/ReporteService.java`: calcula todos los reportes solicitados
  (ventas diarias/mensuales/anuales, por vendedor, por categoría, por tipo de
  pago, productos más/menos vendidos, productos sin stock/stock bajo,
  ingresos diarios/mensuales) agrupando en memoria con streams de Java.
- `reportes/ReportePdfGenerator.java`: generador de PDF tabular genérico,
  reutilizado por todos los reportes.
- `controller/ReporteController.java`: expone cada reporte en JSON por
  defecto; agregando `?pdf=true` a la misma URL se descarga el PDF
  (mismo endpoint, mismos filtros, sin duplicar lógica).
  Acceso restringido a ADMINISTRADOR.

### Endpoints de reportes (todos bajo /api/reportes, requieren rango desde/hasta salvo donde se indica)

- GET /api/reportes/ventas-diarias?desde=&hasta=
- GET /api/reportes/ventas-mensuales?desde=&hasta=
- GET /api/reportes/ventas-anuales?desde=&hasta=
- GET /api/reportes/por-vendedor?desde=&hasta=
- GET /api/reportes/por-categoria?desde=&hasta=
- GET /api/reportes/tipo-pago?desde=&hasta=
- GET /api/reportes/productos-mas-vendidos?desde=&hasta=&limite=10
- GET /api/reportes/productos-menos-vendidos?desde=&hasta=&limite=10
- GET /api/reportes/productos-sin-stock
- GET /api/reportes/productos-stock-bajo?umbral=5
- GET /api/reportes/ingresos-diarios?desde=&hasta=
- GET /api/reportes/ingresos-mensuales?desde=&hasta=
- Historial de ventas detallado: GET /api/ventas?desde=&hasta=&pagina=&tamanio= (ya existente)

Agregar `&pdf=true` a cualquiera de los anteriores (excepto historial) descarga el PDF.

## Próximas entregas

- Parte 5: Dashboard administrativo.
- Parte 6: Frontend HTML/CSS/JS vanilla (login, sidebar, gráficos Chart.js, todos los módulos).

## Entrega 5 (este paquete)

- `dto/DashboardDTO.java`: total de productos, productos con stock bajo,
  ventas e ingresos del día, ventas e ingresos del mes.
- `service/DashboardService.java`: calcula los 6 indicadores con consultas
  agregadas directas a la base de datos (no trae listas completas a memoria).
- `controller/DashboardController.java`: `GET /api/dashboard` (solo ADMINISTRADOR).
- `dashboard.stock-bajo-umbral=5` en application.properties: configurable sin tocar código.

## Próxima entrega

- Parte 6: Frontend HTML/CSS/JS vanilla completo (login, sidebar, dashboard
  con Chart.js, productos, categorías, ventas con lectora de código de barras,
  usuarios, reportes).
