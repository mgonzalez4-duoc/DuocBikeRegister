package cl.duoc.BikeRegister.model;

import cl.duoc.BikeRegister.Repository.RegistroAccesoDAO;
import cl.duoc.BikeRegister.Repository.VehiculoDAO;
import cl.duoc.BikeRegister.config.Configuracion;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

// Reglas de negocio de los ingresos y salidas
public class AccesoService {

    private VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private RegistroAccesoDAO accesoDAO = new RegistroAccesoDAO();

    public RegistroAcceso registrarIngreso(int idVehiculo) throws SQLException, BikeRegisterException {

        Vehiculo vehiculo = vehiculoDAO.buscarPorId(idVehiculo);
        if (vehiculo == null) {
            throw new ReglaNegocioException("No existe el vehículo seleccionado.");
        }

        // El vehiculo no puede entrar dos veces
        if (accesoDAO.buscarAbiertoPorVehiculo(idVehiculo) != null) {
            throw new ReglaNegocioException("Este vehículo ya está dentro. Primero registra su salida.");
        }

        // El estudiante no puede entrar de nuevo con otro de sus vehiculos
        RegistroAcceso abierto = accesoDAO.buscarAbiertoPorUsuario(vehiculo.getRutUsuario());
        if (abierto != null) {
            throw new ReglaNegocioException("El estudiante ya está dentro con: "
                    + abierto.getVehiculo().describir() + ". Primero registra su salida.");
        }

        // Deben haber estacionamientos libres
        if (accesoDAO.contarAbiertos() >= Configuracion.CAPACIDAD_ESTACIONAMIENTOS) {
            throw new ReglaNegocioException("No hay estacionamientos disponibles.");
        }

        RegistroAcceso registro = new RegistroAcceso(vehiculo, LocalDateTime.now());
        accesoDAO.registrarIngreso(registro);
        return registro;
    }

    public RegistroAcceso registrarSalida(int idVehiculo) throws SQLException, BikeRegisterException {

        // Solo puede salir un vehiculo que esta dentro
        RegistroAcceso registro = accesoDAO.buscarAbiertoPorVehiculo(idVehiculo);
        if (registro == null) {
            throw new ReglaNegocioException("Este vehículo no tiene un ingreso registrado, no puede salir.");
        }

        // Se completa la fecha de salida de la visita abierta
        registro.setFechaSalida(LocalDateTime.now());
        accesoDAO.registrarSalida(registro.getId(), registro.getFechaSalida());
        return registro;
    }

    public List<RegistroAcceso> listarDentro() throws SQLException {
        return accesoDAO.listarAbiertos();
    }

    public List<RegistroAcceso> listarHistorial() throws SQLException {
        return accesoDAO.listarTodos();
    }

    public int estacionamientosDisponibles() throws SQLException {
        return Configuracion.CAPACIDAD_ESTACIONAMIENTOS - accesoDAO.contarAbiertos();
    }

    // true si el vehiculo tiene una visita abierta (esta dentro del recinto)
    public boolean estaDentro(int idVehiculo) throws SQLException {
        return accesoDAO.buscarAbiertoPorVehiculo(idVehiculo) != null;
    }
}