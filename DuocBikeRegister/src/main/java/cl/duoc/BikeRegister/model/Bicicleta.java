package cl.duoc.BikeRegister.model;

public class Bicicleta extends Vehiculo {

    private double aro;

    public Bicicleta() {
        super();
    }

    public Bicicleta(String rutUsuario, String marca, String modelo, String color, String numeroSerie, double aro) {
        super(rutUsuario, marca, modelo, color, numeroSerie);
        this.aro = aro;
    }

    public double getAro() {
        return aro;
    }

    public void setAro(double aro) {
        this.aro = aro;
    }

    @Override
    public String getTipo() {
        return "Bicicleta";
    }

    @Override
    public String getDetalle() {
        return "Aro " + aro;
    }

    @Override
    public String describir() {
        return "Bicicleta " + getMarca() + " - " + getModelo() + ", color: " + getColor() + ", aro: " + aro + " (serie " + getNumeroSerie() + ")";
    }

}