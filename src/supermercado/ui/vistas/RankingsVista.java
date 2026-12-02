package supermercado.ui.vistas;

import supermercado.sistema.ControladorSupermercado;
import supermercado.ui.BaseFrame;
import supermercado.ui.SesionUI;

@SuppressWarnings("serial")
public class RankingsVista extends BaseFrame {

    public RankingsVista(ControladorSupermercado controlador, SesionUI sesion) {
        super("Supermercado | Rankings", controlador, sesion);
        PanelRankings rankings = new PanelRankings(servicio);
        rankings.actualizar();
        agregarContenido(rankings);
    }

    @Override
    public void mostrar() {
        mostrarVentana();
    }
}
