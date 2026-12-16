package cl.duoc.BikeRegister.model;

import cl.duoc.BikeRegister.Repository.RegistroAccesoDAO;
import cl.duoc.BikeRegister.config.Configuracion;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Arma el resumen que muestra la vista Inicio
public class DashboardService {

    // Una visita abierta con mas de estas horas se muestra como "permanencia larga"
    public static final int HORAS_PERMANENCIA_LARGA = 12;

    private RegistroAccesoDAO accesoDAO = new RegistroAccesoDAO();

    public ResumenDashboard obtenerResumen() throws SQLException {

        // hoy a las 00:00
        LocalDateTime inicioDelDia = LocalDate.now().atStartOfDay();

        int bicicletas = accesoDAO.contarAbiertosPorTipo("Bicicleta");
        int scooters = accesoDAO.contarAbiertosPorTipo("Scooter");
        int ingresos = accesoDAO.contarIngresosDesde(inicioDelDia);
        int salidas = accesoDAO.contarSalidasDesde(inicioDelDia);
        List<RegistroAcceso> ultimos = accesoDAO.listarRecientes(6);

        // Permanencias largas: se recorren las visitas abiertas y se guardan las que pasan el limite
        List<RegistroAcceso> largas = new ArrayList<>();
        for (RegistroAcceso registro : accesoDAO.listarAbiertos()) {
            if (registro.getDuracion().toHours() >= HORAS_PERMANENCIA_LARGA) {
                largas.add(registro);
            }
        }

        return new ResumenDashboard(bicicletas, scooters, Configuracion.CAPACIDAD_ESTACIONAMIENTOS,
                ingresos, salidas, ultimos, largas);
    }
}
