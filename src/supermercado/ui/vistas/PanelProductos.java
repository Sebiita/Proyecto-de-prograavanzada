package supermercado.ui.vistas;

import supermercado.modelo.Producto;
import supermercado.enums.Medida;
import supermercado.excepciones.DatoInvalidoException;
import supermercado.ui.Estilo;
import supermercado.ui.ServicioSupermercadoUI;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings({"serial", "this-escape"})
public class PanelProductos extends PanelBase {

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Producto", "Tipo", "Precio final", "Stock", "Unidad", "Vendidos"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTextField buscar = new JTextField(18);
    private final JComboBox<String> orden = new JComboBox<>(new String[]{"Nombre", "Precio", "Stock", "Tipo"});

    public PanelProductos(ServicioSupermercadoUI servicio) {
        super(servicio);
        add(encabezado("Productos", "Consulta el catálogo y las existencias."), BorderLayout.NORTH);

        JPanel tarjeta = tarjeta();
        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        busqueda.setOpaque(false);
        JButton filtrar = Estilo.boton("Buscar", Estilo.AZUL);
        JButton ordenar = Estilo.boton("Ordenar", Estilo.AZUL_MEDIO);
        JButton agregar = Estilo.boton("＋ Agregar producto", Estilo.TURQUESA);
        busqueda.add(new JLabel("Filtrar"));
        busqueda.add(buscar);
        busqueda.add(filtrar);
        busqueda.add(new JLabel("Ordenar por"));
        busqueda.add(orden);
        busqueda.add(ordenar);
        busqueda.add(agregar);

        JTable tabla = new JTable(modelo);
        Estilo.tabla(tabla);
        tarjeta.add(busqueda, BorderLayout.NORTH);
        tarjeta.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(tarjeta, BorderLayout.CENTER);

        filtrar.addActionListener(e -> cargarTabla());
        buscar.addActionListener(e -> cargarTabla());
        ordenar.addActionListener(e -> cargarTabla());
        agregar.addActionListener(e -> agregarProducto());
    }

    public void cargarTabla() {
        modelo.setRowCount(0);
        String criterio = buscar.getText().trim().toLowerCase();

        for (Producto producto : servicio.ordenarProductos((String) orden.getSelectedItem())) {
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

    private void agregarProducto() {
        JTextField nombre = new JTextField(18);
        JSpinner precio = new JSpinner(new SpinnerNumberModel(1000.0, 1.0, 100000000.0, 100.0));
        JSpinner stock = new JSpinner(new SpinnerNumberModel(1, 0, 1000000, 1));
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Lácteo", "Verdura", "Limpieza"});
        JComboBox<Medida> unidad = new JComboBox<>(Medida.values());
        JCheckBox atributo = new JCheckBox("Sí");
        JLabel etiquetaAtributo = new JLabel("Requiere frío");
        tipo.addActionListener(e -> etiquetaAtributo.setText(switch ((String) tipo.getSelectedItem()) {
            case "Verdura" -> "Es orgánica";
            case "Limpieza" -> "Es tóxico";
            default -> "Requiere frío";
        }));
        JPanel formulario = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Nombre")); formulario.add(nombre);
        formulario.add(new JLabel("Precio base")); formulario.add(precio);
        formulario.add(new JLabel("Stock inicial")); formulario.add(stock);
        formulario.add(new JLabel("Tipo")); formulario.add(tipo);
        formulario.add(new JLabel("Unidad")); formulario.add(unidad);
        formulario.add(etiquetaAtributo); formulario.add(atributo);
        int respuesta = JOptionPane.showConfirmDialog(this, formulario, "Agregar producto",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) return;
        try {
            Producto creado = servicio.agregarProducto(nombre.getText(),
                    ((Number) precio.getValue()).doubleValue(), (Integer) stock.getValue(),
                    (String) tipo.getSelectedItem(), (Medida) unidad.getSelectedItem(), atributo.isSelected());
            cargarTabla();
            JOptionPane.showMessageDialog(this, "Producto agregado con ID " + creado.getIdProducto(),
                    "Producto registrado", JOptionPane.INFORMATION_MESSAGE);
        } catch (DatoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Datos inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }
}
