package supermercado.ui.vistas;

import supermercado.sistema.ControladorSupermercado;
import supermercado.ui.BaseFrame;
import supermercado.ui.SesionUI;

@SuppressWarnings("serial")
public class CompradoresVista extends BaseFrame {

    public CompradoresVista(ControladorSupermercado controlador, SesionUI sesion) {
        super("Supermercado | Compradores", controlador, sesion);
        PanelCompradores compradores = new PanelCompradores(servicio);
        compradores.actualizar();
        agregarContenido(compradores);
    }

    @Override
    public void mostrar() {
        mostrarVentana();
    }
}
