package cl.duoc.BikeRegister;

import cl.duoc.BikeRegister.model.DashboardService;
import cl.duoc.BikeRegister.model.RegistroAcceso;
import cl.duoc.BikeRegister.model.ResumenDashboard;

import java.sql.SQLException;

// Imprime en consola los mismos numeros que mostrara la vista Inicio
public class PruebaDashboard {

    public static void main(String[] args) {

        DashboardService servicio = new DashboardService();

        try {
            ResumenDashboard resumen = servicio.obtenerResumen();

            System.out.println("Vehiculos dentro: " + resumen.getVehiculosDentro()
                    + " (" + resumen.getBicicletasDentro() + " bicicletas, "
                    + resumen.getScootersDentro() + " scooters)");
            System.out.println("Disponibles: " + resumen.getDisponibles() + " de " + resumen.getCapacidad()
                    + " (ocupacion " + resumen.getPorcentajeOcupacion() + " %)");
            System.out.println("Ingresos de hoy: " + resumen.getIngresosHoy());
            System.out.println("Salidas de hoy: " + resumen.getSalidasHoy());

            System.out.println("Ultimos movimientos:");
            for (RegistroAcceso registro : resumen.getUltimosMovimientos()) {
                System.out.println("   " + registro.getVehiculo().describir());
            }

            System.out.println("Permanencias largas: " + resumen.getPermanenciasLargas().size());

        } catch (SQLException e) {
            System.out.println("ERROR de base de datos: " + e.getMessage());
        }
    }
}
