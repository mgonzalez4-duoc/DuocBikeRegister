package cl.duoc.BikeRegister.model;

import java.util.List;

// Guarda los numeros que muestra la vista Inicio. No tiene SQL: solo datos.
public class ResumenDashboard {

    private int bicicletasDentro;
    private int scootersDentro;
    private int capacidad;
    private int ingresosHoy;
    private int salidasHoy;
    private List<RegistroAcceso> ultimosMovimientos;
    private List<RegistroAcceso> permanenciasLargas;

    public ResumenDashboard(int bicicletasDentro, int scootersDentro, int capacidad,
                            int ingresosHoy, int salidasHoy,
                            List<RegistroAcceso> ultimosMovimientos,
                            List<RegistroAcceso> permanenciasLargas) {
        this.bicicletasDentro = bicicletasDentro;
        this.scootersDentro = scootersDentro;
        this.capacidad = capacidad;
        this.ingresosHoy = ingresosHoy;
        this.salidasHoy = salidasHoy;
        this.ultimosMovimientos = ultimosMovimientos;
        this.permanenciasLargas = permanenciasLargas;
    }

    // Datos calculados a partir de los atributos

    public int getVehiculosDentro() {
        return bicicletasDentro + scootersDentro;
    }

    public int getDisponibles() {
        return capacidad - getVehiculosDentro();
    }

    // Porcentaje de ocupacion, de 0 a 100
    public int getPorcentajeOcupacion() {
        if (capacidad == 0) {
            return 0;
        }
        return getVehiculosDentro() * 100 / capacidad;
    }

    // Getters

    public int getBicicletasDentro() {
        return bicicletasDentro;
    }

    public int getScootersDentro() {
        return scootersDentro;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int getIngresosHoy() {
        return ingresosHoy;
    }

    public int getSalidasHoy() {
        return salidasHoy;
    }

    public List<RegistroAcceso> getUltimosMovimientos() {
        return ultimosMovimientos;
    }

    public List<RegistroAcceso> getPermanenciasLargas() {
        return permanenciasLargas;
    }
}
