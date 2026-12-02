package supermercado.ui.vistas;

import supermercado.sistema.ControladorSupermercado;
import supermercado.ui.BaseFrame;
import supermercado.ui.SesionUI;

@SuppressWarnings("serial")
public class VentasVista extends BaseFrame {

    public VentasVista(ControladorSupermercado controlador, SesionUI sesion) {
        super("Supermercado | Ventas", controlador, sesion);
        PanelVentas ventas = new PanelVentas(servicio);
        ventas.actualizar();
        agregarContenido(ventas);
    }

    @Override
    public void mostrar() {
        mostrarVentana();
    }
}
