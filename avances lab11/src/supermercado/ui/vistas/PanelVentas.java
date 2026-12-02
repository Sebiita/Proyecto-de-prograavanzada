package supermercado.ui.vistas;

import supermercado.modelo.Boleta;
import supermercado.modelo.Producto;
import supermercado.ui.Estilo;
import supermercado.ui.ServicioSupermercadoUI;
import java.awt.BorderLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings({"serial", "this-escape"})
public class PanelVentas extends PanelBase {

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Boleta", "Comprador", "Artículos", "Total", "Oferta"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modelo);

    public PanelVentas(ServicioSupermercadoUI servicio) {
        super(servicio);
        add(encabezado("Boletas y ventas", "Consulta las ventas registradas y revisa el detalle de cada boleta."),
                BorderLayout.NORTH);
        JPanel tarjeta = tarjeta();
        Estilo.tabla(tabla);
        tarjeta.add(new JScrollPane(tabla), BorderLayout.CENTER);
        JButton detalle = Estilo.boton("Ver detalle", Estilo.AZUL);
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.add(detalle, BorderLayout.EAST);
        tarjeta.add(pie, BorderLayout.SOUTH);
        add(tarjeta, BorderLayout.CENTER);
        detalle.addActionListener(e -> mostrarDetalle());
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) mostrarDetalle();
            }
        });
    }

    public void actualizar() {
        modelo.setRowCount(0);
        var boletas = servicio.boletas();
        for (int i = boletas.size() - 1; i >= 0; i--) {
            Boleta boleta = boletas.get(i);
            modelo.addRow(new Object[]{boleta.getIdBoleta(),
                boleta.getComprador() == null ? "Sin comprador" : boleta.getComprador().getAlias(),
                boleta.getListaCompra().size(), String.format("$%,.0f", boleta.getTotalPagar()),
                boleta.getCategoriaOferta()});
        }
    }

    private void mostrarDetalle() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una boleta.", "Sin selección",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0));
        for (Boleta boleta : servicio.boletas()) {
            if (!boleta.getIdBoleta().equals(id)) continue;
            Map<String, Integer> productos = new LinkedHashMap<>();
            for (Producto producto : boleta.getListaCompra()) {
                productos.merge(producto.getDenominacion(), 1, Integer::sum);
            }
            StringBuilder texto = new StringBuilder("Boleta ").append(id).append("\n")
                    .append("Comprador: ").append(boleta.getComprador() == null
                            ? "Sin comprador" : boleta.getComprador().getAlias()).append("\n\n");
            productos.forEach((nombre, cantidad) -> texto.append(cantidad).append(" × ")
                    .append(nombre).append("\n"));
            texto.append("\nOferta: ").append(boleta.getCategoriaOferta())
                    .append("\nTotal: ").append(String.format("$%,.0f", boleta.getTotalPagar()));
            JOptionPane.showMessageDialog(this, texto.toString(), "Detalle de boleta",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
    }
}
