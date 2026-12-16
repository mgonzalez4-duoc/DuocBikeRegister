package cl.duoc.BikeRegister.controller;

import cl.duoc.BikeRegister.config.Configuracion;
import cl.duoc.BikeRegister.model.AccesoService;
import cl.duoc.BikeRegister.model.BikeRegisterException;
import cl.duoc.BikeRegister.model.RegistroAcceso;
import cl.duoc.BikeRegister.model.RegistroService;
import cl.duoc.BikeRegister.model.RutUtil;
import cl.duoc.BikeRegister.model.Usuario;
import cl.duoc.BikeRegister.model.Vehiculo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

// Vista Control de acceso: el guardia registra ingresos y salidas.
// Las reglas (RN-05 a RN-09) las revisa AccesoService; aqui solo se muestran sus mensajes.
public class ControlAccesoController {

    @FXML private TextField busquedaField;
    @FXML private Label avatarLabel;
    @FXML private Label nombreLabel;
    @FXML private Label datosLabel;
    @FXML private Label estadoChip;
    @FXML private Label vehiculosTituloLabel;
    @FXML private VBox vehiculosCaja;
    @FXML private Label mensajeLabel;
    @FXML private Button ingresoBoton;
    @FXML private Button salidaBoton;
    @FXML private Label contadorLabel;

    @FXML private TableView<RegistroAcceso> dentroTabla;
    @FXML private TableColumn<RegistroAcceso, String> colIngreso;
    @FXML private TableColumn<RegistroAcceso, String> colDentro;
    @FXML private TableColumn<RegistroAcceso, String> colAccion;

    private RegistroService registro = new RegistroService();
    private AccesoService acceso = new AccesoService();

    private Usuario usuarioActual;                          // estudiante que se esta mostrando
    private ToggleGroup grupoVehiculos = new ToggleGroup(); // solo un vehiculo elegido a la vez

    @FXML
    public void initialize() {
        ingresoBoton.setGraphic(Iconos.crear(Iconos.ACCESO));
        salidaBoton.setGraphic(Iconos.crear(Iconos.SALIDA));

        // Tabla de la derecha: hora de ingreso, "Nombre\nVehiculo" y un boton Salida
        colIngreso.setCellValueFactory(fila -> new SimpleStringProperty(
                fila.getValue().getFechaIngreso().format(VistaUtil.FORMATO_HORA)));
        colDentro.setCellValueFactory(fila -> new SimpleStringProperty(
                nombreDe(fila.getValue()) + "\n" + VistaUtil.nombreVehiculo(fila.getValue().getVehiculo())));
        colDentro.setCellFactory(columna -> new CeldaDosLineas<>());
        colAccion.setCellFactory(columna -> new CeldaBoton<>("Salida", visita -> salidaDesdeTabla(visita)));

        // Al elegir otro vehiculo se habilita el boton que corresponde
        grupoVehiculos.selectedToggleProperty().addListener((obs, antes, ahora) -> actualizarBotones());

        VistaUtil.repartirColumnas(dentroTabla, 18, 56, 26);
        cargarDentro();
    }

    // Busca por RUT (con o sin puntos y DV) o por numero de serie
    @FXML
    private void buscar() {
        String texto = busquedaField.getText().trim();
        if (texto.isEmpty()) {
            VistaUtil.mostrarMensaje(mensajeLabel, "Escribe un RUT o un número de serie.", false);
            return;
        }

        // Para reconocer el RUT se sacan puntos y espacios: "12.345.678-5" -> "12345678-5"
        String limpio = texto.replace(".", "").replace(" ", "").toUpperCase();

        try {
            if (limpio.matches("\\d{7,8}-[0-9K]")) {
                // RUT con digito verificador: se valida antes de buscar (RN-01)
                String[] partes = limpio.split("-");
                if (!RutUtil.esValido(partes[0], partes[1])) {
                    VistaUtil.mostrarMensaje(mensajeLabel, "El RUT no es válido: el dígito verificador no corresponde.", false);
                    return;
                }
                cargarEstudiante(partes[0], 0);
            } else if (limpio.matches("\\d{7,8}")) {
                cargarEstudiante(limpio, 0);     // RUT sin digito verificador
            } else {
                // Si no parece RUT, se busca como numero de serie
                Vehiculo vehiculo = registro.buscarVehiculoPorSerie(texto);
                if (vehiculo == null) {
                    limpiarFicha();
                    VistaUtil.mostrarMensaje(mensajeLabel, "No hay ningún vehículo con la serie " + texto + ".", false);
                    return;
                }
                cargarEstudiante(vehiculo.getRutUsuario(), vehiculo.getId());
            }
        } catch (SQLException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, "Error de base de datos: " + e.getMessage(), false);
        }
    }

    @FXML
    private void registrarIngreso() {
        Vehiculo vehiculo = vehiculoElegido();
        if (vehiculo == null) {
            return;
        }
        try {
            RegistroAcceso visita = acceso.registrarIngreso(vehiculo.getId());
            cargarEstudiante(usuarioActual.getRut(), vehiculo.getId());
            cargarDentro();
            VistaUtil.mostrarMensaje(mensajeLabel, "Ingreso registrado a las "
                    + visita.getFechaIngreso().format(VistaUtil.FORMATO_HORA) + ": "
                    + VistaUtil.nombreVehiculo(vehiculo), true);
        } catch (BikeRegisterException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, e.getMessage(), false);   // regla que no se cumplio
        } catch (SQLException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, "Error de base de datos: " + e.getMessage(), false);
        }
    }

    @FXML
    private void registrarSalida() {
        Vehiculo vehiculo = vehiculoElegido();
        if (vehiculo != null) {
            salida(vehiculo);
        }
    }

    // Boton "Salida" de una fila de la tabla de la derecha
    private void salidaDesdeTabla(RegistroAcceso visita) {
        if (visita != null) {
            salida(visita.getVehiculo());
        }
    }

    private void salida(Vehiculo vehiculo) {
        try {
            RegistroAcceso visita = acceso.registrarSalida(vehiculo.getId());
            cargarEstudiante(vehiculo.getRutUsuario(), vehiculo.getId());
            cargarDentro();
            VistaUtil.mostrarMensaje(mensajeLabel, "Salida registrada: " + VistaUtil.nombreVehiculo(vehiculo)
                    + ". Estuvo dentro " + VistaUtil.textoDuracion(visita.getDuracion()) + ".", true);
        } catch (BikeRegisterException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, e.getMessage(), false);
        } catch (SQLException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, "Error de base de datos: " + e.getMessage(), false);
        }
    }

    // Muestra la ficha del estudiante y una tarjeta por cada vehiculo.
    // idVehiculo: el que queda elegido (0 = el que esta dentro, o el primero).
    private void cargarEstudiante(String rut, int idVehiculo) {
        try {
            Usuario usuario = registro.buscarUsuario(rut);
            if (usuario == null) {
                limpiarFicha();
                VistaUtil.mostrarMensaje(mensajeLabel, "No hay ningún estudiante con el RUT " + rut + ".", false);
                return;
            }
            usuarioActual = usuario;
            avatarLabel.setText(VistaUtil.iniciales(usuario));
            nombreLabel.setText(usuario.getNombreCompleto());
            datosLabel.setText(usuario.getRutFormateado() + " · " + usuario.getCarrera());

            List<Vehiculo> vehiculos = registro.listarVehiculosDe(rut);
            vehiculosTituloLabel.setText("Vehículos registrados (" + vehiculos.size() + " de "
                    + Configuracion.MAX_VEHICULOS_POR_USUARIO + ")");

            vehiculosCaja.getChildren().clear();
            grupoVehiculos.getToggles().clear();
            boolean estudianteDentro = false;
            RadioButton aElegir = null;

            for (Vehiculo vehiculo : vehiculos) {
                boolean dentro = acceso.estaDentro(vehiculo.getId());
                RadioButton tarjeta = crearTarjeta(vehiculo, dentro);
                vehiculosCaja.getChildren().add(tarjeta);
                if (dentro) {
                    estudianteDentro = true;
                }
                if (aElegir == null || vehiculo.getId() == idVehiculo || (idVehiculo == 0 && dentro)) {
                    aElegir = tarjeta;
                }
            }
            if (aElegir != null) {
                aElegir.setSelected(true);
            }

            estadoChip.getStyleClass().removeAll("chip-dentro", "chip-fuera");
            if (estudianteDentro) {
                estadoChip.setText("● Dentro del recinto");
                estadoChip.getStyleClass().add("chip-dentro");
            } else {
                estadoChip.setText("● Fuera del recinto");
                estadoChip.getStyleClass().add("chip-fuera");
            }
            estadoChip.setVisible(true);

            if (vehiculos.isEmpty()) {
                VistaUtil.mostrarMensaje(mensajeLabel, "El estudiante no tiene vehículos registrados.", false);
            } else {
                VistaUtil.ocultarMensaje(mensajeLabel);
            }
            actualizarBotones();
        } catch (SQLException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, "Error de base de datos: " + e.getMessage(), false);
        }
    }

    // Tarjeta seleccionable: un RadioButton con el nombre del vehiculo y su detalle
    private RadioButton crearTarjeta(Vehiculo vehiculo, boolean dentro) {
        Label titulo = new Label(VistaUtil.nombreVehiculo(vehiculo));
        titulo.getStyleClass().add("celda-titulo");
        String detalle = VistaUtil.detalleVehiculo(vehiculo);
        if (dentro) {
            detalle = detalle + " · Dentro ahora";
        }
        Label linea = new Label(detalle);
        linea.getStyleClass().add("celda-detalle");

        RadioButton tarjeta = new RadioButton();
        tarjeta.setGraphic(new VBox(2, titulo, linea));
        tarjeta.setUserData(vehiculo);          // guardamos el vehiculo dentro de la tarjeta
        tarjeta.setToggleGroup(grupoVehiculos);
        tarjeta.getStyleClass().add("opcion");
        tarjeta.setMaxWidth(Double.MAX_VALUE);
        return tarjeta;
    }

    private Vehiculo vehiculoElegido() {
        if (grupoVehiculos.getSelectedToggle() == null) {
            VistaUtil.mostrarMensaje(mensajeLabel, "Elige un vehículo.", false);
            return null;
        }
        return (Vehiculo) grupoVehiculos.getSelectedToggle().getUserData();
    }

    // Solo se habilita el boton que corresponde: INGRESO si esta fuera, SALIDA si esta dentro
    private void actualizarBotones() {
        if (grupoVehiculos.getSelectedToggle() == null) {
            ingresoBoton.setDisable(true);
            salidaBoton.setDisable(true);
            return;
        }
        Vehiculo vehiculo = (Vehiculo) grupoVehiculos.getSelectedToggle().getUserData();
        try {
            boolean dentro = acceso.estaDentro(vehiculo.getId());
            ingresoBoton.setDisable(dentro);
            salidaBoton.setDisable(!dentro);
        } catch (SQLException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, "Error de base de datos: " + e.getMessage(), false);
        }
    }

    // Tabla de la derecha y contador "4 / 50"
    private void cargarDentro() {
        try {
            List<RegistroAcceso> dentro = acceso.listarDentro();
            dentroTabla.setItems(FXCollections.observableArrayList(dentro));
            contadorLabel.setText(dentro.size() + " / " + Configuracion.CAPACIDAD_ESTACIONAMIENTOS);
        } catch (SQLException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, "Error de base de datos: " + e.getMessage(), false);
        }
    }

    private void limpiarFicha() {
        usuarioActual = null;
        avatarLabel.setText("?");
        nombreLabel.setText("Sin estudiante");
        datosLabel.setText("Busca por RUT o número de serie");
        estadoChip.setVisible(false);
        vehiculosCaja.getChildren().clear();
        grupoVehiculos.getToggles().clear();
        vehiculosTituloLabel.setText("Vehículos registrados");
        actualizarBotones();
    }

    private String nombreDe(RegistroAcceso visita) {
        try {
            return registro.nombreEstudiante(visita.getVehiculo().getRutUsuario());
        } catch (SQLException e) {
            return visita.getVehiculo().getRutUsuario();
        }
    }
}
