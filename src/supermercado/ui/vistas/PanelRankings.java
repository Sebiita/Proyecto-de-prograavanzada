package supermercado.ui.vistas;

import supermercado.modelo.Comprador;
import supermercado.modelo.Producto;
import supermercado.ui.Estilo;
import supermercado.ui.ServicioSupermercadoUI;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.data.category.DefaultCategoryDataset;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JSplitPane;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings({"serial", "this-escape"})
public class PanelRankings extends PanelBase {

    private final DefaultTableModel modeloProductos = new DefaultTableModel(
            new Object[]{"Puesto", "Producto", "Vendidos", "Valor de ranking"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final DefaultTableModel modeloCompradores = new DefaultTableModel(
            new Object[]{"Puesto", "Comprador", "Boletas", "Total gastado"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final DefaultCategoryDataset datosProductos = new DefaultCategoryDataset();
    private final DefaultCategoryDataset datosCompradores = new DefaultCategoryDataset();

    public PanelRankings(ServicioSupermercadoUI servicio) {
        super(servicio);
        add(encabezado("Rankings", "Productos por ventas estimadas y compradores por total gastado."),
                BorderLayout.NORTH);

        JTabbedPane pestañas = new JTabbedPane();
        pestañas.addTab("Productos", crearPestañaProductos());
        pestañas.addTab("Compradores", crearPestañaCompradores());
        add(pestañas, BorderLayout.CENTER);
    }

    public void actualizar() {
        cargarRankingProductos();
        cargarRankingCompradores();
    }

    private JPanel crearPestañaProductos() {
        JTable tabla = new JTable(modeloProductos);
        Estilo.tabla(tabla);
        JScrollPane desplazamiento = new JScrollPane(tabla);

        ChartPanel grafico = new ChartPanel(ChartFactory.createBarChart(
                "Ranking de productos", "Producto", "Valor de ranking ($)", datosProductos));
        grafico.setPreferredSize(new Dimension(900, 280));

        return crearPanelDividido(desplazamiento, grafico);
    }

    private JPanel crearPestañaCompradores() {
        JTable tabla = new JTable(modeloCompradores);
        Estilo.tabla(tabla);
        JScrollPane desplazamiento = new JScrollPane(tabla);

        ChartPanel grafico = new ChartPanel(ChartFactory.createBarChart(
                "Gastos por comprador", "Comprador", "Total gastado ($)", datosCompradores));
        grafico.setPreferredSize(new Dimension(900, 280));

        return crearPanelDividido(desplazamiento, grafico);
    }

    private JPanel crearPanelDividido(JScrollPane tabla, ChartPanel grafico) {
        JSplitPane division = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tabla, grafico);
        division.setResizeWeight(0.42);
        division.setBorder(null);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(division, BorderLayout.CENTER);
        return panel;
    }

    private void cargarRankingProductos() {
        modeloProductos.setRowCount(0);
        datosProductos.clear();

        int puesto = 1;
        for (Producto producto : servicio.productosRankeados()) {
            double valorRanking = producto.obtenerCriterioRanking();
            modeloProductos.addRow(new Object[]{puesto, producto.getDenominacion(),
                producto.getVendidos(), String.format("$%,.0f", valorRanking)});
            datosProductos.addValue(valorRanking, "Valor de ranking",
                    producto.getDenominacion() + " (" + producto.getIdProducto() + ")");
            puesto++;
        }
    }

    private void cargarRankingCompradores() {
        modeloCompradores.setRowCount(0);
        datosCompradores.clear();

        int puesto = 1;
        for (Comprador comprador : servicio.compradoresRankeados()) {
            double totalGastado = comprador.obtenerCriterioRanking();
            modeloCompradores.addRow(new Object[]{puesto, comprador.getAlias(),
                comprador.getHistorialBoletas().size(), String.format("$%,.0f", totalGastado)});
            datosCompradores.addValue(totalGastado, "Total gastado",
                    comprador.getAlias() + " (" + comprador.getIdComprador() + ")");
            puesto++;
        }
    }
}
