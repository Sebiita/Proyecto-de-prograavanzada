package supermercado.ui.vistas;

import supermercado.sistema.ControladorSupermercado;
import supermercado.ui.BaseFrame;

@SuppressWarnings("serial")
public class RankingsVista extends BaseFrame {

    public RankingsVista(ControladorSupermercado controlador) {
        super("Supermercado | Rankings", controlador);
        PanelRankings rankings = new PanelRankings(servicio);
        rankings.actualizar();
        agregarContenido(rankings);
    }

    @Override
    public void mostrar() {
        mostrarVentana();
    }
}
