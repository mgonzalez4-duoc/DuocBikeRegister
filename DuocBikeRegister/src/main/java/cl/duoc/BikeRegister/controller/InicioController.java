package cl.duoc.BikeRegister.controller;

import cl.duoc.BikeRegister.model.DashboardService;
import cl.duoc.BikeRegister.model.RegistroAcceso;
import cl.duoc.BikeRegister.model.RegistroService;
import cl.duoc.BikeRegister.model.ResumenDashboard;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;

// Vista Inicio: muestra el resumen que arma DashboardService (etapa 8)
public class InicioController {

    @FXML private Button registrarBoton;
    @FXML private Label dentroLabel;
    @FXML private Label detalleDentroLabel;
    @FXML private Label disponiblesLabel;
    @FXML private Label capacidadLabel;
    @FXML private ProgressBar ocupacionBarra;
    @FXML private Label ocupacionLabel;
    @FXML private Label ingresosLabel;
    @FXML private Label salidasLabel;
    @FXML private Label siguenDentroLabel;
    @FXML private Label mensajeLabel;
    @FXML private VBox largasCaja;

    @FXML private TableView<RegistroAcceso> movimientosTabla;
    @FXML private TableColumn<RegistroAcceso, String> colHora;
    @FXML private TableColumn<RegistroAcceso, String> colMovimiento;
    @FXML private TableColumn<RegistroAcceso, String> colEstudiante;
    @FXML private TableColumn<RegistroAcceso, String> colVehiculo;

    private DashboardService dashboard = new DashboardService();
    private RegistroService registro = new RegistroService();

    @FXML
    public void initialize() {
        registrarBoton.setGraphic(Iconos.crear(Iconos.ACCESO));

        // Que texto muestra cada columna (fila.getValue() es el RegistroAcceso de esa fila)
        colHora.setCellValueFactory(fila -> new SimpleStringProperty(VistaUtil.horaUltimoMovimiento(fila.getValue())));
        colMovimiento.setCellValueFactory(fila -> new SimpleStringProperty(VistaUtil.ultimoMovimiento(fila.getValue())));
        colEstudiante.setCellValueFactory(fila -> new SimpleStringProperty(nombreDe(fila.getValue())));
        colVehiculo.setCellValueFactory(fila -> new SimpleStringProperty(VistaUtil.nombreVehiculo(fila.getValue().getVehiculo())));

        // La columna Movimiento se dibuja como etiqueta de color
        colMovimiento.setCellFactory(columna -> new CeldaChip<>());

        VistaUtil.repartirColumnas(movimientosTabla, 12, 18, 30, 40);
        actualizar();
    }

    @FXML
    private void actualizar() {
        try {
            ResumenDashboard resumen = dashboard.obtenerResumen();

            dentroLabel.setText(String.valueOf(resumen.getVehiculosDentro()));
            detalleDentroLabel.setText(resumen.getBicicletasDentro() + " bicicletas · "
                    + resumen.getScootersDentro() + " scooters");

            disponiblesLabel.setText(String.valueOf(resumen.getDisponibles()));
            capacidadLabel.setText("de " + resumen.getCapacidad());
            ocupacionLabel.setText("Ocupación " + resumen.getPorcentajeOcupacion() + " %");
            ocupacionBarra.setProgress(resumen.getPorcentajeOcupacion() / 100.0);

            ingresosLabel.setText(String.valueOf(resumen.getIngresosHoy()));
            salidasLabel.setText(String.valueOf(resumen.getSalidasHoy()));
            siguenDentroLabel.setText(resumen.getVehiculosDentro() + " vehículos siguen dentro");

            movimientosTabla.setItems(FXCollections.observableArrayList(resumen.getUltimosMovimientos()));

            mostrarPermanenciasLargas(resumen);
            VistaUtil.ocultarMensaje(mensajeLabel);
        } catch (SQLException e) {
            VistaUtil.mostrarMensaje(mensajeLabel, "No se pudo cargar el resumen: " + e.getMessage(), false);
        }
    }

    // Un bloque por cada vehiculo que lleva mas de 12 horas dentro
    private void mostrarPermanenciasLargas(ResumenDashboard resumen) {
        largasCaja.getChildren().clear();
        if (resumen.getPermanenciasLargas().isEmpty()) {
            Label vacio = new Label("No hay vehículos con más de 12 horas dentro.");
            vacio.getStyleClass().add("texto-suave");
            largasCaja.getChildren().add(vacio);
            return;
        }
        for (RegistroAcceso visita : resumen.getPermanenciasLargas()) {
            Label nombre = new Label(nombreDe(visita));
            nombre.getStyleClass().add("texto-fuerte");
            Label detalle = new Label(VistaUtil.nombreVehiculo(visita.getVehiculo()) + " · desde " + textoDesde(visita));
            detalle.getStyleClass().add("texto-suave");
            detalle.setWrapText(true);
            largasCaja.getChildren().add(new VBox(2, nombre, detalle));
        }
    }

    // "hoy 08:30", "ayer 21:10" o "12-12 21:10"
    private String textoDesde(RegistroAcceso visita) {
        LocalDate dia = visita.getFechaIngreso().toLocalDate();
        String hora = visita.getFechaIngreso().format(VistaUtil.FORMATO_HORA);
        if (dia.equals(LocalDate.now())) {
            return "hoy " + hora;
        }
        if (dia.equals(LocalDate.now().minusDays(1))) {
            return "ayer " + hora;
        }
        return visita.getFechaIngreso().format(VistaUtil.FORMATO_DIA_HORA);
    }

    @FXML
    private void irAControlAcceso() {
        PrincipalController.getInstancia().mostrarAcceso();
    }

    @FXML
    private void irAHistorial() {
        PrincipalController.getInstancia().mostrarHistorial();
    }

    @FXML
    private void exportar() {
        ExportarController.abrir(movimientosTabla.getScene().getWindow());
    }

    // Nombre del dueno del vehiculo de la visita
    private String nombreDe(RegistroAcceso visita) {
        try {
            return registro.nombreEstudiante(visita.getVehiculo().getRutUsuario());
        } catch (SQLException e) {
            return visita.getVehiculo().getRutUsuario();
        }
    }
}
