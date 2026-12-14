package cl.duoc.BikeRegister.controller;

import cl.duoc.BikeRegister.Repository.RegistroDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

import java.sql.SQLException;

public class ListadoController {

    @FXML private TextField buscarField;
    @FXML private TableView<MainController.FilaRegistro> tabla;

    @FXML private TableColumn<MainController.FilaRegistro, String> colRut;
    @FXML private TableColumn<MainController.FilaRegistro, String> colNombre;
    @FXML private TableColumn<MainController.FilaRegistro, String> colApellido;
    @FXML private TableColumn<MainController.FilaRegistro, String> colCarrera;
    @FXML private TableColumn<MainController.FilaRegistro, String> colTipo;
    @FXML private TableColumn<MainController.FilaRegistro, String> colMarca;
    @FXML private TableColumn<MainController.FilaRegistro, String> colModelo;
    @FXML private TableColumn<MainController.FilaRegistro, String> colSerie;

    @FXML private Label estadoLabel;

    private final RegistroDAO dao = new RegistroDAO();

    @FXML
    public void initialize() {

        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colCarrera.setCellValueFactory(new PropertyValueFactory<>("carrera"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colSerie.setCellValueFactory(new PropertyValueFactory<>("serie"));

        cargarTabla();
    }

    @FXML
    private void buscar() {
        cargarTabla();
    }

    @FXML
    private void recargar() {
        buscarField.clear();
        cargarTabla();
        estadoLabel.setText("Listado actualizado correctamente.");
    }

    private void cargarTabla() {
        try {
            String filtro = buscarField.getText() == null ? "" : buscarField.getText().trim();

            tabla.setItems(FXCollections.observableArrayList());

            for (String[] a : dao.listar(filtro)) {
                tabla.getItems().add(new MainController.FilaRegistro(a));
            }

        } catch (SQLException e) {
            estadoLabel.setText("Error cargando datos: " + e.getMessage());
        }
    }

    @FXML
    private void abrirRegistro(ActionEvent event) {
        cambiarVista(event, "/cl/duoc/BikeRegister/view/registro-view.fxml");
    }

    @FXML
    private void abrirAdministracion(ActionEvent event) {
        MainController.FilaRegistro seleccionado =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            estadoLabel.setText("Primero selecciona un registro.");
            return;
        }

        AdministracionController.setRegistroSeleccionado(seleccionado);

        cambiarVista(event, "/cl/duoc/BikeRegister/view/administracion-view.fxml");
    }

    @FXML
    private void abrirControlAcceso(ActionEvent event) {
        cambiarVista(event, "/cl/duoc/BikeRegister/view/control-acceso-view.fxml");
    }

    private void cambiarVista(ActionEvent event, String ruta) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(ruta));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}