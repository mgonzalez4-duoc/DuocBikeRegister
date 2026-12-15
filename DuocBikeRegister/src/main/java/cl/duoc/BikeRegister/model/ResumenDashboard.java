package cl.duoc.BikeRegister.model;

public class ResumenDashboard {

    private int totalUsuarios;
    private int totalVehiculos;
    private int vehiculosDentro;
    private int ingresosHoy;
    private int salidasHoy;

    public ResumenDashboard(int totalUsuarios, int totalVehiculos,
                            int vehiculosDentro, int ingresosHoy,
                            int salidasHoy) {
        this.totalUsuarios = totalUsuarios;
        this.totalVehiculos = totalVehiculos;
        this.vehiculosDentro = vehiculosDentro;
        this.ingresosHoy = ingresosHoy;
        this.salidasHoy = salidasHoy;
    }

    public int getTotalUsuarios() {
        return totalUsuarios;
    }

    public int getTotalVehiculos() {
        return totalVehiculos;
    }

    public int getVehiculosDentro() {
        return vehiculosDentro;
    }

    public int getIngresosHoy() {
        return ingresosHoy;
    }

    public int getSalidasHoy() {
        return salidasHoy;
    }
}
