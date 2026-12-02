package supermercado.enums;

public enum CategoriaOferta {
    DOS_POR_UNO("2x1 (dos iguales)"),
    REBAJA_PORCENTUAL("10% por compra desde $15.000"),
    SIN_OFERTA("Sin oferta");

    private final String etiqueta;

    CategoriaOferta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
