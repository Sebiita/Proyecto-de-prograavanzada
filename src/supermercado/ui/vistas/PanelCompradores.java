package supermercado.ui.vistas;

import supermercado.modelo.Comprador;
import supermercado.ui.Estilo;
import supermercado.ui.ServicioSupermercadoUI;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings({"serial", "this-escape"})
public class PanelCompradores extends PanelBase {

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "RUT", "Nombre", "Boletas", "Total comprado"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTextField buscar = new JTextField(16);

    public PanelCompradores(ServicioSupermercadoUI servicio) {
        super(servicio);
        add(encabezado("Compradores", "Mantén los datos de clientes y revisa su actividad."), BorderLayout.NORTH);
        JPanel tarjeta = tarjeta();
        tarjeta.setPreferredSize(new Dimension(850, 420));
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));
        JLabel titulo = new JLabel("Registro de clientes");
        titulo.setFont(Estilo.FUENTE_TARJETA);
        titulo.setForeground(Estilo.AZUL);
        JTable tabla = new JTable(modelo);
        Estilo.tabla(tabla);
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setPreferredSize(new Dimension(850, 290));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones.setOpaque(false);
        JButton filtrar = Estilo.boton("Buscar", Estilo.AZUL);
        JButton ficha = Estilo.boton("Ver ficha e historial", Estilo.AZUL_MEDIO);
        acciones.add(new JLabel("Buscar por RUT o nombre"));
        acciones.add(buscar);
        acciones.add(filtrar);
        acciones.add(ficha);

        tarjeta.add(titulo, BorderLayout.NORTH);
        tarjeta.add(desplazamiento, BorderLayout.CENTER);
        tarjeta.add(acciones, BorderLayout.SOUTH);
        JPanel zona = new JPanel(new BorderLayout());
        zona.setOpaque(false);
        zona.add(tarjeta, BorderLayout.NORTH);
        add(zona, BorderLayout.CENTER);
        filtrar.addActionListener(e -> actualizar());
        buscar.addActionListener(e -> actualizar());
        ficha.addActionListener(e -> mostrarFicha(tabla));
    }

    public void actualizar() {
        modelo.setRowCount(0);
        String criterio = buscar.getText().trim().toLowerCase();
        for (Comprador comprador : servicio.compradores()) {
            if (!comprador.getRutComprador().toLowerCase().contains(criterio)
                    && !comprador.getAlias().toLowerCase().contains(criterio)) continue;
            modelo.addRow(new Object[]{comprador.getIdComprador(), comprador.getRutComprador(),
                comprador.getAlias(), comprador.getHistorialBoletas().size(),
                String.format("$%,.0f", comprador.obtenerCriterioRanking())});
        }
    }

    private void mostrarFicha(JTable tabla) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un comprador de la tabla.",
                    "Sin selección", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String rut = String.valueOf(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 1));
        Comprador comprador = servicio.buscarComprador(rut);
        if (comprador == null) return;
        StringBuilder detalle = new StringBuilder();
        detalle.append("ID: ").append(comprador.getIdComprador()).append("\n")
                .append("Nombre: ").append(comprador.getAlias()).append("\n")
                .append("RUT: ").append(comprador.getRutComprador()).append("\n")
                .append("Boletas: ").append(comprador.getHistorialBoletas().size()).append("\n")
                .append("Total comprado: ").append(String.format("$%,.0f", comprador.obtenerCriterioRanking()))
                .append("\n\nHistorial:\n");
        if (comprador.getHistorialBoletas().isEmpty()) {
            detalle.append("Sin compras registradas.");
        } else {
            comprador.getHistorialBoletas().forEach(boleta -> detalle.append(boleta.getIdBoleta())
                    .append(" · ").append(boleta.getListaCompra().size()).append(" artículos · ")
                    .append(String.format("$%,.0f", boleta.getTotalPagar())).append("\n"));
        }
        javax.swing.JTextArea contenido = new javax.swing.JTextArea(detalle.toString(), 14, 42);
        contenido.setEditable(false);
        contenido.setLineWrap(true);
        contenido.setWrapStyleWord(true);
        contenido.setBorder(null);
        JOptionPane.showMessageDialog(this, new JScrollPane(contenido), "Ficha del comprador",
                JOptionPane.INFORMATION_MESSAGE);
    }

}
