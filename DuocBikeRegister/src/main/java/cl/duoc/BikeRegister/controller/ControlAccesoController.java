package cl.duoc.BikeRegister.controller;

import cl.duoc.BikeRegister.Repository.VehiculoDAO;
import cl.duoc.BikeRegister.Repository.UsuarioDAO;
import cl.duoc.BikeRegister.Repository.RegistroAccesoDAO;

import cl.duoc.BikeRegister.model.Vehiculo;
import cl.duoc.BikeRegister.model.Usuario;
import cl.duoc.BikeRegister.model.RegistroAcceso;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDateTime;

public class ControlAccesoController {

    @FXML private TextField serieField;

    @FXML private Label propietarioLabel;
    @FXML private Label rutLabel;
    @FXML private Label tipoLabel;
    @FXML private Label marcaLabel;
    @FXML private Label modeloLabel;
    @FXML private Label colorLabel;
    @FXML private Label numeroSerieLabel;
    @FXML private Label estadoLabel;

    @FXML private Button ingresoButton;
    @FXML private Button salidaButton;

    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final RegistroAccesoDAO accesoDAO = new RegistroAccesoDAO();

    private Vehiculo vehiculoActual;
    private RegistroAcceso registroActual;

    @FXML
    public void initialize() {
        limpiarInformacion();
    }

    @FXML
    private void buscarVehiculo() {

        String serie = serieField.getText().trim();

        if (serie.isEmpty()) {
            estadoLabel.setText("Ingresa el número de serie del vehículo.");
            return;
        }

        try {

            vehiculoActual = vehiculoDAO.buscarPorSerie(serie);

            if (vehiculoActual == null) {
                limpiarInformacion();
                estadoLabel.setText("No se encontró ningún vehículo con esa serie.");
                return;
            }

            Usuario usuario = usuarioDAO.buscarPorRut(
                    vehiculoActual.getRutUsuario()
            );

            if (usuario == null) {
                limpiarInformacion();
                estadoLabel.setText("No se encontró al propietario del vehículo.");
                return;
            }

            propietarioLabel.setText(
                    usuario.getNombre() + " " + usuario.getApellido()
            );

            rutLabel.setText(
                    usuario.getRut() + "-" + usuario.getDv()
            );

            tipoLabel.setText(vehiculoActual.getTipo());
            marcaLabel.setText(vehiculoActual.getMarca());
            modeloLabel.setText(vehiculoActual.getModelo());
            colorLabel.setText(vehiculoActual.getColor());
            numeroSerieLabel.setText(vehiculoActual.getNumeroSerie());

            registroActual = accesoDAO.buscarAbiertoPorvehiculo(
                    vehiculoActual.getId()
            );

            if (registroActual == null) {

                estadoLabel.setText("Vehículo FUERA del recinto. Puede registrar su ingreso.");

                ingresoButton.setDisable(false);
                salidaButton.setDisable(true);

            } else {

                estadoLabel.setText("Vehículo DENTRO del recinto. Puede registrar su salida.");

                ingresoButton.setDisable(true);
                salidaButton.setDisable(false);
            }

        } catch (SQLException e) {
            estadoLabel.setText("Error al buscar vehículo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void registrarIngreso() {

        if (vehiculoActual == null) {
            estadoLabel.setText("Primero busca un vehículo.");
            return;
        }

        try {

            RegistroAcceso registro = new RegistroAcceso(
                    vehiculoActual,
                    LocalDateTime.now()
            );

            accesoDAO.registrarIngreso(registro);

            estadoLabel.setText("Ingreso registrado correctamente.");

            buscarVehiculo();

        } catch (SQLException e) {
            estadoLabel.setText("Error al registrar ingreso: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void registrarSalida() {

        if (registroActual == null) {
            estadoLabel.setText("No existe un ingreso pendiente para este vehículo.");
            return;
        }

        try {

            boolean actualizado = accesoDAO.registrarSalida(
                    registroActual.getId(),
                    LocalDateTime.now()
            );

            if (actualizado) {
                estadoLabel.setText("Salida registrada correctamente.");
                buscarVehiculo();
            } else {
                estadoLabel.setText("No se pudo registrar la salida.");
            }

        } catch (SQLException e) {
            estadoLabel.setText("Error al registrar salida: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void limpiarInformacion() {

        propietarioLabel.setText("Sin información");
        rutLabel.setText("Sin información");
        tipoLabel.setText("Sin información");
        marcaLabel.setText("Sin información");
        modeloLabel.setText("Sin información");
        colorLabel.setText("Sin información");
        numeroSerieLabel.setText("Sin información");

        ingresoButton.setDisable(true);
        salidaButton.setDisable(true);

        vehiculoActual = null;
        registroActual = null;
    }

    @FXML
    private void volverListado(ActionEvent event) {

        try {

            Parent root = FXMLLoader.load(
                    getClass().getResource(
                            "/cl/duoc/BikeRegister/view/listado-view.fxml"
                    )
            );

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            estadoLabel.setText("No se pudo volver al listado.");
        }
    }
}