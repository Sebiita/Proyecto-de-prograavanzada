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
import javax.swing.JComponent;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings({"serial", "this-escape"})
public class PanelRankings extends PanelBase {

    private final DefaultTableModel modeloProductos = new DefaultTableModel(
            new Object[]{"Puesto", "Producto", "Unidades vendidas", "Compradores", "Ingresos estimados"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final DefaultTableModel modeloCompradores = new DefaultTableModel(
            new Object[]{"Puesto", "Comprador", "Boletas", "Total gastado"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final DefaultCategoryDataset datosProductos = new DefaultCategoryDataset();
    private final DefaultCategoryDataset unidadesProductos = new DefaultCategoryDataset();
    private final DefaultCategoryDataset datosCompradores = new DefaultCategoryDataset();

    public PanelRankings(ServicioSupermercadoUI servicio) {
        super(servicio);
        add(encabezado("Informes y rankings", "Ventas por producto, cantidad de compradores y gasto de clientes."),
                BorderLayout.NORTH);

        JTabbedPane pestañas = new JTabbedPane();
        pestañas.setBackground(Estilo.FONDO);
        pestañas.setForeground(Estilo.TEXTO);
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

        var graficoIngresos = ChartFactory.createBarChart(
                "Ingresos estimados por producto", "Producto", "Ingresos ($)", datosProductos);
        Estilo.temaGrafico(graficoIngresos, Estilo.TURQUESA);
        ChartPanel ingresos = new ChartPanel(graficoIngresos);
        ingresos.setBackground(Estilo.BLANCO);
        ingresos.setPreferredSize(new Dimension(900, 280));
        var graficoUnidades = ChartFactory.createBarChart(
                "Unidades vendidas", "Producto", "Unidades", unidadesProductos);
        Estilo.temaGrafico(graficoUnidades, Estilo.NARANJA);
        ChartPanel unidades = new ChartPanel(graficoUnidades);
        unidades.setBackground(Estilo.BLANCO);
        unidades.setPreferredSize(new Dimension(900, 280));
        JTabbedPane graficos = new JTabbedPane();
        graficos.setBackground(Estilo.FONDO);
        graficos.setForeground(Estilo.TEXTO);
        graficos.addTab("Ingresos", ingresos);
        graficos.addTab("Más vendidos", unidades);

        return crearPanelDividido(desplazamiento, graficos);
    }

    private JPanel crearPestañaCompradores() {
        JTable tabla = new JTable(modeloCompradores);
        Estilo.tabla(tabla);
        JScrollPane desplazamiento = new JScrollPane(tabla);

        var graficoGastos = ChartFactory.createBarChart(
                "Gastos por comprador", "Comprador", "Total gastado ($)", datosCompradores);
        Estilo.temaGrafico(graficoGastos, Estilo.AZUL_MEDIO);
        ChartPanel grafico = new ChartPanel(graficoGastos);
        grafico.setBackground(Estilo.BLANCO);
        grafico.setPreferredSize(new Dimension(900, 280));

        return crearPanelDividido(desplazamiento, grafico);
    }

    private JPanel crearPanelDividido(JScrollPane tabla, JComponent grafico) {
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
        unidadesProductos.clear();
        var clientesPorProducto = servicio.clientesPorProducto();

        int puesto = 1;
        for (Producto producto : servicio.productosRankeados()) {
            double valorRanking = producto.obtenerCriterioRanking();
            modeloProductos.addRow(new Object[]{puesto, producto.getDenominacion(),
                producto.getVendidos(), clientesPorProducto.getOrDefault(producto.getIdProducto(), 0),
                String.format("$%,.0f", valorRanking)});
            datosProductos.addValue(valorRanking, "Valor de ranking",
                    producto.getDenominacion() + " (" + producto.getIdProducto() + ")");
            puesto++;
        }
        var masVendidos = servicio.productos();
        masVendidos.sort((primero, segundo) -> Integer.compare(segundo.getVendidos(), primero.getVendidos()));
        for (Producto producto : masVendidos) {
            unidadesProductos.addValue(producto.getVendidos(), "Unidades",
                    producto.getDenominacion() + " (" + producto.getIdProducto() + ")");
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
