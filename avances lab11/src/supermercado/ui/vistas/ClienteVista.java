package supermercado.ui.vistas;

import supermercado.sistema.ControladorSupermercado;
import supermercado.ui.BaseFrame;
import supermercado.ui.Estilo;
import supermercado.ui.SesionUI;
import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

@SuppressWarnings({"serial", "this-escape"})
public class ClienteVista extends BaseFrame {

    public ClienteVista(ControladorSupermercado controlador, SesionUI sesion) {
        super("Supermercado | Compras", controlador, sesion);
        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(Estilo.FONDO);
        JLabel saludo = new JLabel(sesion.saludo());
        saludo.setFont(Estilo.FUENTE_SUBTITULO);
        saludo.setForeground(Estilo.AZUL);
        contenido.add(saludo, BorderLayout.NORTH);
        PanelCliente panel = new PanelCliente(servicio, sesion.getComprador());
        panel.actualizar();
        contenido.add(panel, BorderLayout.CENTER);
        add(contenido, BorderLayout.CENTER);
        add(barraVolver(), BorderLayout.SOUTH);
    }

    @Override public void mostrar() { mostrarVentana(); }
}
