package supermercado.ui;

import supermercado.sistema.ControladorSupermercado;
import supermercado.ui.vistas.InicioVista;
import supermercado.ui.vistas.AccesoVista;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

@SuppressWarnings("serial")
public abstract class BaseFrame extends JFrame {

    protected final ControladorSupermercado controlador;
    protected final ServicioSupermercadoUI servicio;
    protected final SesionUI sesion;

    protected BaseFrame(String titulo, ControladorSupermercado controlador) {
        this(titulo, controlador, null);
    }

    protected BaseFrame(String titulo, ControladorSupermercado controlador, SesionUI sesion) {
        super(titulo);
        this.controlador = controlador;
        this.sesion = sesion;
        this.servicio = new ServicioSupermercadoUI(controlador);
        getContentPane().setBackground(Estilo.FONDO);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 680));
        setSize(1200, 780);
    }

    public abstract void mostrar();

    protected void mostrarVentana() {
        setLocationRelativeTo(null);
        setVisible(true);
    }

    protected JPanel barraVolver() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        panel.setOpaque(false);
        String texto = sesion != null && sesion.getPerfil() == SesionUI.Perfil.COMPRADOR
                ? "Cerrar sesión" : "← Volver";
        JButton volver = Estilo.boton(texto, Estilo.AZUL);
        volver.addActionListener(e -> {
            dispose();
            if (sesion == null) {
                new AccesoVista(controlador).mostrar();
            } else if (sesion.getPerfil() == SesionUI.Perfil.EMPLEADO) {
                new InicioVista(controlador, sesion).mostrar();
            } else {
                new AccesoVista(controlador).mostrar();
            }
        });
        panel.add(volver);
        return panel;
    }

    protected void agregarContenido(JPanel contenido) {
        add(contenido, BorderLayout.CENTER);
        add(barraVolver(), BorderLayout.SOUTH);
    }
}
