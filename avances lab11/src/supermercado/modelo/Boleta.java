package supermercado.modelo;

import supermercado.enums.CategoriaOferta;
import supermercado.excepciones.DatoInvalidoException;
import supermercado.util.Validador;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class Boleta implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final double REBAJA_PORCENTUAL = 0.10;
    private static final double MINIMO_REBAJA_PORCENTUAL = 15000;

    private String idBoleta;
    private Comprador comprador;
    private ArrayList<Producto> listaCompra;
    private double totalPagar;
    private CategoriaOferta categoriaOferta;

    public static final class EvaluacionOferta {
        private final CategoriaOferta categoria;
        private final double subtotal;
        private final double descuento;
        private final double total;

        private EvaluacionOferta(CategoriaOferta categoria, double subtotal, double descuento) {
            this.categoria = categoria;
            this.subtotal = subtotal;
            this.descuento = descuento;
            this.total = subtotal - descuento;
        }

        public CategoriaOferta getCategoria() { return categoria; }
        public double getSubtotal() { return subtotal; }
        public double getDescuento() { return descuento; }
        public double getTotal() { return total; }
    }

    public static EvaluacionOferta evaluarOferta(Map<Producto, Integer> productos) {
        double subtotal = 0;
        double descuentoDosPorUno = 0;

        for (Map.Entry<Producto, Integer> linea : productos.entrySet()) {
            Producto producto = linea.getKey();
            Integer cantidad = linea.getValue();
            if (producto == null || cantidad == null || cantidad <= 0) {
                throw new DatoInvalidoException("Revise los productos y cantidades del carrito.");
            }
            double precio = producto.calcularPrecio();
            subtotal += precio * cantidad;
            descuentoDosPorUno += (cantidad / 2) * precio;
        }

        double descuentoPorcentaje = subtotal >= MINIMO_REBAJA_PORCENTUAL
                ? subtotal * REBAJA_PORCENTUAL : 0;
        boolean dosPorUnoDisponible = descuentoDosPorUno > 0;
        boolean rebajaDisponible = descuentoPorcentaje > 0;

        if (dosPorUnoDisponible && rebajaDisponible) {
            if (descuentoDosPorUno <= descuentoPorcentaje) {
                return new EvaluacionOferta(CategoriaOferta.DOS_POR_UNO, subtotal, descuentoDosPorUno);
            }
            return new EvaluacionOferta(CategoriaOferta.REBAJA_PORCENTUAL, subtotal, descuentoPorcentaje);
        }
        if (dosPorUnoDisponible) {
            return new EvaluacionOferta(CategoriaOferta.DOS_POR_UNO, subtotal, descuentoDosPorUno);
        }
        if (rebajaDisponible) {
            return new EvaluacionOferta(CategoriaOferta.REBAJA_PORCENTUAL, subtotal, descuentoPorcentaje);
        }
        return new EvaluacionOferta(CategoriaOferta.SIN_OFERTA, subtotal, 0);
    }

    public Boleta(String idBoleta, Comprador comprador) {
        Validador.validarNoVacio(idBoleta, "El ID de la boleta no puede ser vacío.");

        this.idBoleta = idBoleta;
        this.comprador = comprador;
        this.categoriaOferta = CategoriaOferta.SIN_OFERTA;
        this.listaCompra = new ArrayList<>();
        this.totalPagar = 0.0;
    }

    public void agregarProducto(Producto producto, int cantidad) {
        Validador.validarNoNulo(producto, "El producto a agregar no puede ser nulo.");
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad debe ser mayor a cero.");
        }
        int i = 0;
        while (i < cantidad) {
            listaCompra.add(producto);
            i = i + 1;
        }
    }

    public void procesarPago() {
        if (listaCompra.isEmpty()) {
            throw new DatoInvalidoException("No se puede procesar una boleta sin productos.");
        }

        Map<Producto, Integer> cantidades = new LinkedHashMap<>();
        int i = 0;
        while (i < listaCompra.size()) {
            cantidades.merge(listaCompra.get(i), 1, Integer::sum);
            i = i + 1;
        }

        EvaluacionOferta evaluacion = evaluarOferta(cantidades);
        this.categoriaOferta = evaluacion.getCategoria();
        this.totalPagar = evaluacion.getTotal();

        i = 0;
        while (i < listaCompra.size()) {
            listaCompra.get(i).descontarStock(1);
            i = i + 1;
        }

        if (comprador != null) {
            comprador.agregarBoleta(this);
        }

        System.out.println("Boleta " + idBoleta + " procesada. Total: $" + String.format("%.2f", totalPagar));
    }

    @Override
    public String toString() {
        return "Boleta " + idBoleta
                + " | Comprador: " + (comprador != null ? comprador.getAlias() : "N/A")
                + " | Productos: " + listaCompra.size()
                + " | Total: $" + String.format("%.2f", totalPagar)
                + " | Oferta: " + categoriaOferta;
    }

    public String getIdBoleta() { return idBoleta; }
    public void setIdBoleta(String idBoleta) {
        Validador.validarNoVacio(idBoleta, "El ID de la boleta no puede ser vacío.");
        this.idBoleta = idBoleta;
    }

    public Comprador getComprador() { return comprador; }
    public void setComprador(Comprador comprador) { this.comprador = comprador; }

    public ArrayList<Producto> getListaCompra() { return listaCompra; }
    public void setListaCompra(ArrayList<Producto> listaCompra) { this.listaCompra = listaCompra; }

    public double getTotalPagar() { return totalPagar; }
    public void setTotalPagar(double totalPagar) { this.totalPagar = totalPagar; }

    public CategoriaOferta getCategoriaOferta() { return categoriaOferta; }
}
