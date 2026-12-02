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

public class MainController {
    @FXML private TextField rutField,dvField,nombreField,apellidoField,carreraField,telefonoField,correoField,marcaField,modeloField,colorField,serieField,buscarField;
    @FXML private ComboBox<String> tipoCombo;
    @FXML private TableView<FilaRegistro> tabla;
    @FXML private TableColumn<FilaRegistro,String> colRut,colNombre,colApellido,colCarrera,colTipo,colMarca,colModelo,colSerie;
    @FXML private Label estadoLabel;
    private final RegistroDAO dao = new RegistroDAO();
    private String rutSeleccionado;

    @FXML public void initialize() {
        tipoCombo.setItems(FXCollections.observableArrayList("Bicicleta","Scooter")); tipoCombo.getSelectionModel().selectFirst();
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut")); colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido")); colCarrera.setCellValueFactory(new PropertyValueFactory<>("carrera"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo")); colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo")); colSerie.setCellValueFactory(new PropertyValueFactory<>("serie"));
        tabla.getSelectionModel().selectedItemProperty().addListener((obs,old,row)->{ if(row!=null) cargarSeleccion(row); });
        cargarTabla();
    }
    @FXML private void registrar() {
        if(!validar()) return;
        try { Usuario u=leerUsuario(); Vehiculo v=leerVehiculo(u.getRut());
            dao.registrarCompleto(u,v); estado("Registro guardado correctamente."); limpiar(); cargarTabla();
        } catch(Exception e){ estado("No se pudo registrar: "+e.getMessage()); }
    }
    @FXML public void buscar(){ cargarTabla(); }
    @FXML public void recargar(){ buscarField.clear(); cargarTabla(); estado("Listado actualizado."); }
    @FXML private void actualizar(){
        if(rutSeleccionado==null){estado("Primero selecciona un registro de la tabla.");return;}
        if(!validar())return;
        try{ Usuario u=leerUsuario(); Vehiculo v=leerVehiculo(u.getRut()); dao.actualizar(u,v); estado("Registro actualizado."); cargarTabla(); }
        catch(Exception e){estado("No se pudo actualizar: "+e.getMessage());}
    }
    @FXML private void eliminar(){
        if(rutSeleccionado==null){estado("Primero selecciona un registro de la tabla.");return;}
        Alert a=new Alert(Alert.AlertType.CONFIRMATION,"¿Eliminar el estudiante y sus vehículos?",ButtonType.YES,ButtonType.NO); a.setHeaderText("Confirmar eliminación");
        if(a.showAndWait().orElse(ButtonType.NO)==ButtonType.YES){try{dao.eliminar(rutSeleccionado);estado("Registro eliminado.");limpiar();cargarTabla();}catch(Exception e){estado("No se pudo eliminar: "+e.getMessage());}}
    }
    private boolean validar(){
        if(vacio(rutField)||vacio(dvField)||vacio(nombreField)||vacio(apellidoField)||vacio(carreraField)||vacio(marcaField)||vacio(modeloField)||vacio(colorField)||vacio(serieField)||tipoCombo.getValue()==null){estado("Completa todos los campos obligatorios.");return false;}
        if(!rutField.getText().trim().matches("\\d{7,8}")){estado("El RUT debe contener 7 u 8 dígitos, sin puntos ni guion.");return false;}
        if(!dvField.getText().trim().matches("[0-9kK]")){estado("El dígito verificador debe ser 0-9 o K.");return false;}
        return true;
    }
    private boolean vacio(TextField f){return f.getText()==null||f.getText().trim().isEmpty();}
    private Usuario leerUsuario(){return new Usuario(rutField.getText().trim(),dvField.getText().trim().toUpperCase(),nombreField.getText().trim(),apellidoField.getText().trim(),carreraField.getText().trim(),telefonoField.getText().trim(),correoField.getText().trim());}
    private Vehiculo leerVehiculo(String rut){Vehiculo v="Scooter".equals(tipoCombo.getValue())?new Scooter():new Bicicleta();v.setRutUsuario(rut);v.setTipo(tipoCombo.getValue());v.setMarca(marcaField.getText().trim());v.setModelo(modeloField.getText().trim());v.setColor(colorField.getText().trim());v.setNumeroSerie(serieField.getText().trim());return v;}
    private void cargarTabla(){try{tabla.setItems(FXCollections.observableArrayList());for(String[] a:dao.listar(buscarField.getText()==null?"":buscarField.getText().trim()))tabla.getItems().add(new FilaRegistro(a));}catch(SQLException e){estado("Error cargando datos: "+e.getMessage());}}
    private void cargarSeleccion(FilaRegistro r){rutSeleccionado=r.getRut();rutField.setText(r.getRut());rutField.setEditable(false);dvField.setText(r.dv);nombreField.setText(r.getNombre());apellidoField.setText(r.getApellido());carreraField.setText(r.getCarrera());telefonoField.setText(r.telefono);correoField.setText(r.correo);tipoCombo.setValue(r.getTipo()==null?"Bicicleta":r.getTipo());marcaField.setText(r.getMarca());modeloField.setText(r.getModelo());colorField.setText(r.color);serieField.setText(r.getSerie());estado("Registro seleccionado. Para editar, modifica los campos en Registro y usa Actualizar.");}
    @FXML private void limpiar(){rutSeleccionado=null;rutField.setEditable(true);rutField.clear();dvField.clear();nombreField.clear();apellidoField.clear();carreraField.clear();telefonoField.clear();correoField.clear();marcaField.clear();modeloField.clear();colorField.clear();serieField.clear();tipoCombo.getSelectionModel().selectFirst();tabla.getSelectionModel().clearSelection();}
    private void estado(String s){estadoLabel.setText(s);}

    public static class FilaRegistro {
        private final String rut,dv,nombre,apellido,carrera,telefono,correo,tipo,marca,modelo,color,serie;
        FilaRegistro(String[] a){rut=a[0];dv=a[1];nombre=a[2];apellido=a[3];carrera=a[4];telefono=a[5];correo=a[6];tipo=a[7];marca=a[8];modelo=a[9];color=a[10];serie=a[11];}
        public String getRut(){return rut;} public String getNombre(){return nombre;} public String getApellido(){return apellido;} public String getCarrera(){return carrera;} public String getTipo(){return tipo;} public String getMarca(){return marca;} public String getModelo(){return modelo;} public String getSerie(){return serie;}
    }
}
