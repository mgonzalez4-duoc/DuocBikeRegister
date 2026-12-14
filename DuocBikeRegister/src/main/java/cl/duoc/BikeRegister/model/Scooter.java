package cl.duoc.BikeRegister.model;

public class Scooter extends Vehiculo {
    private boolean esElectrico;

    public Scooter() {
        super();
    }

    public Scooter(String rutUsuario, String marca, String modelo, String color, String numeroSerie, boolean esElectrico) {
        super(rutUsuario, marca, modelo, color, numeroSerie);
        this.esElectrico = esElectrico;
    }

    public boolean isEsElectrico(){
        return esElectrico;
    }

    public void setEsElectrico(boolean esElectrico) {
        this.esElectrico = esElectrico;
    }

    @Override
    public String getTipo() {
        return "Scooter";
    }

    @Override
    public String getDetalle() {
        if (esElectrico) {
            return "Eléctrico";
        } else {
            return "No eléctrico";
        }
    }

    @Override
    public String describir() {
        return "Scooter " + getMarca() + " " + getModelo() + ", color " + getColor() + ", " + getDetalle().toLowerCase() + " (serie " + getNumeroSerie() + ")";
    }
}