package cl.duoc.BikeRegister.model;

public abstract class Vehiculo implements Exportable {

    private int id;
    private String rutUsuario;
    private String marca;
    private String modelo;
    private String color;
    private String numeroSerie;


    // Constructor sin parámetros
    public Vehiculo() {
    }

    // Constructor con parámetros
    public Vehiculo(String rutUsuario, String marca, String modelo, String color, String numeroSerie) {
        this.rutUsuario = rutUsuario;
        this.marca = marca;
        this.modelo = modelo;
        this.color = color;
        this.numeroSerie = numeroSerie;
    }

    //Devuelve el tipo --> Bicileta / Scooter
    public abstract String getTipo();

    // Devuelve el dato propio del tipo --> Aro / Electrico
    public abstract String getDetalle();

    // Devuelve la descripción completa del vehiculo
    public abstract String describir();




    // Getters & Setters

    public int getId(){return id;}

    public void setId(int id){this.id = id;}

    public String getRutUsuario(){ return rutUsuario;}

    public void setRutUsuario(String rutUsuario){
        this.rutUsuario = rutUsuario;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public void setNumeroSerie(String numeroSerie) {
        this.numeroSerie = numeroSerie;
    }

    @Override
    public String toString() {
        return describir();
    }

    // Metodos de la interfaz Exportable.
    // Se escriben una sola vez aqui y sirven para Bicicleta y Scooter.

    @Override
    public String[] encabezados() {
        return new String[] {
                "ID", "RUT dueño", "Tipo", "Marca",
                "Modelo", "Color", "N° serie", "Detalle"
        };
    }

    @Override
    public String[] valores() {
        return new String[] {
                String.valueOf(id),
                rutUsuario,
                getTipo(),
                marca,
                modelo,
                color,
                numeroSerie,
                getDetalle()
        };
    }
}
