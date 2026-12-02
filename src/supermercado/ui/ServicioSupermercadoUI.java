package supermercado.ui;

import supermercado.excepciones.DatoInvalidoException;
import supermercado.excepciones.StockInsuficienteException;
import supermercado.modelo.Boleta;
import supermercado.modelo.Comprador;
import supermercado.modelo.Lacteo;
import supermercado.modelo.Limpieza;
import supermercado.modelo.Producto;
import supermercado.modelo.Verdura;
import supermercado.enums.Medida;
import supermercado.sistema.ControladorSupermercado;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class ServicioSupermercadoUI {

    private final ControladorSupermercado controlador;

    public ServicioSupermercadoUI(ControladorSupermercado controlador) {
        this.controlador = controlador;
    }

    public ArrayList<Producto> productos() {
        return new ArrayList<>(controlador.getInventarioTienda().getMapaProductos().values());
    }

    public ArrayList<Comprador> compradores() {
        return new ArrayList<>(controlador.getListaCompradores());
    }

    public ArrayList<Boleta> boletas() {
        return new ArrayList<>(controlador.getRegistroBoletas());
    }

    public ArrayList<Producto> productosRankeados() {
        ArrayList<Producto> lista = productos();
        lista.sort((producto1, producto2) -> Double.compare(
                producto2.obtenerCriterioRanking(), producto1.obtenerCriterioRanking()));
        return lista;
    }

    public ArrayList<Comprador> compradoresRankeados() {
        ArrayList<Comprador> lista = compradores();
        lista.sort((comprador1, comprador2) -> Double.compare(
                comprador2.obtenerCriterioRanking(), comprador1.obtenerCriterioRanking()));
        return lista;
    }

    public Comprador buscarComprador(String rut) {
        if (rut == null) return null;
        for (Comprador comprador : compradores()) {
            if (comprador.getRutComprador().equalsIgnoreCase(rut.trim())) return comprador;
        }
        return null;
    }

    public Producto buscarProducto(String id) {
        return controlador.getInventarioTienda().buscarProductoPorId(id);
    }

    public ArrayList<Producto> ordenarProductos(String criterio) {
        ArrayList<Producto> lista = productos();
        Comparator<Producto> comparador;
        if ("Precio".equals(criterio)) {
            comparador = Comparator.comparingDouble(Producto::calcularPrecio);
        } else if ("Stock".equals(criterio)) {
            comparador = Comparator.comparingInt(Producto::getStock);
        } else if ("Tipo".equals(criterio)) {
            comparador = Comparator.comparing(p -> p.getClass().getSimpleName());
        } else {
            comparador = Comparator.comparing(Producto::getDenominacion, String.CASE_INSENSITIVE_ORDER);
        }
        lista.sort(comparador);
        return lista;
    }

    public Map<String, Integer> clientesPorProducto() {
        Map<String, Set<String>> compradores = new HashMap<>();
        for (Boleta boleta : boletas()) {
            Comprador comprador = boleta.getComprador();
            if (comprador == null) continue;
            for (Producto producto : boleta.getListaCompra()) {
                compradores.computeIfAbsent(producto.getIdProducto(), k -> new HashSet<>())
                        .add(comprador.getIdComprador());
            }
        }
        Map<String, Integer> cantidades = new HashMap<>();
        for (Producto producto : productos()) {
            cantidades.put(producto.getIdProducto(),
                    compradores.getOrDefault(producto.getIdProducto(), Set.of()).size());
        }
        return cantidades;
    }

    public Producto agregarProducto(String nombre, double precio, int stock, String tipo,
                                    Medida unidad, boolean atributo) {
        if (nombre == null || nombre.trim().isEmpty() || precio < 1 || stock < 0 || unidad == null) {
            throw new DatoInvalidoException("Ingrese nombre, precio válido, stock y unidad.");
        }
        String id = ControladorSupermercado.generarIdProducto();
        Producto producto;
        switch (tipo) {
            case "Lácteo": producto = new Lacteo(id, nombre.trim(), precio, stock, unidad, atributo); break;
            case "Verdura": producto = new Verdura(id, nombre.trim(), precio, stock, unidad, atributo); break;
            case "Limpieza": producto = new Limpieza(id, nombre.trim(), precio, stock, unidad, atributo); break;
            default: throw new DatoInvalidoException("Seleccione un tipo de producto válido.");
        }
        controlador.getInventarioTienda().agregarProducto(producto);
        guardar();
        return producto;
    }

    public void agregarComprador(String rut, String alias) {
        if (rut == null || rut.trim().isEmpty() || alias == null || alias.trim().isEmpty()) {
            throw new DatoInvalidoException("RUT y nombre del comprador son obligatorios.");
        }
        for (Comprador existente : controlador.getListaCompradores()) {
            if (existente.getRutComprador().equalsIgnoreCase(rut.trim())) {
                throw new DatoInvalidoException("Ya existe un comprador con ese RUT.");
            }
        }
        Comprador comprador = new Comprador(ControladorSupermercado.generarIdComprador(),
                rut.trim(), alias.trim());
        controlador.getListaCompradores().add(comprador);
        guardar();
    }

    public Boleta registrarVenta(Comprador comprador, Producto producto, int cantidad) {
        if (producto == null) {
            throw new DatoInvalidoException("Seleccione un producto.");
        }
        Map<Producto, Integer> compra = new LinkedHashMap<>();
        compra.put(producto, cantidad);
        return registrarVenta(comprador, compra);
    }

    public Boleta registrarVenta(Comprador comprador, Map<Producto, Integer> compra) {
        if (comprador == null) {
            throw new DatoInvalidoException("Seleccione un comprador.");
        }
        if (compra == null || compra.isEmpty()) {
            throw new DatoInvalidoException("El carrito no tiene productos.");
        }
        for (Map.Entry<Producto, Integer> linea : compra.entrySet()) {
            Producto producto = linea.getKey();
            Integer cantidad = linea.getValue();
            if (producto == null || cantidad == null || cantidad <= 0) {
                throw new DatoInvalidoException("Revise los productos y cantidades del carrito.");
            }
            Producto inventario = buscarProducto(producto.getIdProducto());
            if (inventario == null) {
                throw new DatoInvalidoException("El producto ya no está en el inventario.");
            }
            if (cantidad > inventario.getStock()) {
                throw new StockInsuficienteException(inventario.getStock(), cantidad);
            }
        }

        Boleta boleta = new Boleta(ControladorSupermercado.generarIdBoleta(), comprador);
        for (Map.Entry<Producto, Integer> linea : compra.entrySet()) {
            Producto inventario = buscarProducto(linea.getKey().getIdProducto());
            boleta.agregarProducto(inventario, linea.getValue());
        }
        boleta.procesarPago();
        controlador.getRegistroBoletas().add(boleta);
        guardar();
        return boleta;
    }

    public void guardar() {
        controlador.getGuardador().guardarDatos();
    }
}
