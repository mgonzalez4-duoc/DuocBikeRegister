package cl.duoc.BikeRegister.controller;

import cl.duoc.BikeRegister.Repository.RegistroDAO;
import cl.duoc.BikeRegister.model.Usuario;
import cl.duoc.BikeRegister.model.Vehiculo;
import cl.duoc.BikeRegister.model.Bicicleta;
import cl.duoc.BikeRegister.model.Scooter;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class AdministracionController {

    @FXML private TextField rutField;
    @FXML private TextField dvField;
    @FXML private TextField nombreField;
    @FXML private TextField apellidoField;
    @FXML private TextField carreraField;
    @FXML private TextField telefonoField;
    @FXML private TextField correoField;

    @FXML private ComboBox<String> tipoCombo;
    @FXML private TextField marcaField;
    @FXML private TextField modeloField;
    @FXML private TextField colorField;
    @FXML private TextField serieField;

    @FXML private Label estadoLabel;

    private final RegistroDAO dao = new RegistroDAO();

    private static MainController.FilaRegistro registroSeleccionado;

    public static void setRegistroSeleccionado(
            MainController.FilaRegistro registro) {

        registroSeleccionado = registro;
    }

    @FXML
    public void initialize() {

        tipoCombo.getItems().addAll("Bicicleta", "Scooter");

        if (registroSeleccionado == null) {
            estadoLabel.setText("No hay ningún registro seleccionado.");
            return;
        }

        cargarDatos();
    }

    private void cargarDatos() {

        rutField.setText(registroSeleccionado.getRut());
        rutField.setEditable(false);

        dvField.setText(registroSeleccionado.getDv());
        nombreField.setText(registroSeleccionado.getNombre());
        apellidoField.setText(registroSeleccionado.getApellido());
        carreraField.setText(registroSeleccionado.getCarrera());

        telefonoField.setText(valor(registroSeleccionado.getTelefono()));
        correoField.setText(valor(registroSeleccionado.getCorreo()));

        tipoCombo.setValue(
                registroSeleccionado.getTipo() == null
                        ? "Bicicleta"
                        : registroSeleccionado.getTipo()
        );

        marcaField.setText(valor(registroSeleccionado.getMarca()));
        modeloField.setText(valor(registroSeleccionado.getModelo()));
        colorField.setText(valor(registroSeleccionado.getColor()));
        serieField.setText(valor(registroSeleccionado.getSerie()));

        estadoLabel.setText("Datos cargados. Puedes modificar el registro.");
    }

    private String valor(String texto) {
        return texto == null ? "" : texto;
    }

    @FXML
    private void actualizar() {

        if (registroSeleccionado == null) {
            estadoLabel.setText("No hay ningún registro seleccionado.");
            return;
        }

        if (nombreField.getText().trim().isEmpty()
                || apellidoField.getText().trim().isEmpty()
                || carreraField.getText().trim().isEmpty()
                || marcaField.getText().trim().isEmpty()
                || modeloField.getText().trim().isEmpty()
                || colorField.getText().trim().isEmpty()
                || serieField.getText().trim().isEmpty()
                || tipoCombo.getValue() == null) {

            estadoLabel.setText("Completa todos los campos obligatorios.");
            return;
        }

        try {

            Usuario usuario = new Usuario(
                    rutField.getText().trim(),
                    dvField.getText().trim(),
                    nombreField.getText().trim(),
                    apellidoField.getText().trim(),
                    carreraField.getText().trim(),
                    telefonoField.getText().trim(),
                    correoField.getText().trim()
            );

            Vehiculo vehiculo;

            if ("Scooter".equals(tipoCombo.getValue())) {
                vehiculo = new Scooter();
            } else {
                vehiculo = new Bicicleta();
            }

            vehiculo.setRutUsuario(usuario.getRut());
            vehiculo.setMarca(marcaField.getText().trim());
            vehiculo.setModelo(modeloField.getText().trim());
            vehiculo.setColor(colorField.getText().trim());
            vehiculo.setNumeroSerie(serieField.getText().trim());

            boolean resultado = dao.actualizar(usuario, vehiculo);

            if (resultado) {

                estadoLabel.setText(
                        "¡Registro actualizado correctamente en MySQL!"
                );

                Alert alerta = new Alert(Alert.AlertType.INFORMATION);
                alerta.setTitle("Actualización exitosa");
                alerta.setHeaderText("Registro actualizado");
                alerta.setContentText(
                        "Los datos del estudiante y su vehículo fueron actualizados."
                );
                alerta.showAndWait();

            } else {
                estadoLabel.setText("No se pudo actualizar el registro.");
            }

        } catch (SQLException e) {

            estadoLabel.setText("Error al actualizar: " + e.getMessage());
            e.printStackTrace();

        } catch (Exception e) {

            estadoLabel.setText("Error inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void eliminar() {

        if (registroSeleccionado == null) {
            estadoLabel.setText("Primero selecciona un registro.");
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Eliminar el estudiante y sus vehículos?",
                ButtonType.YES,
                ButtonType.NO
        );

        confirmacion.setHeaderText("Confirmar eliminación");

        if (confirmacion.showAndWait().orElse(ButtonType.NO)
                == ButtonType.YES) {

            try {

                dao.eliminar(registroSeleccionado.getRut());

                registroSeleccionado = null;

                estadoLabel.setText("Registro eliminado correctamente.");

            } catch (SQLException e) {

                estadoLabel.setText("Error al eliminar: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void abrirListado(ActionEvent event) {
        cambiarVista(event,
                "/cl/duoc/BikeRegister/view/listado-view.fxml");
    }

    @FXML
    private void abrirRegistro(ActionEvent event) {
        cambiarVista(event,
                "/cl/duoc/BikeRegister/view/registro-view.fxml");
    }

    private void cambiarVista(ActionEvent event, String ruta) {

        try {

            Parent root = FXMLLoader.load(getClass().getResource(ruta));

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();
            estadoLabel.setText("No se pudo abrir la vista solicitada.");
        }
    }
}