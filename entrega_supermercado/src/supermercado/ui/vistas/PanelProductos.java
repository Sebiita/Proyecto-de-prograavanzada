package supermercado.ui.vistas;

import supermercado.modelo.Producto;
import supermercado.ui.Estilo;
import supermercado.ui.ServicioSupermercadoUI;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings({"serial", "this-escape"})
public class PanelProductos extends PanelBase {

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Producto", "Tipo", "Precio final", "Stock", "Unidad", "Vendidos"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTextField buscar = new JTextField(18);

    public PanelProductos(ServicioSupermercadoUI servicio) {
        super(servicio);
        add(encabezado("Productos", "Consulta el catálogo y las existencias."), BorderLayout.NORTH);

        JPanel tarjeta = tarjeta();
        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        busqueda.setOpaque(false);
        JButton filtrar = Estilo.boton("Buscar", Estilo.AZUL);
        busqueda.add(new JLabel("Filtrar"));
        busqueda.add(buscar);
        busqueda.add(filtrar);

        JTable tabla = new JTable(modelo);
        Estilo.tabla(tabla);
        tarjeta.add(busqueda, BorderLayout.NORTH);
        tarjeta.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(tarjeta, BorderLayout.CENTER);

        filtrar.addActionListener(e -> cargarTabla());
        buscar.addActionListener(e -> cargarTabla());
    }

    public void cargarTabla() {
        modelo.setRowCount(0);
        String criterio = buscar.getText().trim().toLowerCase();

        for (Producto producto : servicio.productos()) {
            boolean coincideNombre = producto.getDenominacion().toLowerCase().contains(criterio);
            boolean coincideId = producto.getIdProducto().toLowerCase().contains(criterio);
            if (!criterio.isEmpty() && !coincideNombre && !coincideId) {
                continue;
            }

            modelo.addRow(new Object[]{producto.getIdProducto(), producto.getDenominacion(),
                producto.getClass().getSimpleName(), String.format("$%,.0f", producto.calcularPrecio()),
                producto.getStock(), producto.getUnidad(), producto.getVendidos()});
        }
    }
}
