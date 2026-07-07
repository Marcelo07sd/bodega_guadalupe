package com.negocio.config;

import com.negocio.entity.*;
import com.negocio.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Siembra inicial de datos (reemplaza los INSERT del script SQL manual).
 *
 * Spring Boot ejecuta esta clase UNA SOLA VEZ, automáticamente, apenas
 * arranca la aplicación (no hay que invocarla ni subirla aparte).
 *
 * Cada método siembra su propia tabla y se protege de forma independiente
 * con un "count() > 0 -> return", así que:
 *   - Primer arranque en el servidor -> siembra todo.
 *   - Cualquier reinicio o redeploy posterior -> detecta que ya hay datos
 *     y no hace nada, sin importar si algunas tablas ya tenían datos y
 *     otras no (por ejemplo, si el admin ya creó productos nuevos pero
 *     nunca tocó tipos_pago).
 *
 * Las tablas en sí las crea Hibernate solo (ddl-auto=update) a partir de
 * las clases @Entity, así que aquí solo se insertan registros, nunca DDL.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final TipoPagoRepository tipoPagoRepository;
    private final ProductoRepository productoRepository;
    private final VentaRepository ventaRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("Verificando datos iniciales...");
        seedUsuarios();
        seedTiposPago();
        Map<String, Categoria> categorias = seedCategorias();
        Map<String, Producto> productos = seedProductos(categorias);
        seedVentasDeEjemplo(productos);
        log.info("Verificación de datos iniciales completada.");
    }

    private void seedUsuarios() {
        if (usuarioRepository.count() > 0) {
            return;
        }
        log.info("Sembrando usuarios iniciales...");
        usuarioRepository.save(Usuario.builder()
                .nombre("Administrador General")
                .usuario("admin")
                .password(passwordEncoder.encode("admin123"))
                .rol(Rol.ADMINISTRADOR)
                .activo(true)
                .build());

        usuarioRepository.save(Usuario.builder()
                .nombre("María Quispe")
                .usuario("maria")
                .password(passwordEncoder.encode("maria123"))
                .rol(Rol.VENDEDOR)
                .activo(true)
                .build());

        usuarioRepository.save(Usuario.builder()
                .nombre("Carlos Ramírez")
                .usuario("carlos")
                .password(passwordEncoder.encode("carlos123"))
                .rol(Rol.VENDEDOR)
                .activo(true)
                .build());
    }

    private void seedTiposPago() {
        if (tipoPagoRepository.count() > 0) {
            return;
        }
        log.info("Sembrando tipos de pago...");
        tipoPagoRepository.save(TipoPago.builder().nombre("Efectivo").build());
        tipoPagoRepository.save(TipoPago.builder().nombre("Yape").build());
        tipoPagoRepository.save(TipoPago.builder().nombre("Plin").build());
    }

    private Map<String, Categoria> seedCategorias() {
        if (categoriaRepository.count() > 0) {
            Map<String, Categoria> existentes = new HashMap<>();
            categoriaRepository.findAll().forEach(c -> existentes.put(c.getNombre(), c));
            return existentes;
        }
        log.info("Sembrando categorías...");
        String[][] datos = {
                {"Abarrotes y Granos", "Arroz, azúcar, aceite, fideos, menestras y similares"},
                {"Lácteos", "Leche, yogurt, queso, mantequilla y derivados"},
                {"Bebidas y Gaseosas", "Gaseosas, aguas, jugos y cervezas"},
                {"Snacks y Comida Chatarra", "Papas fritas, galletas, chocolates y piqueos"},
                {"Panadería", "Pan y productos de panificación"},
                {"Limpieza", "Detergentes, lejía, jabones y artículos de limpieza del hogar"},
                {"Cuidado Personal", "Shampoo, jabón de tocador, pasta dental y similares"},
                {"Enlatados y Conservas", "Atún, sardinas, leche evaporada y conservas en general"}
        };
        Map<String, Categoria> mapa = new HashMap<>();
        for (String[] d : datos) {
            Categoria c = categoriaRepository.save(Categoria.builder().nombre(d[0]).descripcion(d[1]).build());
            mapa.put(c.getNombre(), c);
        }
        return mapa;
    }

    private Map<String, Producto> seedProductos(Map<String, Categoria> categorias) {
        if (productoRepository.count() > 0) {
            Map<String, Producto> existentes = new HashMap<>();
            productoRepository.findAll().forEach(p -> existentes.put(p.getCodigoBarras(), p));
            return existentes;
        }
        log.info("Sembrando productos...");
        Object[][] datos = {
                // codigo, nombre, descripcion, precio, stock, categoria
                {"7750000000011", "Arroz Extra Superior 1kg", "Arroz blanco extra grano largo", "4.50", 120, "Abarrotes y Granos"},
                {"7750000000012", "Arroz Costeño 5kg", "Bolsa familiar de arroz extra", "21.90", 35, "Abarrotes y Granos"},
                {"7750000000013", "Azúcar Rubia 1kg", "Azúcar rubia doméstica", "4.20", 90, "Abarrotes y Granos"},
                {"7750000000014", "Azúcar Blanca 1kg", "Azúcar blanca refinada", "4.50", 80, "Abarrotes y Granos"},
                {"7750000000015", "Aceite Primor 1L", "Aceite vegetal comestible", "9.90", 60, "Abarrotes y Granos"},
                {"7750000000016", "Aceite Cocinero 1L", "Aceite vegetal comestible", "8.80", 4, "Abarrotes y Granos"},
                {"7750000000017", "Fideos Don Vittorio Spaghetti 500g", "Pasta larga tipo spaghetti", "3.30", 100, "Abarrotes y Granos"},
                {"7750000000018", "Fideos Nicolini Tallarín 500g", "Pasta larga tipo tallarín", "3.10", 75, "Abarrotes y Granos"},
                {"7750000000019", "Sal De Cocina Emsal 1kg", "Sal yodada de mesa", "2.00", 110, "Abarrotes y Granos"},
                {"7750000000020", "Menestra Frijol Canario 500g", "Frijol canario seco", "6.50", 45, "Abarrotes y Granos"},
                {"7750000000021", "Lentejas 500g", "Lenteja seca a granel envasada", "5.80", 0, "Abarrotes y Granos"},
                {"7750000000022", "Harina Sin Preocupaciones 1kg", "Harina preparada para todo uso", "4.90", 55, "Abarrotes y Granos"},

                {"7750000000023", "Leche Gloria Entera 400g", "Leche evaporada entera en lata", "4.30", 140, "Lácteos"},
                {"7750000000024", "Leche Ideal Evaporada 400g", "Leche evaporada entera en lata", "4.20", 90, "Lácteos"},
                {"7750000000025", "Yogurt Gloria Fresa 1L", "Yogurt bebible sabor fresa", "8.50", 40, "Lácteos"},
                {"7750000000026", "Yogurt Laive Durazno 1L", "Yogurt bebible sabor durazno", "8.30", 3, "Lácteos"},
                {"7750000000027", "Queso Fresco Paria 500g", "Queso fresco paria envasado", "14.90", 25, "Lácteos"},
                {"7750000000028", "Mantequilla Gloria 200g", "Mantequilla con sal", "7.20", 30, "Lácteos"},
                {"7750000000029", "Manjar Blanco Gloria 400g", "Dulce de leche tradicional", "6.90", 20, "Lácteos"},

                {"7750000000030", "Coca Cola 1.5L", "Bebida gaseosa sabor cola", "7.50", 100, "Bebidas y Gaseosas"},
                {"7750000000031", "Inca Kola 1.5L", "Bebida gaseosa sabor a fruta", "7.50", 110, "Bebidas y Gaseosas"},
                {"7750000000032", "Sprite 1.5L", "Bebida gaseosa sabor lima-limón", "7.30", 65, "Bebidas y Gaseosas"},
                {"7750000000033", "Fanta 1.5L", "Bebida gaseosa sabor naranja", "7.30", 50, "Bebidas y Gaseosas"},
                {"7750000000034", "Agua San Luis 625ml", "Agua de mesa sin gas", "2.00", 150, "Bebidas y Gaseosas"},
                {"7750000000035", "Pulp Naranja 1L", "Néctar de naranja", "5.50", 35, "Bebidas y Gaseosas"},
                {"7750000000036", "Cerveza Cristal 620ml", "Cerveza rubia botella retornable", "7.00", 40, "Bebidas y Gaseosas"},

                {"7750000000037", "Papas Lays Clásicas 45g", "Snack de papas fritas saladas", "2.50", 85, "Snacks y Comida Chatarra"},
                {"7750000000038", "Doritos Queso 45g", "Snack de maíz sabor queso", "2.80", 70, "Snacks y Comida Chatarra"},
                {"7750000000039", "Cheetos 40g", "Snack de maíz sabor queso", "2.30", 60, "Snacks y Comida Chatarra"},
                {"7750000000040", "Galleta Oreo 108g", "Galleta rellena sabor vainilla", "3.90", 90, "Snacks y Comida Chatarra"},
                {"7750000000041", "Galleta Casino 108g", "Galleta rellena sabor chocolate", "3.50", 95, "Snacks y Comida Chatarra"},
                {"7750000000042", "Chizitos 44g", "Snack extruido sabor queso", "1.50", 2, "Snacks y Comida Chatarra"},
                {"7750000000043", "Chocolate Sublime 40g", "Chocolate con maní", "1.80", 100, "Snacks y Comida Chatarra"},
                {"7750000000044", "Chocolate Triángulo 40g", "Chocolate con maní triangular", "1.80", 80, "Snacks y Comida Chatarra"},

                {"7750000000045", "Pan Francés (unidad)", "Pan francés horneado del día", "0.40", 300, "Panadería"},
                {"7750000000046", "Pan de Molde Bimbo 500g", "Pan de molde blanco", "6.50", 30, "Panadería"},
                {"7750000000047", "Keke Inglés 400g", "Keke tipo inglés con pasas", "8.90", 15, "Panadería"},

                {"7750000000048", "Detergente Ariel 1kg", "Detergente en polvo multiusos", "14.50", 40, "Limpieza"},
                {"7750000000049", "Lejía Clorox 1L", "Lejía desinfectante", "3.80", 55, "Limpieza"},
                {"7750000000050", "Jabón Bolívar Barra", "Jabón en barra multiusos", "2.20", 70, "Limpieza"},

                {"7750000000051", "Shampoo Sedal 400ml", "Shampoo para cabello dañado", "12.90", 25, "Cuidado Personal"},
                {"7750000000052", "Pasta Dental Colgate 90g", "Pasta dental triple acción", "5.50", 50, "Cuidado Personal"},

                {"7750000000053", "Atún Florida 170g", "Atún en trozos en aceite vegetal", "4.90", 65, "Enlatados y Conservas"}
        };

        Map<String, Producto> mapa = new HashMap<>();
        for (Object[] d : datos) {
            String codigo = (String) d[0];
            Categoria categoria = categorias.get((String) d[5]);
            if (categoria == null) {
                log.warn("Categoría '{}' no encontrada, se omite el producto {}", d[5], d[1]);
                continue;
            }
            Producto p = productoRepository.save(Producto.builder()
                    .codigoBarras(codigo)
                    .nombre((String) d[1])
                    .descripcion((String) d[2])
                    .precio(new BigDecimal((String) d[3]))
                    .stock((Integer) d[4])
                    .categoria(categoria)
                    .activo(true)
                    .build());
            mapa.put(codigo, p);
        }
        return mapa;
    }

    /**
     * Ventas de ejemplo para que el dashboard, reportes e historial no se vean
     * vacíos en la primera demo. Es completamente opcional: si no quieres
     * datos de prueba en producción, simplemente borra el cuerpo de este
     * método (dejando la clase tal cual) y no se creará ninguna venta falsa.
     */
    private void seedVentasDeEjemplo(Map<String, Producto> productos) {
        if (ventaRepository.count() > 0 || productos.isEmpty()) {
            return;
        }
        log.info("Sembrando ventas de ejemplo...");

        Usuario maria = usuarioRepository.findByUsuario("maria").orElse(null);
        Usuario carlos = usuarioRepository.findByUsuario("carlos").orElse(null);
        TipoPago efectivo = tipoPagoRepository.findByNombreIgnoreCase("Efectivo").orElse(null);
        TipoPago yape = tipoPagoRepository.findByNombreIgnoreCase("Yape").orElse(null);
        TipoPago plin = tipoPagoRepository.findByNombreIgnoreCase("Plin").orElse(null);

        if (maria == null || carlos == null || efectivo == null || yape == null || plin == null) {
            log.warn("No se pudieron sembrar ventas de ejemplo: faltan usuarios o tipos de pago base.");
            return;
        }

        String[][] plan = {
                // diasAtras, vendedor(m/c), tipoPago(e/y/p), codigo1, cant1, codigo2, cant2
                {"30", "m", "e", "7750000000011", "2", "7750000000023", "1"},
                {"25", "c", "y", "7750000000030", "2", "7750000000037", "1"},
                {"20", "m", "p", "7750000000015", "1", "7750000000038", "1"},
                {"15", "c", "e", "7750000000041", "1", "7750000000042", "1"},
                {"10", "m", "y", "7750000000017", "3", "7750000000018", "2"},
                {"5",  "c", "p", "7750000000025", "2", "7750000000026", "1"},
                {"1",  "m", "e", "7750000000053", "2", "7750000000013", "1"},
                {"0",  "c", "y", "7750000000011", "1", "7750000000023", "2"}
        };

        for (String[] fila : plan) {
            long diasAtras = Long.parseLong(fila[0]);
            Usuario vendedor = fila[1].equals("m") ? maria : carlos;
            TipoPago tipoPago = switch (fila[2]) {
                case "y" -> yape;
                case "p" -> plin;
                default -> efectivo;
            };

            Venta venta = Venta.builder()
                    .fechaHora(LocalDateTime.now().minusDays(diasAtras))
                    .vendedor(vendedor)
                    .tipoPago(tipoPago)
                    .total(BigDecimal.ZERO)
                    .build();

            BigDecimal totalVenta = BigDecimal.ZERO;
            for (int i = 3; i <= 5; i += 2) {
                String codigo = fila[i];
                int cantidad = Integer.parseInt(fila[i + 1]);
                Producto producto = productos.get(codigo);
                if (producto == null) continue;

                BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
                DetalleVenta detalle = DetalleVenta.builder()
                        .producto(producto)
                        .cantidad(cantidad)
                        .precio(producto.getPrecio())
                        .subtotal(subtotal)
                        .build();
                venta.agregarDetalle(detalle);
                totalVenta = totalVenta.add(subtotal);
            }
            venta.setTotal(totalVenta);
            ventaRepository.save(venta);
        }
    }
}
