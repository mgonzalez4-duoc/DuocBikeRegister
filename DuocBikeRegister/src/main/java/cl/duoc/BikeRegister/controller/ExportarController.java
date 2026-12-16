package cl.duoc.BikeRegister.controller;

import cl.duoc.BikeRegister.App;
import cl.duoc.BikeRegister.Repository.Exportador;
import cl.duoc.BikeRegister.Repository.ExportadorCsv;
import cl.duoc.BikeRegister.Repository.ExportadorJson;
import cl.duoc.BikeRegister.Repository.RespaldoBD;
import cl.duoc.BikeRegister.model.AccesoService;
import cl.duoc.BikeRegister.model.BikeRegisterException;
import cl.duoc.BikeRegister.model.Exportable;
import cl.duoc.BikeRegister.model.RegistroService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

// Dialogo "Exportar datos". Se abre desde Inicio, Estudiantes o Historial.
public class ExportarController {

    @FXML private HBox estudiantesOpcion, vehiculosOpcion, historialOpcion;
    @FXML private RadioButton estudiantesRadio, vehiculosRadio, historialRadio;
    @FXML private Label estudiantesCantidad, vehiculosCantidad, historialCantidad;
    @FXML private ToggleButton csvToggle, jsonToggle;
    @FXML private HBox cajaArchivo;
    @FXML private Label descripcionLabel, archivoLabel, mensajeLabel;

    private RegistroService registro = new RegistroService();
    private AccesoService acceso = new AccesoService();

    // Abre el dialogo encima de la ventana principal y espera a que se cierre
    public static void abrir(Window ventanaPrincipal) {
        try {
            Parent vista = FXMLLoader.load(App.class.getResource("/cl/duoc/BikeRegister/view/exportar-view.fxml"));
            Scene escena = new Scene(vista);
            escena.getStylesheets().add(App.class.getResource("/cl/duoc/BikeRegister/css/estilos.css").toExternalForm());

            Stage dialogo = new Stage();
            dialogo.setTitle("Exportar datos");
            dialogo.initOwner(ventanaPrincipal);
            dialogo.initModality(Modality.WINDOW_MODAL);   // bloquea la ventana de atras
            dialogo.setResizable(false);
            dialogo.setScene(escena);
            dialogo.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize() {
        // Un ToggleGroup deja marcada solo una opcion del grupo
        ToggleGroup grupoDatos = new ToggleGroup();
        estudiantesRadio.setToggleGroup(grupoDatos);
        vehiculosRadio.setToggleGroup(grupoDatos);
        historialRadio.setToggleGroup(grupoDatos);
        historialRadio.setSelected(true);

        ToggleGroup grupoFormato = new ToggleGroup();
        csvToggle.setToggleGroup(grupoFormato);
        jsonToggle.setToggleGroup(grupoFormato);
        csvToggle.setSelected(true);

        // Hacer clic en cualquier parte de la tarjeta marca su opcion
        estudiantesOpcion.setOnMouseClicked(evento -> estudiantesRadio.setSelected(true));
        vehiculosOpcion.setOnMouseClicked(evento -> vehiculosRadio.setSelected(true));
        historialOpcion.setOnMouseClicked(evento -> historialRadio.setSelected(true));

        grupoDatos.selectedToggleProperty().addListener((obs, antes, ahora) -> actualizarTextos());
        grupoFormato.selectedToggleProperty().addListener((obs, antes, ahora) -> {
            if (ahora == null) {
                antes.setSelected(true);      // siempre queda un formato marcado
            }
            actualizarTextos();
        });

        cajaArchivo.getChildren().add(0, Iconos.crear(Iconos.ARCHIVO));

        try {
            estudiantesCantidad.setText(registro.listarUsuarios("").size() + " registros");
            vehiculosCantidad.setText(registro.listarTodosLosVehiculos().size() + " registros");
            historialCantidad.setText(acceso.listarHistorial().size() + " visitas");
        } catch (SQLException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, "No se pudieron contar los datos: " + e.getMessage(), false);
        }
        actualizarTextos();
    }

    @FXML
    private void exportar() {
        // Polimorfismo: los dos exportadores se usan igual
        Exportador exportador;
        if (csvToggle.isSelected()) {
            exportador = new ExportadorCsv();
        } else {
            exportador = new ExportadorJson();
        }

        File archivo = elegirArchivo(nombreSugerido(), exportador.getNombre(), "*." + exportador.getExtension());
        if (archivo == null) {
            return;   // el usuario cancelo
        }

        try {
            List<? extends Exportable> datos;
            if (estudiantesRadio.isSelected()) {
                datos = registro.listarUsuarios("");
            } else if (vehiculosRadio.isSelected()) {
                datos = registro.listarTodosLosVehiculos();
            } else {
                datos = acceso.listarHistorial();
            }
            exportador.exportar(datos, archivo);
            avisarYCerrar("Exportación lista", archivo);
        } catch (BikeRegisterException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, e.getMessage(), false);
        } catch (SQLException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, "Error de base de datos: " + e.getMessage(), false);
        }
    }

    // Copia completa de la base de datos con mysqldump (idea de Estefano)
    @FXML
    private void respaldar() {
        File archivo = elegirArchivo("respaldo-duoc_bike_register-" + LocalDate.now() + ".sql", "Archivo SQL", "*.sql");
        if (archivo == null) {
            return;
        }
        try {
            RespaldoBD.generarRespaldo(archivo.toPath());
            avisarYCerrar("Respaldo generado", archivo);
        } catch (IOException | InterruptedException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, "No se pudo generar el respaldo: " + e.getMessage(), false);
        }
    }

    @FXML
    private void cancelar() {
        Stage dialogo = (Stage) mensajeLabel.getScene().getWindow();
        dialogo.close();
    }

    private File elegirArchivo(String nombre, String tipo, String extension) {
        FileChooser selector = new FileChooser();
        selector.setTitle("Guardar archivo");
        selector.setInitialFileName(nombre);
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter(tipo, extension));
        return selector.showSaveDialog(mensajeLabel.getScene().getWindow());
    }

    private void avisarYCerrar(String titulo, File archivo) {
        Alert listo = new Alert(Alert.AlertType.INFORMATION, "Archivo guardado en:\n" + archivo.getAbsolutePath());
        listo.setHeaderText(titulo);
        listo.showAndWait();
        cancelar();
    }

    // Marca la tarjeta elegida, cambia la descripcion del formato y el nombre sugerido
    private void actualizarTextos() {
        marcar(estudiantesOpcion, estudiantesRadio.isSelected());
        marcar(vehiculosOpcion, vehiculosRadio.isSelected());
        marcar(historialOpcion, historialRadio.isSelected());

        if (csvToggle.isSelected()) {
            descripcionLabel.setText("Tabla separada por punto y coma. Se abre directamente en Excel.");
        } else {
            descripcionLabel.setText("Texto estructurado, útil para otros sistemas.");
        }
        archivoLabel.setText("Nombre sugerido: " + nombreSugerido());
    }

    private void marcar(HBox tarjeta, boolean elegida) {
        tarjeta.getStyleClass().remove("opcion-seleccionada");
        if (elegida) {
            tarjeta.getStyleClass().add("opcion-seleccionada");
        }
    }

    // Ejemplo: accesos_2026-12-15.csv
    private String nombreSugerido() {
        String nombre;
        if (estudiantesRadio.isSelected()) {
            nombre = "estudiantes";
        } else if (vehiculosRadio.isSelected()) {
            nombre = "vehiculos";
        } else {
            nombre = "accesos";
        }
        String extension;
        if (csvToggle.isSelected()) {
            extension = "csv";
        } else {
            extension = "json";
        }
        return nombre + "_" + LocalDate.now() + "." + extension;
    }
}
