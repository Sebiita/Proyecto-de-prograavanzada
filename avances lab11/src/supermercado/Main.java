package supermercado;

import supermercado.sistema.ControladorSupermercado;
import supermercado.ui.Estilo;
import supermercado.ui.vistas.AccesoVista;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        ControladorSupermercado controlador = new ControladorSupermercado();

        controlador.getGuardador().cargarDatos();
        controlador.precargarDatos();
        Estilo.aplicarTema();

        if (args.length > 0 && "--consola".equalsIgnoreCase(args[0])) {

            controlador.iniciarMenu();
        } else {
            SwingUtilities.invokeLater(() -> new AccesoVista(controlador).mostrar());
        }
    }
}
