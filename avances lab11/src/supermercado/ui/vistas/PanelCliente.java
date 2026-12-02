package supermercado.ui.vistas;

import supermercado.excepciones.DatoInvalidoException;
import supermercado.excepciones.StockInsuficienteException;
import supermercado.modelo.Boleta;
import supermercado.modelo.Comprador;
import supermercado.modelo.Producto;
import supermercado.ui.Estilo;
import supermercado.ui.ServicioSupermercadoUI;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings({"serial", "this-escape"})
public class PanelCliente extends PanelBase {

    private final Comprador comprador;
    private final Map<Producto, Integer> carrito = new LinkedHashMap<>();
    private final JTextField buscar = new JTextField(16);
    private final JComboBox<String> orden = new JComboBox<>(new String[]{"Nombre", "Precio", "Stock", "Tipo"});
    private final JSpinner cantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final JLabel total = new JLabel();
    private final DefaultTableModel productosModelo = modelo(
            "ID", "Producto", "Tipo", "Precio", "Stock", "Unidad");
    private final DefaultTableModel carritoModelo = modelo("ID", "Producto", "Cantidad", "Precio unitario", "Subtotal");
    private final DefaultTableModel historialModelo = modelo("Boleta", "Artículos", "Total", "Oferta");
    private final JTable productosTabla = new JTable(productosModelo);
    private final JTable carritoTabla = new JTable(carritoModelo);
    private final JTable historialTabla = new JTable(historialModelo);

    public PanelCliente(ServicioSupermercadoUI servicio, Comprador comprador) {
        super(servicio);
        this.comprador = comprador;
        JTabbedPane pestañas = new JTabbedPane();
        pestañas.setBackground(Estilo.FONDO);
        pestañas.setForeground(Estilo.TEXTO);
        pestañas.addTab("Productos", pestañaProductos());
        pestañas.addTab("Mi carrito", pestañaCarrito());
        pestañas.addTab("Mis compras", pestañaHistorial());
        add(pestañas, BorderLayout.CENTER);
    }

    private DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }

    private JPanel pestañaProductos() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtros.add(new JLabel("Buscar producto"));
        filtros.add(buscar);
        JButton filtrar = Estilo.boton("Buscar", Estilo.AZUL);
        JButton ordenar = Estilo.boton("Ordenar", Estilo.AZUL_MEDIO);
        filtros.add(filtrar);
        filtros.add(new JLabel("Ordenar por"));
        filtros.add(orden);
        filtros.add(ordenar);

        Estilo.tabla(productosTabla);
        JButton agregar = Estilo.boton("Añadir al carrito", Estilo.TURQUESA);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        acciones.add(new JLabel("Cantidad"));
        acciones.add(cantidad);
        acciones.add(agregar);
        panel.add(filtros, BorderLayout.NORTH);
        panel.add(new JScrollPane(productosTabla), BorderLayout.CENTER);
        panel.add(acciones, BorderLayout.SOUTH);
        filtrar.addActionListener(e -> actualizarProductos());
        buscar.addActionListener(e -> actualizarProductos());
        ordenar.addActionListener(e -> actualizarProductos());
        agregar.addActionListener(e -> agregarAlCarrito());
        return panel;
    }

    private JPanel pestañaCarrito() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        Estilo.tabla(carritoTabla);
        JPanel pie = new JPanel(new BorderLayout(8, 8));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton quitar = Estilo.boton("Quitar seleccionado", Estilo.AZUL);
        JButton vaciar = Estilo.boton("Vaciar carrito", Estilo.AZUL);
        acciones.add(quitar);
        acciones.add(vaciar);
        JPanel pago = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton comprar = Estilo.boton("Confirmar compra", Estilo.TURQUESA);
        pago.add(total);
        pago.add(comprar);
        pie.add(acciones, BorderLayout.WEST);
        pie.add(pago, BorderLayout.EAST);
        panel.add(new JScrollPane(carritoTabla), BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);
        quitar.addActionListener(e -> quitarSeleccionado());
        vaciar.addActionListener(e -> { carrito.clear(); actualizarCarrito(); });
        comprar.addActionListener(e -> comprar());
        return panel;
    }

    private JPanel pestañaHistorial() {
        JPanel panel = new JPanel(new BorderLayout());
        Estilo.tabla(historialTabla);
        panel.add(new JScrollPane(historialTabla), BorderLayout.CENTER);
        historialTabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) mostrarDetalleCompra();
            }
        });
        return panel;
    }

    public void actualizar() {
        actualizarProductos();
        actualizarCarrito();
        actualizarHistorial();
    }

    private void actualizarProductos() {
        productosModelo.setRowCount(0);
        String criterio = buscar.getText().trim().toLowerCase();
        for (Producto producto : servicio.ordenarProductos((String) orden.getSelectedItem())) {
            if (producto.getStock() <= 0) continue;
            if (!producto.getDenominacion().toLowerCase().contains(criterio)
                    && !producto.getIdProducto().toLowerCase().contains(criterio)) continue;
            productosModelo.addRow(new Object[]{producto.getIdProducto(), producto.getDenominacion(),
                producto.getClass().getSimpleName(), String.format("$%,.0f", producto.calcularPrecio()),
                producto.getStock(), producto.getUnidad()});
        }
    }

    private void agregarAlCarrito() {
        int fila = productosTabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto.", "Sin selección",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(productosModelo.getValueAt(productosTabla.convertRowIndexToModel(fila), 0));
        Producto producto = servicio.buscarProducto(id);
        int unidades = (Integer) cantidad.getValue();
        int enCarrito = carrito.getOrDefault(producto, 0);
        if (producto == null || enCarrito + unidades > producto.getStock()) {
            JOptionPane.showMessageDialog(this, "La cantidad supera el stock disponible.",
                    "Stock insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        }
        carrito.put(producto, enCarrito + unidades);
        actualizarCarrito();
        JOptionPane.showMessageDialog(this, "Producto añadido al carrito.", "Carrito actualizado",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void actualizarCarrito() {
        carritoModelo.setRowCount(0);
        for (Map.Entry<Producto, Integer> linea : carrito.entrySet()) {
            double totalLinea = linea.getKey().calcularPrecio() * linea.getValue();
            carritoModelo.addRow(new Object[]{linea.getKey().getIdProducto(),
                linea.getKey().getDenominacion(), linea.getValue(),
                String.format("$%,.0f", linea.getKey().calcularPrecio()),
                String.format("$%,.0f", totalLinea)});
        }
        Boleta.EvaluacionOferta evaluacion = Boleta.evaluarOferta(carrito);
        total.setText("Oferta automática: " + evaluacion.getCategoria()
                + " · Total aprox.: " + String.format("$%,.0f", evaluacion.getTotal()));
    }

    private void quitarSeleccionado() {
        int fila = carritoTabla.getSelectedRow();
        if (fila < 0) return;
        String id = String.valueOf(carritoModelo.getValueAt(carritoTabla.convertRowIndexToModel(fila), 0));
        carrito.keySet().removeIf(producto -> producto.getIdProducto().equals(id));
        actualizarCarrito();
    }

    private void comprar() {
        if (carrito.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Añade productos antes de confirmar la compra.",
                    "Carrito vacío", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                total.getText() + "\n¿Confirmar la compra?", "Confirmar compra",
                JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) return;
        try {
            Boleta boleta = servicio.registrarVenta(comprador, new LinkedHashMap<>(carrito));
            carrito.clear();
            actualizar();
            JOptionPane.showMessageDialog(this, "Compra registrada. Boleta " + boleta.getIdBoleta()
                    + " · Total " + String.format("$%,.0f", boleta.getTotalPagar()),
                    "Compra realizada", JOptionPane.INFORMATION_MESSAGE);
        } catch (DatoInvalidoException | StockInsuficienteException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo completar la compra",
                    JOptionPane.WARNING_MESSAGE);
            actualizarProductos();
        }
    }

    private void actualizarHistorial() {
        historialModelo.setRowCount(0);
        var boletas = comprador.getHistorialBoletas();
        for (int i = boletas.size() - 1; i >= 0; i--) {
            Boleta boleta = boletas.get(i);
            historialModelo.addRow(new Object[]{boleta.getIdBoleta(), boleta.getListaCompra().size(),
                String.format("$%,.0f", boleta.getTotalPagar()), boleta.getCategoriaOferta()});
        }
    }

    private void mostrarDetalleCompra() {
        int fila = historialTabla.getSelectedRow();
        if (fila < 0) return;
        String id = String.valueOf(historialModelo.getValueAt(historialTabla.convertRowIndexToModel(fila), 0));
        for (Boleta boleta : comprador.getHistorialBoletas()) {
            if (!boleta.getIdBoleta().equals(id)) continue;
            StringBuilder detalle = new StringBuilder("Boleta ").append(id).append("\n");
            for (Producto producto : boleta.getListaCompra()) {
                detalle.append("• ").append(producto.getDenominacion()).append(" · ")
                        .append(String.format("$%,.0f", producto.calcularPrecio())).append("\n");
            }
            detalle.append("\nOferta: ").append(boleta.getCategoriaOferta())
                    .append("\nTotal: ").append(String.format("$%,.0f", boleta.getTotalPagar()));
            JOptionPane.showMessageDialog(this, detalle.toString(), "Detalle de compra",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
    }
}
