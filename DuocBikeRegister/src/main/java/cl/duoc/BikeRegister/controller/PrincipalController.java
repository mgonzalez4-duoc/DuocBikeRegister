package cl.duoc.BikeRegister.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Controla la ventana principal: el menu lateral y el cambio de vistas.
// Cada vista (Inicio, Control de acceso, ...) es un FXML que se carga en el centro.
public class PrincipalController {

    @FXML private StackPane contenido;
    @FXML private StackPane logoApp;
    @FXML private StackPane cajaLogo;
    @FXML private Button botonInicio;
    @FXML private Button botonAcceso;
    @FXML private Button botonEstudiantes;
    @FXML private Button botonHistorial;
    @FXML private Label fechaLabel;

    // Guardamos el controlador principal para que otras vistas puedan pedir un cambio
    // de pantalla, por ejemplo: PrincipalController.getInstancia().mostrarHistorial();
    private static PrincipalController instancia;

    @FXML
    public void initialize() {
        instancia = this;

        // Iconos del menu (clase Iconos)
        logoApp.getChildren().add(Iconos.crear(Iconos.BICICLETA));
        botonInicio.setGraphic(Iconos.crear(Iconos.INICIO));
        botonAcceso.setGraphic(Iconos.crear(Iconos.ACCESO));
        botonEstudiantes.setGraphic(Iconos.crear(Iconos.ESTUDIANTES));
        botonHistorial.setGraphic(Iconos.crear(Iconos.HISTORIAL));

        cargarLogo();

        // "Mar 15-12-2026 · 10:45"
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("EEE dd-MM-yyyy · HH:mm", Locale.forLanguageTag("es-CL"));
        String fecha = LocalDateTime.now().format(formato);
        fechaLabel.setText(fecha.substring(0, 1).toUpperCase() + fecha.substring(1));

        mostrarInicio();
    }

    @FXML
    public void mostrarInicio() {
        cargarVista("inicio-view.fxml", botonInicio);
    }

    @FXML
    public void mostrarAcceso() {
        cargarVista("control-acceso-view.fxml", botonAcceso);
    }

    @FXML
    public void mostrarEstudiantes() {
        cargarVista("estudiantes-view.fxml", botonEstudiantes);
    }

    @FXML
    public void mostrarHistorial() {
        cargarVista("historial-view.fxml", botonHistorial);
    }

    public static PrincipalController getInstancia() {
        return instancia;
    }

    // Carga el FXML en el centro de la ventana y marca el boton del menu como activo
    private void cargarVista(String archivo, Button boton) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource("/cl/duoc/BikeRegister/view/" + archivo));
            contenido.getChildren().setAll(vista);
            marcarActivo(boton);
        } catch (IOException e) {
            e.printStackTrace();
            Alert alerta = new Alert(Alert.AlertType.ERROR, "No se pudo abrir la vista " + archivo + ":\n" + e.getMessage());
            alerta.showAndWait();
        }
    }

    // Quita el amarillo de todos los botones y se lo pone solo al elegido
    private void marcarActivo(Button boton) {
        botonInicio.getStyleClass().remove("boton-menu-activo");
        botonAcceso.getStyleClass().remove("boton-menu-activo");
        botonEstudiantes.getStyleClass().remove("boton-menu-activo");
        botonHistorial.getStyleClass().remove("boton-menu-activo");
        boton.getStyleClass().add("boton-menu-activo");
    }

    // Si existe img/logo-duoc.png lo muestra; si no, queda el texto "Logotipo Duoc UC"
    private void cargarLogo() {
        URL ruta = getClass().getResource("/cl/duoc/BikeRegister/img/logo-duoc.png");
        if (ruta == null) {
            return;
        }
        ImageView logo = new ImageView(new Image(ruta.toExternalForm()));
        logo.setFitWidth(170);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        cajaLogo.getChildren().setAll(logo);
        cajaLogo.getStyleClass().add("caja-logo-imagen");
    }
}
