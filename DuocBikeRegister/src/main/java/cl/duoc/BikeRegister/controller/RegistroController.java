package cl.duoc.BikeRegister.controller;

import cl.duoc.BikeRegister.Repository.RegistroDAO;
import cl.duoc.BikeRegister.model.Bicicleta;
import cl.duoc.BikeRegister.model.Scooter;
import cl.duoc.BikeRegister.model.Usuario;
import cl.duoc.BikeRegister.model.Vehiculo;
import cl.duoc.BikeRegister.model.RutUtil;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

import java.util.regex.Pattern;

public class RegistroController {

    @FXML private TextField rutField, dvField, nombreField, apellidoField;
    @FXML private TextField carreraField, telefonoField, correoField;
    @FXML private TextField marcaField, modeloField, colorField, serieField;

    @FXML private ComboBox<String> tipoCombo;
    @FXML private TextField aroField;
    @FXML private CheckBox electricoCheck;
    @FXML private Label estadoLabel;

    private final RegistroDAO dao = new RegistroDAO();

    private static final Pattern SOLO_LETRAS =
            Pattern.compile("[\\p{L}][\\p{L}\\s'’-]*");

    private static final Pattern TEXTO_VEHICULO =
            Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{N}\\s.'’/-]*");

    private static final Pattern SERIE =
            Pattern.compile("[A-Za-z0-9][A-Za-z0-9._/-]{2,99}");

    private static final Pattern CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @FXML
    public void initialize() {
        tipoCombo.setItems(
                FXCollections.observableArrayList("Bicicleta", "Scooter")
        );

        tipoCombo.getSelectionModel().selectFirst();
        // El aro solo aplica a bicicletas y "Es eléctrico" solo a scooters
        tipoCombo.valueProperty().addListener((obs, antes, ahora) -> actualizarCamposTipo());
        actualizarCamposTipo();
    }

    private void actualizarCamposTipo() {
        boolean esBicicleta = "Bicicleta".equals(tipoCombo.getValue());
        aroField.setDisable(!esBicicleta);
        electricoCheck.setDisable(esBicicleta);
    }

    @FXML
    private void registrar() {

        if (!validar()) {
            return;
        }

        try {
            Usuario usuario = leerUsuario();
            Vehiculo vehiculo = leerVehiculo(usuario.getRut());

            dao.registrarCompleto(usuario, vehiculo);

            limpiar();

            estado("Estudiante y vehículo registrados correctamente.", true);


        } catch (Exception e) {
            estado("Error al registrar: " + e.getMessage(), false);
            e.printStackTrace();
        }
    }

    private boolean validar() {

        if (vacio(rutField))
            return errorCampo("Ingresa el RUT.", rutField);

        if (!rutField.getText().trim().matches("\\d{7,8}"))
            return errorCampo("El RUT debe contener 7 u 8 números.", rutField);

        if (vacio(dvField))
            return errorCampo("Ingresa el dígito verificador.", dvField);

        if (!dvField.getText().trim().matches("[0-9kK]"))
            return errorCampo("El DV debe ser un número o K.", dvField);

        if (!RutUtil.esValido(rutField.getText(), dvField.getText()))
            return errorCampo("El dígito verificador no corresponde al RUT.", dvField);

        if (vacio(nombreField))
            return errorCampo("Ingresa el nombre.", nombreField);

        if (!SOLO_LETRAS.matcher(nombreField.getText().trim()).matches())
            return errorCampo("El nombre debe contener solamente letras.", nombreField);

        if (vacio(apellidoField))
            return errorCampo("Ingresa el apellido.", apellidoField);

        if (!SOLO_LETRAS.matcher(apellidoField.getText().trim()).matches())
            return errorCampo("El apellido debe contener solamente letras.", apellidoField);

        if (vacio(carreraField))
            return errorCampo("Ingresa la carrera.", carreraField);

        if (!SOLO_LETRAS.matcher(carreraField.getText().trim()).matches())
            return errorCampo("La carrera debe contener solamente letras.", carreraField);

        if (!vacio(telefonoField)) {
            String telefono = telefonoField.getText().trim().replaceAll("[\\s-]", "");

            if (!telefono.matches("9\\d{8}|\\+569\\d{8}"))
                return errorCampo("Ingresa un teléfono chileno válido.", telefonoField);
        }

        if (!vacio(correoField)
                && !CORREO.matcher(correoField.getText().trim()).matches())
            return errorCampo("Ingresa un correo válido.", correoField);

        if (tipoCombo.getValue() == null)
            return errorCampo("Selecciona el tipo de vehículo.", tipoCombo);

        if (vacio(marcaField))
            return errorCampo("Ingresa la marca.", marcaField);

        if (!TEXTO_VEHICULO.matcher(marcaField.getText().trim()).matches())
            return errorCampo("La marca contiene caracteres no válidos.", marcaField);

        if (vacio(modeloField))
            return errorCampo("Ingresa el modelo.", modeloField);

        if (!TEXTO_VEHICULO.matcher(modeloField.getText().trim()).matches())
            return errorCampo("El modelo contiene caracteres no válidos.", modeloField);

        if (vacio(colorField))
            return errorCampo("Ingresa el color.", colorField);

        if (!SOLO_LETRAS.matcher(colorField.getText().trim()).matches())
            return errorCampo("El color debe contener solamente letras.", colorField);

        if (vacio(serieField))
            return errorCampo("Ingresa el número de serie.", serieField);

        if (!SERIE.matcher(serieField.getText().trim()).matches())
            return errorCampo("El número de serie debe tener entre 3 y 100 caracteres válidos.", serieField);

        if ("Bicicleta".equals(tipoCombo.getValue())) {
            if (vacio(aroField))
                return errorCampo("Ingresa el aro de la bicicleta (entre 12 y 29).", aroField);
            try {
                double aro = Double.parseDouble(aroField.getText().trim().replace(",", "."));
                if (aro < 12 || aro > 29)
                    return errorCampo("El aro debe estar entre 12 y 29.", aroField);
            } catch (NumberFormatException e) {
                return errorCampo("El aro debe ser un número, por ejemplo 26 o 27.5.", aroField);
            }
        }

        return true;
    }

    private Usuario leerUsuario() {
        return new Usuario(
                rutField.getText().trim(),
                dvField.getText().trim().toUpperCase(),
                nombreField.getText().trim(),
                apellidoField.getText().trim(),
                carreraField.getText().trim(),
                telefonoField.getText().trim(),
                correoField.getText().trim()
        );
    }

    private Vehiculo leerVehiculo(String rut) {

        Vehiculo vehiculo;
        if ("Scooter".equals(tipoCombo.getValue())) {
            Scooter scooter = new Scooter();
            scooter.setEsElectrico(electricoCheck.isSelected());
            vehiculo = scooter;
        } else {
            Bicicleta bicicleta = new Bicicleta();
            bicicleta.setAro(Double.parseDouble(aroField.getText().trim().replace(",", ".")));
            vehiculo = bicicleta;
        }

        vehiculo.setRutUsuario(rut);
        vehiculo.setMarca(marcaField.getText().trim());
        vehiculo.setModelo(modeloField.getText().trim());
        vehiculo.setColor(colorField.getText().trim());
        vehiculo.setNumeroSerie(serieField.getText().trim());

        return vehiculo;
    }

    private boolean vacio(TextField campo) {
        return campo.getText() == null || campo.getText().trim().isEmpty();
    }

    private boolean errorCampo(String mensaje, Control control) {
        estado(mensaje, false);
        control.requestFocus();
        return false;
    }

    private void estado(String mensaje, boolean correcto) {
        estadoLabel.setText(mensaje);

        estadoLabel.setStyle(correcto
                ? "-fx-text-fill: #18733b; -fx-font-weight: bold; -fx-padding: 8;"
                : "-fx-text-fill: #b42332; -fx-font-weight: bold; -fx-padding: 8;");
    }

    @FXML
    private void limpiar() {

        rutField.clear();
        dvField.clear();
        nombreField.clear();
        apellidoField.clear();
        carreraField.clear();
        telefonoField.clear();
        correoField.clear();
        marcaField.clear();
        modeloField.clear();
        colorField.clear();
        serieField.clear();
        aroField.clear();
        electricoCheck.setSelected(false);

        tipoCombo.getSelectionModel().selectFirst();

        estado("Formulario limpio. Puedes ingresar un nuevo registro.", true);
    }

    @FXML
    private void abrirListado(ActionEvent event) {
        cambiarVista(event,
                "/cl/duoc/BikeRegister/view/listado-view.fxml");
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
            estado("No se pudo abrir la siguiente vista.", false);
        }
    }
}