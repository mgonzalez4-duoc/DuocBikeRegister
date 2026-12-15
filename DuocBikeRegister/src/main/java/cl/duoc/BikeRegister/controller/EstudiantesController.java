package cl.duoc.BikeRegister.controller;

import cl.duoc.BikeRegister.config.Configuracion;
import cl.duoc.BikeRegister.model.Bicicleta;
import cl.duoc.BikeRegister.model.BikeRegisterException;
import cl.duoc.BikeRegister.model.DatosInvalidosException;
import cl.duoc.BikeRegister.model.RegistroService;
import cl.duoc.BikeRegister.model.RutUtil;
import cl.duoc.BikeRegister.model.Scooter;
import cl.duoc.BikeRegister.model.Usuario;
import cl.duoc.BikeRegister.model.Vehiculo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

// Vista "Estudiantes y vehiculos": registrar, editar y eliminar estudiantes y sus vehiculos.
// Las reglas (RN-01 a RN-04 y RN-10) las revisa RegistroService.
public class EstudiantesController {

    @FXML private TextField buscarField;
    @FXML private TableView<Usuario> usuariosTabla;
    @FXML private TableColumn<Usuario, String> colEstudiante;
    @FXML private TableColumn<Usuario, String> colVehiculos;

    @FXML private Label fichaTitulo;
    @FXML private Button eliminarEstudianteBoton;
    @FXML private TextField rutField, dvField, nombreField, apellidoField, carreraField, telefonoField, correoField;

    @FXML private Label vehiculosTituloLabel;
    @FXML private VBox vehiculosCaja;
    @FXML private VBox formularioVehiculo;
    @FXML private ToggleButton bicicletaToggle;
    @FXML private ToggleButton scooterToggle;
    @FXML private TextField marcaField, modeloField, colorField, serieField, aroField;
    @FXML private Label aroEtiqueta;
    @FXML private CheckBox electricoCheck;
    @FXML private Label avisoVehiculoLabel;
    @FXML private Label estadoLabel;

    private final RegistroService registro = new RegistroService();
    private String rutSeleccionado;                                 // null = estudiante nuevo
    private Map<String, Integer> cantidadVehiculos = new HashMap<>();  // rut -> cuantos vehiculos tiene

    private static final Pattern SOLO_LETRAS = Pattern.compile("[\\p{L}][\\p{L}\\s'’-]*");
    private static final Pattern TEXTO_VEHICULO = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{N}\\s.'’/-]*");
    private static final Pattern SERIE = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._/-]{2,99}");
    private static final Pattern CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @FXML
    public void initialize() {
        // Columna "Ana Pérez\n12.345.678-5" en dos lineas, y columna "2/2"
        colEstudiante.setCellValueFactory(fila -> new SimpleStringProperty(
                fila.getValue().getNombreCompleto() + "\n" + fila.getValue().getRutFormateado()));
        colEstudiante.setCellFactory(columna -> new CeldaDosLineas<>());
        colVehiculos.setCellValueFactory(fila -> new SimpleStringProperty(
                cantidadVehiculos.getOrDefault(fila.getValue().getRut(), 0) + "/" + Configuracion.MAX_VEHICULOS_POR_USUARIO));

        // Al elegir un estudiante se muestra su ficha
        usuariosTabla.getSelectionModel().selectedItemProperty().addListener((obs, antes, ahora) -> {
            if (ahora != null) {
                mostrarEstudiante(ahora);
            }
        });

        // La lista se filtra mientras se escribe
        buscarField.textProperty().addListener((obs, antes, ahora) -> cargarUsuarios());

        // Selector Bicicleta / Scooter: un ToggleGroup deja marcado solo uno
        ToggleGroup tipos = new ToggleGroup();
        bicicletaToggle.setToggleGroup(tipos);
        scooterToggle.setToggleGroup(tipos);
        bicicletaToggle.setSelected(true);
        tipos.selectedToggleProperty().addListener((obs, antes, ahora) -> {
            if (ahora == null) {
                antes.setSelected(true);      // no se permite dejar los dos sin marcar
            }
            actualizarCamposTipo();
        });

        VistaUtil.repartirColumnas(usuariosTabla, 70, 30);
        cargarUsuarios();
        nuevoEstudiante();
    }

    // ===== Estudiante =====

    @FXML
    private void nuevoEstudiante() {
        rutSeleccionado = null;
        usuariosTabla.getSelectionModel().clearSelection();
        fichaTitulo.setText("Nuevo estudiante");
        rutField.setEditable(true);
        dvField.setEditable(true);
        rutField.clear(); dvField.clear(); nombreField.clear(); apellidoField.clear();
        carreraField.clear(); telefonoField.clear(); correoField.clear();
        eliminarEstudianteBoton.setDisable(true);

        vehiculosCaja.getChildren().clear();
        vehiculosTituloLabel.setText("Guarda al estudiante para agregar vehículos");
        formularioVehiculo.setDisable(true);
        VistaUtil.ocultarMensaje(estadoLabel);
        rutField.requestFocus();
    }

    private void mostrarEstudiante(Usuario usuario) {
        rutSeleccionado = usuario.getRut();
        fichaTitulo.setText(usuario.getNombreCompleto());
        rutField.setText(usuario.getRut());
        dvField.setText(usuario.getDv());
        rutField.setEditable(false);       // el RUT es la clave: no se cambia (se ve gris)
        dvField.setEditable(false);
        nombreField.setText(usuario.getNombre());
        apellidoField.setText(usuario.getApellido());
        carreraField.setText(usuario.getCarrera());
        telefonoField.setText(textoONada(usuario.getTelefono()));
        correoField.setText(textoONada(usuario.getCorreo()));
        eliminarEstudianteBoton.setDisable(false);
        VistaUtil.ocultarMensaje(estadoLabel);
        cargarVehiculos();
    }

    @FXML
    private void guardarEstudiante() {
        if (!validarEstudiante()) {
            return;
        }
        Usuario usuario = leerUsuario();
        try {
            String mensaje;
            if (rutSeleccionado == null) {
                registro.registrarUsuario(usuario);      // RN-01 y RN-02 los revisa el servicio
                mensaje = "Estudiante registrado. Ahora puedes agregar sus vehículos.";
            } else {
                registro.actualizarUsuario(usuario);
                mensaje = "Datos del estudiante actualizados.";
            }
            cargarUsuarios();
            seleccionarEnTabla(usuario.getRut());    // esto vuelve a cargar la ficha...
            mostrarMensaje(mensaje, true);           // ...por eso el mensaje va al final
        } catch (BikeRegisterException e) {
            mostrarMensaje(e.getMessage(), false);
        } catch (SQLException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage(), false);
        }
    }

    @FXML
    private void eliminarEstudiante() {
        if (rutSeleccionado == null || !confirmar("¿Eliminar al estudiante y todos sus vehículos?")) {
            return;
        }
        try {
            registro.eliminarUsuario(rutSeleccionado);   // RN-10: no si esta dentro
            cargarUsuarios();
            nuevoEstudiante();
            mostrarMensaje("Estudiante eliminado.", true);
        } catch (BikeRegisterException e) {
            mostrarMensaje(e.getMessage(), false);
        } catch (SQLException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage(), false);
        }
    }

    // ===== Vehiculos =====

    @FXML
    private void agregarVehiculo() {
        if (rutSeleccionado == null || !validarVehiculo()) {
            return;
        }
        try {
            Vehiculo vehiculo = leerVehiculo(rutSeleccionado);
            registro.registrarVehiculo(vehiculo);   // RN-03 (maximo 2) y RN-04 (serie unica)
            limpiarFormularioVehiculo();
            cargarVehiculos();
            cargarUsuarios();                       // actualiza el "1/2" de la lista
            mostrarMensaje("Vehículo agregado: " + VistaUtil.nombreVehiculo(vehiculo), true);
        } catch (BikeRegisterException e) {
            mostrarMensaje(e.getMessage(), false);
        } catch (SQLException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage(), false);
        }
    }

    private void eliminarVehiculo(Vehiculo vehiculo) {
        if (!confirmar("¿Eliminar " + VistaUtil.nombreVehiculo(vehiculo) + "?")) {
            return;
        }
        try {
            registro.eliminarVehiculo(vehiculo.getId());   // RN-10: no si esta dentro
            cargarVehiculos();
            cargarUsuarios();
            mostrarMensaje("Vehículo eliminado.", true);
        } catch (BikeRegisterException e) {
            mostrarMensaje(e.getMessage(), false);
        } catch (SQLException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage(), false);
        }
    }

    // Una tarjeta por vehiculo y el formulario bloqueado si ya tiene 2 (RN-03)
    private void cargarVehiculos() {
        try {
            List<Vehiculo> vehiculos = registro.listarVehiculosDe(rutSeleccionado);
            int maximo = Configuracion.MAX_VEHICULOS_POR_USUARIO;
            vehiculosTituloLabel.setText(vehiculos.size() + " de " + maximo + " registrados");

            vehiculosCaja.getChildren().clear();
            for (Vehiculo vehiculo : vehiculos) {
                vehiculosCaja.getChildren().add(crearTarjeta(vehiculo));
            }

            boolean lleno = vehiculos.size() >= maximo;
            formularioVehiculo.setDisable(lleno);
            if (lleno) {
                avisoVehiculoLabel.setText("Ya tiene " + maximo + " vehículos. Para agregar otro, primero elimina uno.");
            } else {
                avisoVehiculoLabel.setText("Al llegar a " + maximo + " vehículos, este formulario se bloquea hasta eliminar uno.");
            }
        } catch (SQLException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage(), false);
        }
    }

    // Tarjeta de un vehiculo: nombre, detalle y boton para eliminarlo
    private HBox crearTarjeta(Vehiculo vehiculo) {
        Label titulo = new Label(VistaUtil.nombreVehiculo(vehiculo));
        titulo.getStyleClass().add("celda-titulo");
        Label detalle = new Label(VistaUtil.detalleVehiculo(vehiculo));
        detalle.getStyleClass().add("celda-detalle");

        Button eliminar = new Button();
        eliminar.setGraphic(Iconos.crear(Iconos.PAPELERA));
        eliminar.getStyleClass().add("boton-icono");
        eliminar.setOnAction(evento -> eliminarVehiculo(vehiculo));

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox tarjeta = new HBox(10, new VBox(2, titulo, detalle), espacio, eliminar);
        tarjeta.getStyleClass().add("opcion");
        tarjeta.setStyle("-fx-alignment: center-left;");
        return tarjeta;
    }

    @FXML
    private void exportar() {
        ExportarController.abrir(usuariosTabla.getScene().getWindow());
    }

    // ===== Validaciones =====

    private boolean validarEstudiante() {
        if (vacio(rutField)) return errorCampo("RUT", "ingresa el RUT del estudiante.", rutField);
        if (!rutField.getText().trim().matches("\\d{7,8}"))
            return errorCampo("RUT", "debe tener 7 u 8 números, sin puntos ni guion.", rutField);
        if (vacio(dvField)) return errorCampo("Dígito verificador", "ingresa el DV.", dvField);
        if (!dvField.getText().trim().matches("[0-9kK]"))
            return errorCampo("Dígito verificador", "debe ser un número entre 0 y 9 o la letra K.", dvField);
        if (!RutUtil.esValido(rutField.getText().trim(), dvField.getText().trim().toUpperCase()))
            return errorCampo("RUT", "el dígito verificador no corresponde a este RUT.", dvField);
        if (vacio(nombreField) || !SOLO_LETRAS.matcher(nombreField.getText().trim()).matches())
            return errorCampo("Nombre", "es obligatorio y solo puede tener letras.", nombreField);
        if (vacio(apellidoField) || !SOLO_LETRAS.matcher(apellidoField.getText().trim()).matches())
            return errorCampo("Apellido", "es obligatorio y solo puede tener letras.", apellidoField);
        if (vacio(carreraField) || !SOLO_LETRAS.matcher(carreraField.getText().trim()).matches())
            return errorCampo("Carrera", "ingresa el nombre de la carrera, con letras.", carreraField);
        if (!vacio(telefonoField) && !telefonoValido(telefonoField.getText().trim()))
            return errorCampo("Teléfono", "ingresa 9 dígitos (912345678) o +56912345678.", telefonoField);
        if (!vacio(correoField) && !CORREO.matcher(correoField.getText().trim()).matches())
            return errorCampo("Correo", "ingresa un correo válido (nombre@correo.cl).", correoField);
        return true;
    }

    private boolean validarVehiculo() {
        if (vacio(marcaField) || !TEXTO_VEHICULO.matcher(marcaField.getText().trim()).matches())
            return errorCampo("Marca", "ingresa la marca con letras y números.", marcaField);
        if (vacio(modeloField) || !TEXTO_VEHICULO.matcher(modeloField.getText().trim()).matches())
            return errorCampo("Modelo", "ingresa el modelo con letras y números.", modeloField);
        if (vacio(colorField) || !SOLO_LETRAS.matcher(colorField.getText().trim()).matches())
            return errorCampo("Color", "ingresa el color con letras.", colorField);
        if (vacio(serieField) || !SERIE.matcher(serieField.getText().trim()).matches())
            return errorCampo("N° de serie", "usa de 3 a 100 caracteres: letras, números, punto, guion o barra.", serieField);
        if (bicicletaToggle.isSelected() && vacio(aroField))
            return errorCampo("Aro", "ingresa el aro de la bicicleta (entre 12 y 29).", aroField);
        return true;
    }

    private boolean errorCampo(String campo, String mensaje, Control control) {
        mostrarMensaje(campo + ": " + mensaje, false);
        control.requestFocus();
        return false;
    }

    private boolean telefonoValido(String telefono) {
        String limpio = telefono.replaceAll("[\\s-]", "");
        return limpio.matches("9\\d{8}") || limpio.matches("\\+569\\d{8}");
    }

    private boolean vacio(TextField campo) {
        return campo.getText() == null || campo.getText().trim().isEmpty();
    }

    // ===== Leer el formulario =====

    private Usuario leerUsuario() {
        return new Usuario(rutField.getText().trim(), dvField.getText().trim().toUpperCase(),
                nombreField.getText().trim(), apellidoField.getText().trim(), carreraField.getText().trim(),
                telefonoField.getText().trim(), correoField.getText().trim());
    }

    // Polimorfismo: segun el selector se crea una Bicicleta o un Scooter, y se guarda como Vehiculo
    private Vehiculo leerVehiculo(String rut) throws DatosInvalidosException {
        Vehiculo vehiculo;
        if (scooterToggle.isSelected()) {
            Scooter scooter = new Scooter();
            scooter.setEsElectrico(electricoCheck.isSelected());
            vehiculo = scooter;
        } else {
            Bicicleta bicicleta = new Bicicleta();
            try {
                bicicleta.setAro(Double.parseDouble(aroField.getText().trim().replace(",", ".")));
            } catch (NumberFormatException e) {
                throw new DatosInvalidosException("El aro debe ser un número, por ejemplo 26 o 27.5");
            }
            vehiculo = bicicleta;
        }
        vehiculo.setRutUsuario(rut);
        vehiculo.setMarca(marcaField.getText().trim());
        vehiculo.setModelo(modeloField.getText().trim());
        vehiculo.setColor(colorField.getText().trim());
        vehiculo.setNumeroSerie(serieField.getText().trim());
        return vehiculo;
    }

    // ===== Apoyo =====

    // Carga la lista y cuenta los vehiculos de cada estudiante (para la columna "1/2")
    private void cargarUsuarios() {
        try {
            List<Usuario> usuarios = registro.listarUsuarios(buscarField.getText());
            cantidadVehiculos.clear();
            for (Usuario usuario : usuarios) {
                cantidadVehiculos.put(usuario.getRut(), registro.listarVehiculosDe(usuario.getRut()).size());
            }
            usuariosTabla.setItems(FXCollections.observableArrayList(usuarios));
        } catch (SQLException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage(), false);
        }
    }

    private void seleccionarEnTabla(String rut) {
        for (Usuario usuario : usuariosTabla.getItems()) {
            if (usuario.getRut().equals(rut)) {
                usuariosTabla.getSelectionModel().select(usuario);
            }
        }
    }

    // Bicicleta: se pide el aro. Scooter: se muestra "Es electrico" en el mismo lugar.
    private void actualizarCamposTipo() {
        boolean esBicicleta = bicicletaToggle.isSelected();
        aroField.setVisible(esBicicleta);
        electricoCheck.setVisible(!esBicicleta);
        if (esBicicleta) {
            aroEtiqueta.setText("Aro (12 a 29)");
        } else {
            aroEtiqueta.setText("Motor");
        }
    }

    private void limpiarFormularioVehiculo() {
        marcaField.clear(); modeloField.clear(); colorField.clear(); serieField.clear(); aroField.clear();
        electricoCheck.setSelected(false);
    }

    private boolean confirmar(String pregunta) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, pregunta, ButtonType.YES, ButtonType.NO);
        alerta.setHeaderText("Confirmar");
        return alerta.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void mostrarMensaje(String mensaje, boolean correcto) {
        VistaUtil.mostrarMensaje(estadoLabel, mensaje, correcto);
    }

    private String textoONada(String texto) {
        if (texto == null) {
            return "";
        }
        return texto;
    }
}
