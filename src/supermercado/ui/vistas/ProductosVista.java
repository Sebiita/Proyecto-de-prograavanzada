package supermercado.ui.vistas;

import supermercado.sistema.ControladorSupermercado;
import supermercado.ui.BaseFrame;
import supermercado.ui.SesionUI;

@SuppressWarnings("serial")
public class ProductosVista extends BaseFrame {

    public ProductosVista(ControladorSupermercado controlador, SesionUI sesion) {
        super("Supermercado | Productos", controlador, sesion);
        PanelProductos productos = new PanelProductos(servicio);
        productos.cargarTabla();
        agregarContenido(productos);
    }

    @Override
    public void mostrar() {
        mostrarVentana();
    }
}
