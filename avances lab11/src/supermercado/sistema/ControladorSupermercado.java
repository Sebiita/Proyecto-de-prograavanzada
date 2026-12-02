package supermercado.sistema;

import supermercado.enums.Medida;
import supermercado.excepciones.CompradorNoEncontradoException;
import supermercado.excepciones.DatoInvalidoException;
import supermercado.excepciones.ProductoNoEncontradoException;
import supermercado.excepciones.StockInsuficienteException;
import supermercado.modelo.Boleta;
import supermercado.modelo.Comprador;
import supermercado.modelo.Inventario;
import supermercado.modelo.Lacteo;
import supermercado.modelo.Limpieza;
import supermercado.modelo.Producto;
import supermercado.modelo.Verdura;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.text.Normalizer;

public class ControladorSupermercado {

    private static final String NOMBRE_SISTEMA = "SUPERMERCADO";
    private static final double PRECIO_MINIMO_PRODUCTO = 1.0;
    private static final String PREFIJO_PRODUCTO = "PROD-";
    private static final String PREFIJO_BOLETA = "BOL-";
    private static final String PREFIJO_COMPRADOR = "CLI-";

    private static int contadorProductos = 1;
    private static int contadorBoletas = 1;
    private static int contadorCompradores = 1;

    private Inventario inv;
    private ArrayList<Comprador> clientes;
    private ArrayList<Boleta> boletas;

    private transient Scanner scanner;
    private GuardadoSeguro guardador;

    public ControladorSupermercado() {
        this.inv = new Inventario();
        this.clientes = new ArrayList<>();
        this.boletas = new ArrayList<>();
        this.scanner = new Scanner(System.in);
    }

    public GuardadoSeguro getGuardador() {
        if (guardador == null) {
            guardador = new GuardadoSeguro(this);
        }
        return guardador;
    }

    public static String generarIdProducto() {
        return PREFIJO_PRODUCTO + String.format("%03d", contadorProductos++);
    }

    public static String generarIdBoleta() {
        return PREFIJO_BOLETA + String.format("%03d", contadorBoletas++);
    }

    public static String generarIdComprador() {
        return PREFIJO_COMPRADOR + String.format("%03d", contadorCompradores++);
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: debe ingresar un número entero válido.");
            }
        }
    }

    private double leerDouble(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: debe ingresar un número decimal válido.");
            }
        }
    }

    private Comprador buscarCompradorPorRut(String rut) {
        int i = 0;
        while (i < clientes.size()) {
            if (clientes.get(i).getRutComprador().equals(rut)) {
                return clientes.get(i);
            }
            i = i + 1;
        }
        return null;
    }

    public static int getContadorProductos() {
        return contadorProductos;
    }

    public static void setContadorProductos(int contadorProductos) {
        ControladorSupermercado.contadorProductos = contadorProductos;
    }

    public static int getContadorBoletas() {
        return contadorBoletas;
    }

    public static void setContadorBoletas(int contadorBoletas) {
        ControladorSupermercado.contadorBoletas = contadorBoletas;
    }

    public static int getContadorCompradores() {
        return contadorCompradores;
    }

    public static void setContadorCompradores(int contadorCompradores) {
        ControladorSupermercado.contadorCompradores = contadorCompradores;
    }

    public void precargarDatos() {
        boolean huboCambios = false;
        int compradoresIniciales = clientes.size();

        huboCambios |= agregarProductoMuestra("Leche Entera", 1200, 30,
                "lacteo", Medida.LITRO, true) != null;
        huboCambios |= agregarProductoMuestra("Yogur Natural", 800, 30,
                "lacteo", Medida.UNIDAD, true) != null;
        huboCambios |= agregarProductoMuestra("Queso Fresco", 3500, 20,
                "lacteo", Medida.KILOGRAMO, true) != null;
        huboCambios |= agregarProductoMuestra("Zanahoria", 500, 45,
                "verdura", Medida.KILOGRAMO, false) != null;
        huboCambios |= agregarProductoMuestra("Manzana Organica", 1200, 35,
                "verdura", Medida.KILOGRAMO, true) != null;
        huboCambios |= agregarProductoMuestra("Lechuga", 900, 45,
                "verdura", Medida.UNIDAD, true) != null;
        huboCambios |= agregarProductoMuestra("Detergente", 2500, 25,
                "limpieza", Medida.LITRO, false) != null;
        huboCambios |= agregarProductoMuestra("Cloro", 1500, 25,
                "limpieza", Medida.LITRO, true) != null;
        huboCambios |= agregarProductoMuestra("Jabon Liquido", 1800, 25,
                "limpieza", Medida.LITRO, false) != null;

        huboCambios |= agregarProductoMuestra("Leche Descremada", 1250, 45,
                "lacteo", Medida.LITRO, true) != null;
        huboCambios |= agregarProductoMuestra("Queso Gauda", 6800, 25,
                "lacteo", Medida.KILOGRAMO, true) != null;
        huboCambios |= agregarProductoMuestra("Mantequilla", 2200, 35,
                "lacteo", Medida.UNIDAD, true) != null;
        huboCambios |= agregarProductoMuestra("Crema de Leche", 1700, 35,
                "lacteo", Medida.UNIDAD, true) != null;
        huboCambios |= agregarProductoMuestra("Tomate", 1300, 60,
                "verdura", Medida.KILOGRAMO, false) != null;
        huboCambios |= agregarProductoMuestra("Papa", 1100, 60,
                "verdura", Medida.KILOGRAMO, false) != null;
        huboCambios |= agregarProductoMuestra("Cebolla", 1000, 50,
                "verdura", Medida.KILOGRAMO, false) != null;
        huboCambios |= agregarProductoMuestra("Platano", 1600, 45,
                "verdura", Medida.KILOGRAMO, false) != null;
        huboCambios |= agregarProductoMuestra("Palta", 4500, 35,
                "verdura", Medida.KILOGRAMO, false) != null;
        huboCambios |= agregarProductoMuestra("Naranja", 1500, 45,
                "verdura", Medida.KILOGRAMO, false) != null;
        huboCambios |= agregarProductoMuestra("Lavalozas", 1850, 35,
                "limpieza", Medida.LITRO, false) != null;
        huboCambios |= agregarProductoMuestra("Papel Higienico", 5200, 30,
                "limpieza", Medida.UNIDAD, false) != null;
        huboCambios |= agregarProductoMuestra("Pasta Dental", 2100, 30,
                "limpieza", Medida.UNIDAD, false) != null;
        huboCambios |= agregarProductoMuestra("Shampoo", 3900, 30,
                "limpieza", Medida.UNIDAD, false) != null;
        huboCambios |= agregarProductoMuestra("Esponjas", 900, 40,
                "limpieza", Medida.UNIDAD, false) != null;

        agregarCompradorMuestra("12345678-9", "Seba ruiz");
        agregarCompradorMuestra("98765432-1", "Cristian ruiz");
        agregarCompradorMuestra("11111111-1", "Santiago Farfan");
        agregarCompradorMuestra("22222222-2", "Maria Gonzalez");
        agregarCompradorMuestra("33333333-3", "Pedro Soto");
        agregarCompradorMuestra("14234567-8", "Valentina Soto");
        agregarCompradorMuestra("16345678-9", "Diego Muñoz");
        agregarCompradorMuestra("17456789-0", "Camila Rojas");
        agregarCompradorMuestra("18567890-1", "Matías Araya");
        agregarCompradorMuestra("19678901-2", "Fernanda Lagos");
        agregarCompradorMuestra("20789012-3", "Nicolás Vera");
        agregarCompradorMuestra("21890123-4", "Javiera Contreras");
        agregarCompradorMuestra("22901234-5", "Tomás Herrera");
        agregarCompradorMuestra("23012345-6", "Antonia Silva");
        agregarCompradorMuestra("24123456-7", "Benjamín Reyes");
        huboCambios |= clientes.size() > compradoresIniciales;

        huboCambios |= crearBoletaPrecargada("MUESTRA-001", "14234567-8",
                new String[]{"Leche Descremada", "Crema de Leche", "Platano"}, new int[]{2, 1, 3});
        huboCambios |= crearBoletaPrecargada("MUESTRA-002", "16345678-9",
                new String[]{"Tomate", "Papa", "Cebolla"}, new int[]{3, 3, 2});
        huboCambios |= crearBoletaPrecargada("MUESTRA-003", "17456789-0",
                new String[]{"Queso Gauda", "Mantequilla", "Yogur Natural"}, new int[]{1, 1, 2});
        huboCambios |= crearBoletaPrecargada("MUESTRA-004", "18567890-1",
                new String[]{"Lavalozas", "Papel Higienico", "Esponjas"}, new int[]{1, 2, 2});
        huboCambios |= crearBoletaPrecargada("MUESTRA-005", "19678901-2",
                new String[]{"Palta", "Tomate", "Naranja"}, new int[]{2, 2, 4});
        huboCambios |= crearBoletaPrecargada("MUESTRA-006", "20789012-3",
                new String[]{"Shampoo", "Pasta Dental", "Detergente"}, new int[]{1, 2, 1});
        huboCambios |= crearBoletaPrecargada("MUESTRA-007", "21890123-4",
                new String[]{"Leche Entera", "Queso Fresco", "Manzana Organica"}, new int[]{2, 1, 2});
        huboCambios |= crearBoletaPrecargada("MUESTRA-008", "22901234-5",
                new String[]{"Zanahoria", "Lechuga", "Platano"}, new int[]{4, 2, 3});
        huboCambios |= crearBoletaPrecargada("MUESTRA-009", "23012345-6",
                new String[]{"Crema de Leche", "Yogur Natural", "Naranja"}, new int[]{2, 3, 3});
        huboCambios |= crearBoletaPrecargada("MUESTRA-010", "24123456-7",
                new String[]{"Cloro", "Lavalozas", "Papel Higienico"}, new int[]{1, 1, 2});

        if (huboCambios) {
            getGuardador().guardarDatos();
            System.out.println("Se agregaron los datos de ejemplo que faltaban.");
        }
    }

    private Producto agregarProductoMuestra(String nombre, double precio, int stock,
            String tipo, Medida unidad, boolean atributo) {
        if (buscarProductoPorNombre(nombre) != null) return null;

        String id;
        do {
            id = generarIdProducto();
        } while (inv.buscarProductoPorId(id) != null);

        Producto producto;
        if ("lacteo".equals(tipo)) {
            producto = new Lacteo(id, nombre, precio, stock, unidad, atributo);
        } else if ("verdura".equals(tipo)) {
            producto = new Verdura(id, nombre, precio, stock, unidad, atributo);
        } else {
            producto = new Limpieza(id, nombre, precio, stock, unidad, atributo);
        }
        inv.agregarProducto(producto);
        return producto;
    }

    private Producto buscarProductoPorNombre(String nombre) {
        String nombreBuscado = normalizarNombre(nombre);
        for (Producto producto : inv.getMapaProductos().values()) {
            if (normalizarNombre(producto.getDenominacion()).equals(nombreBuscado)) return producto;
        }
        return null;
    }

    private String normalizarNombre(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }

    private Comprador agregarCompradorMuestra(String rut, String nombre) {
        Comprador existente = buscarCompradorPorRut(rut);
        if (existente != null) return existente;

        String id;
        do {
            id = generarIdComprador();
        } while (buscarCompradorPorId(id) != null);
        Comprador comprador = new Comprador(id, rut, nombre);
        clientes.add(comprador);
        return comprador;
    }

    private Comprador buscarCompradorPorId(String id) {
        for (Comprador comprador : clientes) {
            if (comprador.getIdComprador().equalsIgnoreCase(id)) return comprador;
        }
        return null;
    }

    private boolean crearBoletaPrecargada(String id, String rutComprador,
            String[] nombresProductos, int[] cantidades) {
        for (Boleta existente : boletas) {
            if (existente.getIdBoleta().equalsIgnoreCase(id)) return false;
        }

        Comprador comprador = buscarCompradorPorRut(rutComprador);
        if (comprador == null || nombresProductos.length != cantidades.length) return false;

        Map<Producto, Integer> compra = new HashMap<>();
        for (int i = 0; i < nombresProductos.length; i++) {
            Producto producto = buscarProductoPorNombre(nombresProductos[i]);
            if (producto == null || cantidades[i] <= 0 || producto.getStock() < cantidades[i]) {
                return false;
            }
            compra.put(producto, cantidades[i]);
        }

        Boleta boleta = new Boleta(id, comprador);
        for (Map.Entry<Producto, Integer> linea : compra.entrySet()) {
            boleta.agregarProducto(linea.getKey(), linea.getValue());
        }
        boleta.procesarPago();
        boletas.add(boleta);
        return true;
    }

    public void iniciarMenu() {

        if (scanner == null) {
            scanner = new Scanner(System.in);
        }

        int opcion;
        do {
            System.out.println("\n===== " + NOMBRE_SISTEMA + " =====");
            System.out.println("1. Agregar producto");
            System.out.println("2. Listar productos");
            System.out.println("3. Buscar producto");
            System.out.println("4. Agregar comprador");
            System.out.println("5. Listar compradores");
            System.out.println("6. Ver perfil de comprador");
            System.out.println("7. Realizar venta");
            System.out.println("8. Ver boletas");
            System.out.println("9. Ranking de productos");
            System.out.println("10. Ranking de compradores");
            System.out.println("11. Ordenar productos");
            System.out.println("12. Salir");
            opcion = leerEntero("Seleccione una opción: ");

            try {
                switch (opcion) {
                    case 1:
                        agregarProducto();
                        break;
                    case 2:
                        listarProductos();
                        break;
                    case 3:
                        buscarProducto();
                        break;
                    case 4:
                        agregarComprador();
                        break;
                    case 5:
                        listarCompradores();
                        break;
                    case 6:
                        verPerfilComprador();
                        break;
                    case 7:
                        realizarVenta();
                        break;
                    case 8:
                        verBoletas();
                        break;
                    case 9:
                        rankingProductos();
                        break;
                    case 10:
                        rankingCompradores();
                        break;
                    case 11:
                        ordenarProductos();
                        break;
                    case 12:

                        getGuardador().guardarDatos();
                        System.out.println("Saliendo del sistema...");
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            } catch (CompradorNoEncontradoException | ProductoNoEncontradoException
                     | StockInsuficienteException | DatoInvalidoException e) {

                System.out.println("Error: " + e.getMessage());
            }
        } while (opcion != 12);
    }

    private void agregarProducto() {
        String id = generarIdProducto();
        System.out.println("ID asignado automáticamente: " + id);
        System.out.print("Ingrese denominación: ");
        String denominacion = scanner.nextLine();
        double valorBase = leerDouble("Ingrese valor base: ");

        if (valorBase < PRECIO_MINIMO_PRODUCTO) {
            throw new DatoInvalidoException("El valor base debe ser al menos $" + PRECIO_MINIMO_PRODUCTO);
        }
        int cantidad = leerEntero("Ingrese cantidad disponible: ");

        System.out.println("Seleccione tipo: 1. Lácteo 2. Verdura 3. Limpieza");
        int tipo = leerEntero("Seleccione tipo: ");

        Producto producto = null;
        switch (tipo) {
            case 1:
                System.out.print("¿Requiere frío? (s/n): ");
                boolean frio = scanner.nextLine().equalsIgnoreCase("s");
                producto = new Lacteo(id, denominacion, valorBase, cantidad, Medida.UNIDAD, frio);
                break;
            case 2:
                System.out.print("¿Es orgánica? (s/n): ");
                boolean organica = scanner.nextLine().equalsIgnoreCase("s");
                producto = new Verdura(id, denominacion, valorBase, cantidad, Medida.KILOGRAMO, organica);
                break;
            case 3:
                System.out.print("¿Es tóxico? (s/n): ");
                boolean toxico = scanner.nextLine().equalsIgnoreCase("s");
                producto = new Limpieza(id, denominacion, valorBase, cantidad, Medida.LITRO, toxico);
                break;
            default:
                System.out.println("Tipo inválido.");
                return;
        }

        inv.agregarProducto(producto);
        System.out.println("Producto agregado correctamente.");
    }

    private void listarProductos() {
        System.out.println("\n--- Productos registrados ---");
        ArrayList<Producto> lista = new ArrayList<>(inv.getMapaProductos().values());
        int i = 0;
        while (i < lista.size()) {
            System.out.println(lista.get(i));
            i = i + 1;
        }
    }

    private void buscarProducto() {
        System.out.println("\n--- Buscar producto ---");
        System.out.print("Ingrese ID o nombre del producto: ");
        String criterio = scanner.nextLine().toLowerCase();

        boolean encontrado = false;
        ArrayList<Producto> lista = new ArrayList<>(inv.getMapaProductos().values());
        int i = 0;
        while (i < lista.size()) {
            Producto p = lista.get(i);
            if (p.getIdProducto().toLowerCase().contains(criterio)
                    || p.getDenominacion().toLowerCase().contains(criterio)) {
                System.out.println(p);
                encontrado = true;
            }
            i = i + 1;
        }

        if (!encontrado) {
            throw new ProductoNoEncontradoException("No se encontró producto con ID o nombre: " + criterio);
        }
    }

    private void agregarComprador() {

        String id = generarIdComprador();
        System.out.println("ID asignado automáticamente: " + id);
        System.out.print("Ingrese RUT del comprador: ");
        String rut = scanner.nextLine();
        System.out.print("Ingrese alias/nombre: ");
        String alias = scanner.nextLine();
        clientes.add(new Comprador(id, rut, alias));
        System.out.println("Comprador agregado correctamente.");
    }

    private void listarCompradores() {
        System.out.println("\n--- Compradores registrados ---");
        int i = 0;
        while (i < clientes.size()) {
            System.out.println(clientes.get(i));
            i = i + 1;
        }
    }

    private void verPerfilComprador() {
        System.out.print("Ingrese RUT del comprador: ");
        String rut = scanner.nextLine();

        Comprador comprador = buscarCompradorPorRut(rut);
        if (comprador == null) {
            throw new CompradorNoEncontradoException("No se encontró comprador con RUT: " + rut);
        }

        System.out.println("\n--- Perfil del comprador ---");
        System.out.println(comprador);
        System.out.println("--- Historial de boletas ---");
        ArrayList<Boleta> historial = comprador.getHistorialBoletas();
        if (historial.isEmpty()) {
            System.out.println("El comprador no tiene boletas registradas.");
        }
        int i = 0;
        while (i < historial.size()) {
            System.out.println(historial.get(i));
            i = i + 1;
        }
    }

    private void realizarVenta() {
        System.out.print("Ingrese RUT del comprador: ");
        String rut = scanner.nextLine();

        Comprador comprador = buscarCompradorPorRut(rut);
        if (comprador == null) {

            throw new CompradorNoEncontradoException("No se encontró comprador con RUT: " + rut);
        }

        System.out.print("Ingrese ID del producto: ");
        String idProducto = scanner.nextLine();
        Producto producto = inv.buscarProductoPorId(idProducto);

        if (producto == null) {

            throw new ProductoNoEncontradoException("El producto con ID " + idProducto + " no existe en el inventario.");
        }

        int cantidad = leerEntero("Ingrese cantidad: ");

        if (cantidad > producto.getStock()) {

            throw new StockInsuficienteException(producto.getStock(), cantidad);
        }
        Boleta boleta = new Boleta(generarIdBoleta(), comprador);
        boleta.agregarProducto(producto, cantidad);
        boleta.procesarPago();
        boletas.add(boleta);

        System.out.println("Venta realizada exitosamente.");
    }

    private void verBoletas() {
        System.out.println("\n--- Boletas registradas ---");
        if (boletas.isEmpty()) {
            System.out.println("No hay boletas registradas.");
        }
        int i = 0;
        while (i < boletas.size()) {
            Boleta b = boletas.get(i);
            System.out.println(b + " | Formateado: " + formatearPrecio(b.getTotalPagar()));
            i = i + 1;
        }
    }

    public static String formatearPrecio(double precio) {
        return "$" + String.format("%.2f", precio);
    }

    private void rankingProductos() {
        System.out.println("\n--- Ranking de productos más vendidos ---");
        ArrayList<Producto> lista = new ArrayList<>(inv.getMapaProductos().values());
        lista.sort((p1, p2) -> Double.compare(p2.obtenerCriterioRanking(), p1.obtenerCriterioRanking()));

        int posicion = 1;
        int i = 0;
        while (i < lista.size()) {
            Producto p = lista.get(i);
            System.out.println(posicion + ". " + p.getDenominacion()
                    + " | Vendidos: " + p.getVendidos()
                    + " | Ingresos: " + formatearPrecio(p.obtenerCriterioRanking()));
            posicion = posicion + 1;
            i = i + 1;
        }
    }

    private void rankingCompradores() {
        System.out.println("\n--- Ranking de compradores ---");
        ArrayList<Comprador> lista = new ArrayList<>(clientes);
        lista.sort((c1, c2) -> Double.compare(c2.obtenerCriterioRanking(), c1.obtenerCriterioRanking()));

        int posicion = 1;
        int i = 0;
        while (i < lista.size()) {
            Comprador c = lista.get(i);
            System.out.println(posicion + ". " + c.getAlias()
                    + " | Total gastado: " + formatearPrecio(c.obtenerCriterioRanking()));
            posicion = posicion + 1;
            i = i + 1;
        }
    }

    private void ordenarProductos() {
        System.out.println("\n--- Ordenar productos ---");
        System.out.println("1. Por precio final");
        System.out.println("2. Por stock");
        System.out.println("3. Por tipo");
        int criterio = leerEntero("Seleccione criterio: ");

        ArrayList<Producto> lista = new ArrayList<>(inv.getMapaProductos().values());
        switch (criterio) {
            case 1:
                lista.sort(Comparator.comparingDouble(Producto::calcularPrecio));
                break;
            case 2:
                lista.sort(Comparator.comparingInt(Producto::getStock));
                break;
            case 3:
                lista.sort(Comparator.comparing(this::obtenerTipoProducto));
                break;
            default:
                System.out.println("Criterio no válido.");
                return;
        }

        System.out.println("\n--- Productos ordenados ---");
        int i = 0;
        while (i < lista.size()) {
            Producto p = lista.get(i);
            System.out.println("[" + obtenerTipoProducto(p) + "] " + p);
            i = i + 1;
        }
    }

    private String obtenerTipoProducto(Producto p) {
        if (p instanceof Lacteo) {
            return "Lacteo";
        } else if (p instanceof Verdura) {
            return "Verdura";
        } else if (p instanceof Limpieza) {
            return "Limpieza";
        }
        return "Desconocido";
    }

    public Inventario getInventarioTienda() { return inv; }
    public void setInventarioTienda(Inventario inv) { this.inv = inv; }

    public ArrayList<Comprador> getListaCompradores() { return clientes; }
    public void setListaCompradores(ArrayList<Comprador> clientes) { this.clientes = clientes; }

    public ArrayList<Boleta> getRegistroBoletas() { return boletas; }
    public void setRegistroBoletas(ArrayList<Boleta> boletas) { this.boletas = boletas; }
}
