package supermercado.ui.vistas;

import supermercado.sistema.ControladorSupermercado;
import supermercado.ui.BaseFrame;
import supermercado.ui.Estilo;
import supermercado.ui.SesionUI;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

@SuppressWarnings("serial")
public class InicioVista extends BaseFrame {

    private static final String PRODUCTOS = "productos";
    private static final String COMPRADORES = "compradores";
    private static final String VENTAS = "ventas";
    private static final String RANKINGS = "rankings";

    public InicioVista(ControladorSupermercado controlador, SesionUI sesion) {
        super("Supermercado | Panel de empleado", controlador, sesion);
        PanelInicio inicio = new PanelInicio(servicio, this::abrirVista, sesion.saludo());
        inicio.actualizar();
        add(inicio, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        pie.setOpaque(false);
        JButton salir = Estilo.boton("Cerrar sesión", Estilo.AZUL);
        salir.addActionListener(e -> salir());
        pie.add(salir);
        add(pie, BorderLayout.SOUTH);
    }

    private void abrirVista(String vista) {
        dispose();
        if (PRODUCTOS.equals(vista)) {
            new ProductosVista(controlador, sesion).mostrar();
        } else if (COMPRADORES.equals(vista)) {
            new CompradoresVista(controlador, sesion).mostrar();
        } else if (VENTAS.equals(vista)) {
            new VentasVista(controlador, sesion).mostrar();
        } else if (RANKINGS.equals(vista)) {
            new RankingsVista(controlador, sesion).mostrar();
        }
    }

    private void salir() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Deseas guardar los cambios y cerrar la sesión?", "Cerrar sesión",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            servicio.guardar();
            dispose();
            new AccesoVista(controlador).mostrar();
        }
    }

    @Override
    public void mostrar() {
        mostrarVentana();
    }
}
