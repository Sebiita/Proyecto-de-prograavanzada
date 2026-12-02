package supermercado.ui;

import supermercado.modelo.Comprador;

public final class SesionUI {

    public enum Perfil {
        COMPRADOR,
        EMPLEADO
    }

    private final Perfil perfil;
    private final Comprador comprador;
    private final String nombreEmpleado;
    private final String apellidoEmpleado;
    private final String cargoEmpleado;

    private SesionUI(Perfil perfil, Comprador comprador, String nombre,
                     String apellido, String cargo) {
        this.perfil = perfil;
        this.comprador = comprador;
        this.nombreEmpleado = nombre;
        this.apellidoEmpleado = apellido;
        this.cargoEmpleado = cargo;
    }

    public static SesionUI comprador(Comprador comprador) {
        return new SesionUI(Perfil.COMPRADOR, comprador, "", "", "");
    }

    public static SesionUI empleado(String nombre, String apellido, String cargo) {
        return new SesionUI(Perfil.EMPLEADO, null, nombre, apellido, cargo);
    }

    public Perfil getPerfil() { return perfil; }
    public Comprador getComprador() { return comprador; }

    public String saludo() {
        if (perfil == Perfil.EMPLEADO) {
            return "¡Buen día, " + nombreEmpleado + " " + apellidoEmpleado
                    + "! " + cargoEmpleado + ". Que tengas un feliz día de trabajo.";
        }
        return "¡Hola, " + comprador.getAlias() + "! Te deseamos un feliz día y buenas compras.";
    }
}
