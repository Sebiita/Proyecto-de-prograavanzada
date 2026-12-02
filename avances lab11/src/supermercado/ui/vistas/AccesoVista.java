package supermercado.ui.vistas;

import supermercado.excepciones.DatoInvalidoException;
import supermercado.modelo.Comprador;
import supermercado.sistema.ControladorSupermercado;
import supermercado.ui.BaseFrame;
import supermercado.ui.Estilo;
import supermercado.ui.SesionUI;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

@SuppressWarnings({"serial", "this-escape"})
public class AccesoVista extends BaseFrame {

    public AccesoVista(ControladorSupermercado controlador) {
        super("Supermercado | Bienvenida", controlador);
        JPanel fondo = new JPanel(new BorderLayout(0, 24));
        fondo.setBackground(Estilo.FONDO);
        fondo.setBorder(javax.swing.BorderFactory.createEmptyBorder(70, 100, 70, 100));

        JLabel titulo = new JLabel("Bienvenido al supermercado", JLabel.CENTER);
        titulo.setFont(Estilo.FUENTE_TITULO);
        titulo.setForeground(Estilo.AZUL);
        JLabel subtitulo = new JLabel("Elige cómo deseas ingresar", JLabel.CENTER);
        subtitulo.setFont(Estilo.FUENTE_SUBTITULO);
        subtitulo.setForeground(Estilo.TEXTO_SUAVE);
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 0, 10));
        encabezado.setOpaque(false);
        encabezado.add(titulo);
        encabezado.add(subtitulo);

        JPanel opciones = new JPanel(new GridLayout(1, 2, 20, 0));
        opciones.setOpaque(false);
        var botonComprador = Estilo.boton("Ingresar como comprador", Estilo.TURQUESA);
        var botonEmpleado = Estilo.boton("Ingresar como empleado", Estilo.AZUL_MEDIO);
        botonComprador.addActionListener(e -> ingresarComprador());
        botonEmpleado.addActionListener(e -> ingresarEmpleado());
        opciones.add(botonComprador);
        opciones.add(botonEmpleado);
        fondo.add(encabezado, BorderLayout.NORTH);
        fondo.add(opciones, BorderLayout.CENTER);
        add(fondo, BorderLayout.CENTER);
    }

    private void ingresarComprador() {
        JTextField rut = new JTextField(18);
        JPanel identificacion = new JPanel(new GridLayout(0, 2, 8, 8));
        identificacion.add(new JLabel("Ingresa tu RUT"));
        identificacion.add(rut);
        int respuesta = JOptionPane.showConfirmDialog(this, identificacion, "Ingreso de comprador",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) return;
        String rutIngresado = rut.getText().trim();
        Comprador comprador = servicio.buscarComprador(rutIngresado);
        if (comprador != null) {
            new ClienteVista(controlador, SesionUI.comprador(comprador)).mostrar();
            dispose();
            return;
        }
        if (rutIngresado.isEmpty() || JOptionPane.showConfirmDialog(this,
                "No hay una cuenta con ese RUT. ¿Quieres crear una?", "Cuenta no encontrada",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        JTextField nombre = new JTextField(18);
        JPanel alta = new JPanel(new GridLayout(0, 2, 8, 8));
        alta.add(new JLabel("Nombre")); alta.add(nombre);
        int confirmar = JOptionPane.showConfirmDialog(this, alta, "Crear cuenta de comprador",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (confirmar != JOptionPane.OK_OPTION) return;
        try {
            servicio.agregarComprador(rutIngresado, nombre.getText());
            Comprador creado = servicio.buscarComprador(rutIngresado);
            new ClienteVista(controlador, SesionUI.comprador(creado)).mostrar();
            dispose();
        } catch (DatoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo crear la cuenta",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ingresarEmpleado() {
        JTextField nombre = new JTextField(18);
        JTextField apellido = new JTextField(18);
        JTextField cargo = new JTextField(18);
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Nombre")); formulario.add(nombre);
        formulario.add(new JLabel("Apellido")); formulario.add(apellido);
        formulario.add(new JLabel("Cargo")); formulario.add(cargo);
        int respuesta = JOptionPane.showConfirmDialog(this, formulario, "Ingreso de empleado",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) return;
        if (nombre.getText().isBlank() || apellido.getText().isBlank() || cargo.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Completa nombre, apellido y cargo.",
                    "Faltan datos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new InicioVista(controlador, SesionUI.empleado(nombre.getText().trim(),
                apellido.getText().trim(), cargo.getText().trim())).mostrar();
        dispose();
    }

    @Override public void mostrar() { mostrarVentana(); }
}
