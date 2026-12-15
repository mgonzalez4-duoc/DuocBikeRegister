package cl.duoc.BikeRegister;

import cl.duoc.BikeRegister.model.DashboardService;
import cl.duoc.BikeRegister.model.ResumenDashboard;

import java.sql.SQLException;

public class PruebaDashboard {

    public static void main(String[] args) {

        DashboardService servicio = new DashboardService();

        try {
            ResumenDashboard resumen = servicio.obtenerResumen();

            System.out.println("===== DASHBOARD DUOC BIKE REGISTER =====");
            System.out.println("Total de estudiantes: " + resumen.getTotalUsuarios());
            System.out.println("Total de vehiculos: " + resumen.getTotalVehiculos());
            System.out.println("Vehiculos actualmente dentro: " + resumen.getVehiculosDentro());
            System.out.println("Ingresos de hoy: " + resumen.getIngresosHoy());
            System.out.println("Salidas de hoy: " + resumen.getSalidasHoy());
            System.out.println("========================================");
            System.out.println("OK Dashboard consultado correctamente.");

        } catch (SQLException e) {
            System.out.println("ERROR al consultar el Dashboard: " + e.getMessage());
        }
    }
}
