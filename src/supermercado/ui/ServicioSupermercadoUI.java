package supermercado.ui;

import supermercado.enums.CategoriaOferta;
import supermercado.excepciones.DatoInvalidoException;
import supermercado.excepciones.StockInsuficienteException;
import supermercado.modelo.Boleta;
import supermercado.modelo.Comprador;
import supermercado.modelo.Producto;
import supermercado.sistema.ControladorSupermercado;
import java.util.ArrayList;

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

    public Boleta registrarVenta(Comprador comprador, Producto producto, int cantidad,
                                 CategoriaOferta oferta) {
        if (comprador == null || producto == null || oferta == null) {
            throw new DatoInvalidoException("Seleccione comprador, producto y oferta.");
        }
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad debe ser mayor que cero.");
        }
        if (cantidad > producto.getStock()) {
            throw new StockInsuficienteException(producto.getStock(), cantidad);
        }

        Boleta boleta = new Boleta(ControladorSupermercado.generarIdBoleta(), comprador, oferta);
        boleta.agregarProducto(producto, cantidad);
        boleta.procesarPago();
        controlador.getRegistroBoletas().add(boleta);
        guardar();
        return boleta;
    }

    public void guardar() {
        controlador.getGuardador().guardarDatos();
    }
}
