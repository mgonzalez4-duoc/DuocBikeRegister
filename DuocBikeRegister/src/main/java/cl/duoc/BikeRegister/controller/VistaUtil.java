package cl.duoc.BikeRegister.controller;

import cl.duoc.BikeRegister.model.RegistroAcceso;
import cl.duoc.BikeRegister.model.Usuario;
import cl.duoc.BikeRegister.model.Vehiculo;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.Duration;
import java.time.format.DateTimeFormatter;

// Metodos que usan varias vistas. Son static: se llaman con VistaUtil.metodo(...)
public class VistaUtil {

    public static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd-MM");
    public static final DateTimeFormatter FORMATO_DIA_HORA = DateTimeFormatter.ofPattern("dd-MM HH:mm");

    // Muestra un mensaje verde (correcto) o rojo (error) usando las clases del CSS
    public static void mostrarMensaje(Label etiqueta, String texto, boolean correcto) {
        etiqueta.setText(texto);
        etiqueta.getStyleClass().removeAll("mensaje-ok", "mensaje-error");
        if (correcto) {
            etiqueta.getStyleClass().add("mensaje-ok");
        } else {
            etiqueta.getStyleClass().add("mensaje-error");
        }
        etiqueta.setVisible(true);
        etiqueta.setManaged(true);
    }

    public static void ocultarMensaje(Label etiqueta) {
        etiqueta.setVisible(false);
        etiqueta.setManaged(false);
    }

    // "5 h 07 min"
    public static String textoDuracion(Duration duracion) {
        long horas = duracion.toHours();
        long minutos = duracion.toMinutes() % 60;
        if (minutos < 10) {
            return horas + " h 0" + minutos + " min";
        }
        return horas + " h " + minutos + " min";
    }

    // "Bicicleta Trek Marlin 5"
    public static String nombreVehiculo(Vehiculo vehiculo) {
        return vehiculo.getTipo() + " " + vehiculo.getMarca() + " " + vehiculo.getModelo();
    }

    // "Negro · Aro 29.0 · Serie TRK-2024-001"
    public static String detalleVehiculo(Vehiculo vehiculo) {
        return vehiculo.getColor() + " · " + vehiculo.getDetalle() + " · Serie " + vehiculo.getNumeroSerie();
    }

    // "AP" para Ana Perez
    public static String iniciales(Usuario usuario) {
        return usuario.getNombre().substring(0, 1).toUpperCase()
                + usuario.getApellido().substring(0, 1).toUpperCase();
    }

    // "Ingreso" o "Salida": el ultimo movimiento de una visita
    public static String ultimoMovimiento(RegistroAcceso visita) {
        if (visita.getFechaSalida() != null) {
            return "Salida";
        }
        return "Ingreso";
    }

    // Hora del ultimo movimiento de una visita
    public static String horaUltimoMovimiento(RegistroAcceso visita) {
        if (visita.getFechaSalida() != null) {
            return visita.getFechaSalida().format(FORMATO_HORA);
        }
        return visita.getFechaIngreso().format(FORMATO_HORA);
    }

    // Reparte el ancho de la tabla entre sus columnas segun porcentajes (que suman 100).
    // Ejemplo: VistaUtil.repartirColumnas(tabla, 20, 50, 30)
    // El ancho de cada columna queda "atado" (bind) al ancho de la tabla: si la ventana
    // cambia de tamano, las columnas se ajustan solas.
    public static void repartirColumnas(TableView<?> tabla, double... porcentajes) {
        tabla.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        for (int i = 0; i < porcentajes.length; i++) {
            TableColumn<?, ?> columna = tabla.getColumns().get(i);
            // se restan 20 px para la barra de desplazamiento vertical
            columna.prefWidthProperty().bind(tabla.widthProperty().subtract(20).multiply(porcentajes[i] / 100));
        }
    }
}
