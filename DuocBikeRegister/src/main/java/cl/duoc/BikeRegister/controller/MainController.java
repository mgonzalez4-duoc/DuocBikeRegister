package cl.duoc.BikeRegister.controller;

import cl.duoc.BikeRegister.Repository.RegistroDAO;
import cl.duoc.BikeRegister.model.Bicicleta;
import cl.duoc.BikeRegister.model.Scooter;
import cl.duoc.BikeRegister.model.Usuario;
import cl.duoc.BikeRegister.model.Vehiculo;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.util.regex.Pattern;

public class MainController {
    @FXML private TextField rutField, dvField, nombreField, apellidoField, carreraField;
    @FXML private TextField telefonoField, correoField, marcaField, modeloField, colorField, serieField, buscarField;
    @FXML private ComboBox<String> tipoCombo;
    @FXML private TableView<FilaRegistro> tabla;
    @FXML private TableColumn<FilaRegistro,String> colRut, colNombre, colApellido, colCarrera, colTipo, colMarca, colModelo, colSerie;
    @FXML private Label estadoLabel;

    private final RegistroDAO dao = new RegistroDAO();
    private String rutSeleccionado;

    private static final Pattern SOLO_LETRAS = Pattern.compile("[\\p{L}][\\p{L}\\s'’-]*");
    private static final Pattern TEXTO_VEHICULO = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{N}\\s.'’/-]*");
    private static final Pattern SERIE = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._/-]{2,99}");
    private static final Pattern CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @FXML public void initialize() {
        tipoCombo.setItems(FXCollections.observableArrayList("Bicicleta", "Scooter"));
        tipoCombo.getSelectionModel().selectFirst();
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colCarrera.setCellValueFactory(new PropertyValueFactory<>("carrera"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colSerie.setCellValueFactory(new PropertyValueFactory<>("serie"));
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, old, row) -> {
            if (row != null) cargarSeleccion(row);
        });

        // Validación inmediata: muestra el mensaje en la parte inferior al escribir.
        observarTexto(nombreField, "Nombre", SOLO_LETRAS, "debe contener solamente letras.");
        observarTexto(apellidoField, "Apellido", SOLO_LETRAS, "debe contener solamente letras.");
        observarTexto(carreraField, "Carrera", SOLO_LETRAS, "ingresa una carrera válida usando letras.");
        observarTexto(rutField, "RUT", Pattern.compile("\\d{0,8}"), "debe contener solamente números.");
        observarTexto(dvField, "Dígito verificador", Pattern.compile("[0-9kK]?"), "solo puede ser un número o K.");
        observarTexto(telefonoField, "Teléfono", Pattern.compile("[+0-9 ]*"), "solo puede contener números, espacios o +.");
        cargarTabla();
    }

    private void observarTexto(TextField campo, String nombre, Pattern patron, String mensaje) {
        campo.textProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null && !nuevo.isEmpty() && !patron.matcher(nuevo).matches()) {
                mostrarError(nombre + ": " + mensaje);
            } else if (estadoLabel.getText().startsWith(nombre + ":")) {
                estado("Revisa los datos antes de guardar.", false);
            }
        });
    }

    @FXML private void registrar() {
        if (!validar()) return;
        try {
            Usuario u = leerUsuario();
            Vehiculo v = leerVehiculo(u.getRut());
            dao.registrarCompleto(u, v);
            estado("Alumno y vehículo agregados correctamente.", true);
            limpiar();
            cargarTabla();
        } catch (Exception e) {
            estado(mensajeSQLException(e), false);
        }
    }

    @FXML public void buscar() { cargarTabla(); }

    @FXML public void recargar() {
        buscarField.clear();
        cargarTabla();
        estado("Listado actualizado correctamente.", true);
    }

    @FXML private void actualizar() {
        if (rutSeleccionado == null) {
            mostrarError("Primero selecciona un registro de la tabla.");
            return;
        }
        if (!validar()) return;
        try {
            Usuario u = leerUsuario();
            Vehiculo v = leerVehiculo(u.getRut());
            dao.actualizar(u, v);
            estado("Registro actualizado correctamente.", true);
            cargarTabla();
        } catch (Exception e) {
            estado(mensajeSQLException(e), false);
        }
    }

    @FXML private void eliminar() {
        if (rutSeleccionado == null) {
            mostrarError("Primero selecciona un registro de la tabla.");
            return;
        }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el estudiante y sus vehículos?", ButtonType.YES, ButtonType.NO);
        a.setHeaderText("Confirmar eliminación");
        if (a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                dao.eliminar(rutSeleccionado);
                estado("Registro eliminado correctamente.", true);
                limpiar();
                cargarTabla();
            } catch (Exception e) {
                estado(mensajeSQLException(e), false);
            }
        }
    }

    private boolean validar() {
        if (vacio(rutField)) return errorCampo("RUT", "ingresa el RUT del estudiante.", rutField);
        if (!rutField.getText().trim().matches("\\d{7,8}"))
            return errorCampo("RUT", "debe tener 7 u 8 números, sin puntos ni guion.", rutField);
        if (vacio(dvField)) return errorCampo("Dígito verificador", "ingresa el DV.", dvField);
        if (!dvField.getText().trim().matches("[0-9kK]"))
            return errorCampo("Dígito verificador", "debe ser un número entre 0 y 9 o la letra K.", dvField);
        // Proyecto académico con datos ficticios: se valida el formato del RUT,
        // pero no se exige que el DV coincida con el algoritmo módulo 11.
        if (vacio(nombreField)) return errorCampo("Nombre", "este campo es obligatorio.", nombreField);
        if (!SOLO_LETRAS.matcher(nombreField.getText().trim()).matches())
            return errorCampo("Nombre", "usa solamente letras; no ingreses números.", nombreField);
        if (vacio(apellidoField)) return errorCampo("Apellido", "este campo es obligatorio.", apellidoField);
        if (!SOLO_LETRAS.matcher(apellidoField.getText().trim()).matches())
            return errorCampo("Apellido", "usa solamente letras; no ingreses números.", apellidoField);
        if (vacio(carreraField)) return errorCampo("Carrera", "ingresa la carrera del estudiante.", carreraField);
        if (!SOLO_LETRAS.matcher(carreraField.getText().trim()).matches())
            return errorCampo("Carrera", "ingresa un nombre de carrera válido, usando letras.", carreraField);
        if (!vacio(telefonoField) && !telefonoValido(telefonoField.getText().trim()))
            return errorCampo("Teléfono", "ingresa 9 dígitos (ejemplo: 912345678) o +56912345678.", telefonoField);
        if (!vacio(correoField) && !CORREO.matcher(correoField.getText().trim()).matches())
            return errorCampo("Correo", "ingresa un correo válido (ejemplo: nombre@correo.cl).", correoField);
        if (tipoCombo.getValue() == null)
            return errorCampo("Tipo de vehículo", "selecciona bicicleta o scooter.", tipoCombo);
        if (vacio(marcaField)) return errorCampo("Marca", "ingresa la marca del vehículo.", marcaField);
        if (!TEXTO_VEHICULO.matcher(marcaField.getText().trim()).matches())
            return errorCampo("Marca", "usa letras y números; evita símbolos no válidos.", marcaField);
        if (vacio(modeloField)) return errorCampo("Modelo", "ingresa el modelo del vehículo.", modeloField);
        if (!TEXTO_VEHICULO.matcher(modeloField.getText().trim()).matches())
            return errorCampo("Modelo", "usa letras y números; evita símbolos no válidos.", modeloField);
        if (vacio(colorField)) return errorCampo("Color", "ingresa el color del vehículo.", colorField);
        if (!SOLO_LETRAS.matcher(colorField.getText().trim()).matches())
            return errorCampo("Color", "ingresa un color usando letras.", colorField);
        if (vacio(serieField)) return errorCampo("Número de serie", "ingresa el número de serie.", serieField);
        if (!SERIE.matcher(serieField.getText().trim()).matches())
            return errorCampo("Número de serie", "usa entre 3 y 100 caracteres: letras, números, punto, guion o barra.", serieField);
        estado("Validación correcta. Datos listos para guardar.", true);
        return true;
    }

    private boolean errorCampo(String campo, String mensaje, Control control) {
        mostrarError(campo + ": " + mensaje);
        control.requestFocus();
        return false;
    }

    private boolean rutValido(String rut, String dv) {
        int suma = 0, multiplicador = 2;
        for (int i = rut.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(rut.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resultado = 11 - (suma % 11);
        String esperado = resultado == 11 ? "0" : resultado == 10 ? "K" : String.valueOf(resultado);
        return esperado.equalsIgnoreCase(dv.trim());
    }

    private boolean telefonoValido(String telefono) {
        String limpio = telefono.replaceAll("[\\s-]", "");
        return limpio.matches("9\\d{8}") || limpio.matches("\\+569\\d{8}");
    }

    private boolean vacio(TextField f) {
        return f.getText() == null || f.getText().trim().isEmpty();
    }

    private Usuario leerUsuario() {
        return new Usuario(rutField.getText().trim(), dvField.getText().trim().toUpperCase(),
                nombreField.getText().trim(), apellidoField.getText().trim(), carreraField.getText().trim(),
                telefonoField.getText().trim(), correoField.getText().trim());
    }

    private Vehiculo leerVehiculo(String rut) {
        Vehiculo v = "Scooter".equals(tipoCombo.getValue()) ? new Scooter() : new Bicicleta();
        v.setRutUsuario(rut);
        v.setTipo(tipoCombo.getValue());
        v.setMarca(marcaField.getText().trim());
        v.setModelo(modeloField.getText().trim());
        v.setColor(colorField.getText().trim());
        v.setNumeroSerie(serieField.getText().trim());
        return v;
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList());
            for (String[] a : dao.listar(buscarField.getText() == null ? "" : buscarField.getText().trim()))
                tabla.getItems().add(new FilaRegistro(a));
        } catch (SQLException e) {
            estado("Error cargando datos: " + e.getMessage(), false);
        }
    }

    private void cargarSeleccion(FilaRegistro r) {
        rutSeleccionado = r.getRut();
        rutField.setText(r.getRut());
        rutField.setEditable(false);
        dvField.setText(r.dv);
        nombreField.setText(r.getNombre());
        apellidoField.setText(r.getApellido());
        carreraField.setText(r.getCarrera());
        telefonoField.setText(r.telefono == null ? "" : r.telefono);
        correoField.setText(r.correo == null ? "" : r.correo);
        tipoCombo.setValue(r.getTipo() == null ? "Bicicleta" : r.getTipo());
        marcaField.setText(r.getMarca() == null ? "" : r.getMarca());
        modeloField.setText(r.getModelo() == null ? "" : r.getModelo());
        colorField.setText(r.color == null ? "" : r.color);
        serieField.setText(r.getSerie() == null ? "" : r.getSerie());
        estado("Registro seleccionado. Modifica los datos y pulsa Actualizar.", true);
    }

    @FXML private void limpiar() {
        rutSeleccionado = null;
        rutField.setEditable(true);
        rutField.clear(); dvField.clear(); nombreField.clear(); apellidoField.clear(); carreraField.clear();
        telefonoField.clear(); correoField.clear(); marcaField.clear(); modeloField.clear(); colorField.clear();
        serieField.clear(); tipoCombo.getSelectionModel().selectFirst(); tabla.getSelectionModel().clearSelection();
        estado("Formulario limpio. Puedes ingresar un nuevo registro.", true);
    }

    private String mensajeSQLException(Exception e) {
        String m = e.getMessage() == null ? "Error inesperado." : e.getMessage();
        String min = m.toLowerCase();
        if (min.contains("duplicate") || min.contains("duplicate entry") || min.contains("numero_serie"))
            return "Error: el RUT o número de serie ya está registrado. Verifica los datos.";
        if (min.contains("foreign key")) return "Error: no se pudo relacionar el vehículo con el estudiante.";
        return "Error al guardar los datos: " + m;
    }

    private void mostrarError(String mensaje) { estado(mensaje, false); }

    private void estado(String mensaje, boolean correcto) {
        estadoLabel.setText(mensaje);
        estadoLabel.setStyle(correcto
                ? "-fx-text-fill: #18733b; -fx-font-weight: bold; -fx-padding: 8;"
                : "-fx-text-fill: #b42332; -fx-font-weight: bold; -fx-padding: 8;");
    }

    public static class FilaRegistro {
        private final String rut, dv, nombre, apellido, carrera, telefono, correo, tipo, marca, modelo, color, serie;
        FilaRegistro(String[] a) {
            rut=a[0]; dv=a[1]; nombre=a[2]; apellido=a[3]; carrera=a[4]; telefono=a[5]; correo=a[6];
            tipo=a[7]; marca=a[8]; modelo=a[9]; color=a[10]; serie=a[11];
        }
        public String getRut(){return rut;} public String getNombre(){return nombre;}
        public String getApellido(){return apellido;} public String getCarrera(){return carrera;}
        public String getTipo(){return tipo;} public String getMarca(){return marca;}
        public String getModelo(){return modelo;} public String getSerie(){return serie;}
    }
}
