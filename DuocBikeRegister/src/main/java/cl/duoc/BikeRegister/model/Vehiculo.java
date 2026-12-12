package cl.duoc.BikeRegister.model;

public abstract class Vehiculo {

    private String marca;
    private String modelo;
    private String color;
    private String rutUsuario;
    private String tipo;
    private String numeroSerie;


    // Constructor sin parámetros
    public Vehiculo() {
    }

    // Constructor con parámetros
    public Vehiculo(String marca, String modelo, String color, String rutUsuario, String dvUsuario, String tipo, String numeroSerie) {
        this.marca = marca;
        this.modelo = modelo;
        this.color = color;
        this.rutUsuario = rutUsuario;
        this.tipo = tipo;
        this.numeroSerie = numeroSerie;
    }

    // Getters & Setters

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

    public String getRutUsuario() {
        return rutUsuario;
    }

    public void setRutUsuario(String rutUsuario) {
        this.rutUsuario = rutUsuario;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public void setNumeroSerie(String numeroSerie) {
        this.numeroSerie = numeroSerie;
    }
}
