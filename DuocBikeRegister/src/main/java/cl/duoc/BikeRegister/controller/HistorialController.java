package cl.duoc.BikeRegister.controller;

import cl.duoc.BikeRegister.model.AccesoService;
import cl.duoc.BikeRegister.model.DashboardService;
import cl.duoc.BikeRegister.model.RegistroAcceso;
import cl.duoc.BikeRegister.model.RegistroService;
import cl.duoc.BikeRegister.model.Usuario;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Vista Historial: todas las visitas, con filtros y paginas de 10 filas
public class HistorialController {

    private static final int FILAS_POR_PAGINA = 10;

    @FXML private Button exportarBoton;
    @FXML private TextField buscarField;
    @FXML private DatePicker desdePicker;
    @FXML private DatePicker hastaPicker;
    @FXML private ComboBox<String> estadoCombo;
    @FXML private Label conteoLabel;
    @FXML private Label mensajeLabel;
    @FXML private Button anteriorBoton;
    @FXML private Button siguienteBoton;

    @FXML private TableView<RegistroAcceso> tabla;
    @FXML private TableColumn<RegistroAcceso, String> colId;
    @FXML private TableColumn<RegistroAcceso, String> colEstudiante;
    @FXML private TableColumn<RegistroAcceso, String> colVehiculo;
    @FXML private TableColumn<RegistroAcceso, String> colIngreso;
    @FXML private TableColumn<RegistroAcceso, String> colSalida;
    @FXML private TableColumn<RegistroAcceso, String> colDuracion;
    @FXML private TableColumn<RegistroAcceso, String> colEstado;

    private RegistroService registro = new RegistroService();
    private AccesoService acceso = new AccesoService();

    private List<RegistroAcceso> todas = new ArrayList<>();      // todas las visitas de la base
    private List<RegistroAcceso> filtradas = new ArrayList<>();  // las que cumplen los filtros
    private Map<String, Usuario> usuarios = new HashMap<>();      // rut -> estudiante (para los nombres)
    private int pagina = 0;                                       // pagina actual (0 = la primera)

    @FXML
    public void initialize() {
        exportarBoton.setGraphic(Iconos.crear(Iconos.DESCARGAR));
        estadoCombo.setItems(FXCollections.observableArrayList("Todos", "Dentro", "Salió"));
        estadoCombo.getSelectionModel().selectFirst();

        colId.setCellValueFactory(fila -> new SimpleStringProperty(String.valueOf(fila.getValue().getId())));
        colEstudiante.setCellValueFactory(fila -> new SimpleStringProperty(textoEstudiante(fila.getValue())));
        colEstudiante.setCellFactory(columna -> new CeldaDosLineas<>());
        colVehiculo.setCellValueFactory(fila -> new SimpleStringProperty(VistaUtil.nombreVehiculo(fila.getValue().getVehiculo())));
        colIngreso.setCellValueFactory(fila -> new SimpleStringProperty(
                fila.getValue().getFechaIngreso().format(VistaUtil.FORMATO_DIA) + "\n"
                        + fila.getValue().getFechaIngreso().format(VistaUtil.FORMATO_HORA)));
        colSalida.setCellValueFactory(fila -> new SimpleStringProperty(textoSalida(fila.getValue())));
        colDuracion.setCellValueFactory(fila -> new SimpleStringProperty(textoDuracion(fila.getValue())));
        colEstado.setCellValueFactory(fila -> new SimpleStringProperty(textoEstado(fila.getValue())));
        colEstado.setCellFactory(columna -> new CeldaChip<>());

        VistaUtil.repartirColumnas(tabla, 6, 20, 22, 11, 11, 13, 17);
        cargarDatos();
    }

    // Lee todo desde la base de datos una vez; los filtros trabajan sobre la lista en memoria
    private void cargarDatos() {
        try {
            todas = acceso.listarHistorial();
            usuarios.clear();
            for (Usuario usuario : registro.listarUsuarios("")) {
                usuarios.put(usuario.getRut(), usuario);
            }
            filtrar();
        } catch (SQLException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, "Error de base de datos: " + e.getMessage(), false);
        }
    }

    @FXML
    private void filtrar() {
        String texto = buscarField.getText().trim().toLowerCase().replace(".", "");
        LocalDate desde = desdePicker.getValue();
        LocalDate hasta = hastaPicker.getValue();
        String estado = estadoCombo.getValue();

        filtradas = new ArrayList<>();
        for (RegistroAcceso visita : todas) {
            LocalDate dia = visita.getFechaIngreso().toLocalDate();
            if (!texto.isEmpty() && !textoParaBuscar(visita).contains(texto)) {
                continue;   // no coincide: se salta esta visita
            }
            if (desde != null && dia.isBefore(desde)) {
                continue;
            }
            if (hasta != null && dia.isAfter(hasta)) {
                continue;
            }
            if (estado.equals("Dentro") && !visita.estaDentro()) {
                continue;
            }
            if (estado.equals("Salió") && visita.estaDentro()) {
                continue;
            }
            filtradas.add(visita);
        }
        pagina = 0;
        mostrarPagina();
    }

    // Muestra solo las filas de la pagina actual
    private void mostrarPagina() {
        int desde = pagina * FILAS_POR_PAGINA;
        int hasta = Math.min(desde + FILAS_POR_PAGINA, filtradas.size());
        tabla.setItems(FXCollections.observableArrayList(filtradas.subList(desde, hasta)));

        conteoLabel.setText("Mostrando " + (hasta - desde) + " de " + filtradas.size() + " visitas");
        anteriorBoton.setDisable(pagina == 0);
        siguienteBoton.setDisable(hasta >= filtradas.size());
    }

    @FXML
    private void paginaAnterior() {
        pagina--;
        mostrarPagina();
    }

    @FXML
    private void paginaSiguiente() {
        pagina++;
        mostrarPagina();
    }

    @FXML
    private void limpiarFiltros() {
        buscarField.clear();
        desdePicker.setValue(null);
        hastaPicker.setValue(null);
        estadoCombo.getSelectionModel().selectFirst();
        cargarDatos();
    }

    @FXML
    private void exportar() {
        ExportarController.abrir(tabla.getScene().getWindow());
    }

    // Junta en un texto todo lo que se puede buscar: nombre, rut y serie
    private String textoParaBuscar(RegistroAcceso visita) {
        return (textoEstudiante(visita) + " " + visita.getVehiculo().getRutUsuario() + " "
                + visita.getVehiculo().getNumeroSerie()).toLowerCase().replace(".", "");
    }

    // "Ana Pérez\n12.345.678-5"
    private String textoEstudiante(RegistroAcceso visita) {
        Usuario usuario = usuarios.get(visita.getVehiculo().getRutUsuario());
        if (usuario == null) {
            return visita.getVehiculo().getRutUsuario();
        }
        return usuario.getNombreCompleto() + "\n" + usuario.getRutFormateado();
    }

    private String textoSalida(RegistroAcceso visita) {
        if (visita.getFechaSalida() == null) {
            return "—";
        }
        return visita.getFechaSalida().format(VistaUtil.FORMATO_DIA) + "\n"
                + visita.getFechaSalida().format(VistaUtil.FORMATO_HORA);
    }

    // La duracion se muestra si ya salio, o si lleva mas de 12 horas dentro
    private String textoDuracion(RegistroAcceso visita) {
        if (visita.estaDentro() && !esPermanenciaLarga(visita)) {
            return "—";
        }
        return VistaUtil.textoDuracion(visita.getDuracion());
    }

    private String textoEstado(RegistroAcceso visita) {
        if (!visita.estaDentro()) {
            return "Salió";
        }
        if (esPermanenciaLarga(visita)) {
            return "Dentro +12 h";
        }
        return "Dentro";
    }

    private boolean esPermanenciaLarga(RegistroAcceso visita) {
        return visita.estaDentro() && visita.getDuracion().toHours() >= DashboardService.HORAS_PERMANENCIA_LARGA;
    }
}
