package supermercado.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;

public final class Estilo {

    public static final Color FONDO = new Color(255, 248, 232);
    public static final Color BLANCO = Color.WHITE;
    public static final Color AZUL = new Color(29, 70, 49);
    public static final Color TURQUESA = new Color(43, 126, 59);
    public static final Color TEXTO = new Color(47, 55, 45);
    public static final Color SUAVE = new Color(225, 220, 201);
    public static final Color AZUL_MEDIO = new Color(190, 83, 20);
    public static final Color NARANJA = new Color(198, 62, 48);
    public static final Color OLIVA = new Color(82, 112, 39);
    public static final Color TEXTO_SUAVE = new Color(105, 112, 96);
    public static final Color SELECCION = new Color(255, 235, 184);
    public static final Color CABECERA_TABLA = new Color(49, 119, 62);
    public static final Color AMARILLO = new Color(246, 188, 55);

    public static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 27);
    public static final Font FUENTE_SUBTITULO = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FUENTE_TARJETA = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FUENTE_BOTON = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FUENTE_TABLA = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FUENTE_CABECERA_TABLA = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FUENTE_METRICA = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FUENTE_ETIQUETA = new Font("SansSerif", Font.BOLD, 10);

    private Estilo() { }

    public static void aplicarTema() {
        UIManager.put("Panel.background", FONDO);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Button.background", TURQUESA);
        UIManager.put("Button.foreground", BLANCO);
        UIManager.put("Button.font", FUENTE_BOTON);
        UIManager.put("TextField.background", BLANCO);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("TextField.caretForeground", TURQUESA);
        UIManager.put("TextField.selectionBackground", SELECCION);
        UIManager.put("TextArea.background", BLANCO);
        UIManager.put("TextArea.foreground", TEXTO);
        UIManager.put("ComboBox.background", BLANCO);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("ComboBox.selectionBackground", TURQUESA);
        UIManager.put("ComboBox.selectionForeground", BLANCO);
        UIManager.put("Spinner.background", BLANCO);
        UIManager.put("CheckBox.background", FONDO);
        UIManager.put("CheckBox.foreground", TEXTO);
        UIManager.put("TabbedPane.background", FONDO);
        UIManager.put("TabbedPane.foreground", TEXTO);
        UIManager.put("TabbedPane.selected", BLANCO);
        UIManager.put("Table.background", BLANCO);
        UIManager.put("Table.foreground", TEXTO);
        UIManager.put("Table.selectionBackground", SELECCION);
        UIManager.put("Table.selectionForeground", TEXTO);
        UIManager.put("TableHeader.background", CABECERA_TABLA);
        UIManager.put("TableHeader.foreground", BLANCO);
        UIManager.put("ScrollPane.background", BLANCO);
        UIManager.put("Viewport.background", BLANCO);
        UIManager.put("OptionPane.background", FONDO);
        UIManager.put("OptionPane.messageForeground", TEXTO);
    }

    public static JButton boton(String texto, Color fondo) {
        JButton boton = new JButton(texto);
        Color base = fondo;
        boton.setFont(FUENTE_BOTON);
        boton.setForeground(colorTexto(base));
        boton.setBackground(base);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(true);
        boton.setFocusPainted(false);
        boton.setRolloverEnabled(true);
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        Color borde = base.equals(BLANCO) ? SUAVE : mezclar(base, Color.BLACK, 0.18);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borde, 1, true),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        boton.getModel().addChangeListener(event -> {
            if (!boton.isEnabled()) {
                boton.setBackground(SUAVE);
                boton.setForeground(TEXTO_SUAVE);
            } else if (boton.getModel().isPressed()) {
                boton.setBackground(mezclar(base, Color.BLACK, 0.12));
                boton.setForeground(colorTexto(base));
            } else if (boton.getModel().isRollover()) {
                boton.setBackground(base.equals(BLANCO)
                        ? colorSuave(AMARILLO) : mezclar(base, Color.WHITE, 0.14));
                boton.setForeground(colorTexto(base));
            } else {
                boton.setBackground(base);
                boton.setForeground(colorTexto(base));
            }
        });
        return boton;
    }

    public static void tabla(JTable tabla) {
        tabla.setRowHeight(36);
        tabla.setFont(FUENTE_TABLA);
        tabla.setForeground(TEXTO);
        tabla.setBackground(BLANCO);
        tabla.setGridColor(SUAVE);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(SELECCION);
        tabla.setSelectionForeground(TEXTO);
        tabla.setFillsViewportHeight(true);
        tabla.setDefaultRenderer(Object.class, crearRenderizadorCelda());
        tabla.setDefaultRenderer(Number.class, crearRenderizadorCelda());
        JTableHeader header = tabla.getTableHeader();
        header.setFont(FUENTE_CABECERA_TABLA);
        header.setBackground(CABECERA_TABLA);
        header.setForeground(BLANCO);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, AMARILLO));
        header.setDefaultRenderer(crearRenderizadorCabecera());
        header.setReorderingAllowed(false);
    }

    public static Color colorSuave(Color color) {
        return mezclar(color, BLANCO, 0.88);
    }

    public static void temaGrafico(JFreeChart grafico, Color colorBarras) {
        grafico.setBackgroundPaint(BLANCO);
        if (grafico.getTitle() != null) {
            grafico.getTitle().setPaint(AZUL);
            grafico.getTitle().setFont(FUENTE_TARJETA);
        }
        CategoryPlot panel = grafico.getCategoryPlot();
        panel.setBackgroundPaint(FONDO);
        panel.setOutlinePaint(SUAVE);
        panel.setRangeGridlinePaint(SUAVE);
        panel.getDomainAxis().setLabelPaint(AZUL);
        panel.getDomainAxis().setTickLabelPaint(TEXTO);
        panel.getRangeAxis().setLabelPaint(AZUL);
        panel.getRangeAxis().setTickLabelPaint(TEXTO_SUAVE);
        if (panel.getRenderer() instanceof BarRenderer barras) {
            barras.setSeriesPaint(0, colorBarras);
            barras.setDrawBarOutline(false);
        }
    }

    private static DefaultTableCellRenderer crearRenderizadorCelda() {
        return new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable tabla, Object valor,
                    boolean seleccionada, boolean tieneFoco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, seleccionada, tieneFoco, fila, columna);
                setBackground(seleccionada ? SELECCION : (fila % 2 == 0 ? BLANCO : FONDO));
                setForeground(TEXTO);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
    }

    private static DefaultTableCellRenderer crearRenderizadorCabecera() {
        return new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable tabla, Object valor,
                    boolean seleccionada, boolean tieneFoco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, seleccionada, tieneFoco, fila, columna);
                setOpaque(true);
                setBackground(CABECERA_TABLA);
                setForeground(BLANCO);
                setFont(FUENTE_CABECERA_TABLA);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, AMARILLO),
                        BorderFactory.createEmptyBorder(5, 8, 5, 8)));
                return this;
            }
        };
    }

    private static Color colorTexto(Color fondo) {
        double brillo = (fondo.getRed() * 299 + fondo.getGreen() * 587 + fondo.getBlue() * 114) / 1000.0;
        return brillo > 150 ? TEXTO : BLANCO;
    }

    private static Color mezclar(Color base, Color otro, double porcentaje) {
        int rojo = (int) (base.getRed() * (1 - porcentaje) + otro.getRed() * porcentaje);
        int verde = (int) (base.getGreen() * (1 - porcentaje) + otro.getGreen() * porcentaje);
        int azul = (int) (base.getBlue() * (1 - porcentaje) + otro.getBlue() * porcentaje);
        return new Color(rojo, verde, azul);
    }
}
