package cl.duoc.BikeRegister;

import cl.duoc.BikeRegister.model.BikeRegisterException;
import cl.duoc.BikeRegister.model.Bicicleta;
import cl.duoc.BikeRegister.model.Scooter;
import cl.duoc.BikeRegister.model.Usuario;
import cl.duoc.BikeRegister.model.AccesoService;
import cl.duoc.BikeRegister.model.RegistroService;

import java.sql.SQLException;

// Prueba las reglas de negocio. Los casos marcados "debe fallar" tienen que mostrar RECHAZADO.
public class PruebaServicios {

    public static void main(String[] args) {

        RegistroService registro = new RegistroService();
        AccesoService acceso = new AccesoService();

        try {
            // limpieza por si ya se ejecuto antes
            registro.eliminarUsuario("44444444");
        } catch (Exception e) {
            // si no existia no pasa nada
        }

        Usuario luis = new Usuario("44444444", "4", "Luis", "Rojas", "Informática", null, null);
        Bicicleta bici = new Bicicleta("44444444", "Trek", "Marlin", "Negro", "SRV-B1", 29);
        Scooter scooter = new Scooter("44444444", "Xiaomi", "Mi 4", "Gris", "SRV-S1", true);

        try {
            registro.registrarUsuario(luis);
            System.out.println("OK        registrar estudiante");
            registro.registrarVehiculo(bici);
            registro.registrarVehiculo(scooter);
            System.out.println("OK        registrar 2 vehiculos");
        } catch (SQLException | BikeRegisterException e) {
            System.out.println("ERROR     " + e.getMessage());
            return;
        }

        try {
            registro.registrarUsuario(luis);
            System.out.println("ERROR     se registro un RUT repetido");
        } catch (SQLException | BikeRegisterException e) {
            System.out.println("RECHAZADO RN-02 RUT repetido -> " + e.getMessage());
        }

        try {
            registro.registrarUsuario(new Usuario("12345678", "9", "X", "Y", "Z", null, null));
            System.out.println("ERROR     se registro un RUT invalido");
        } catch (SQLException | BikeRegisterException e) {
            System.out.println("RECHAZADO RN-01 RUT invalido -> " + e.getMessage());
        }

        try {
            registro.registrarVehiculo(new Bicicleta("44444444", "Oxford", "X", "Rojo", "SRV-B2", 26));
            System.out.println("ERROR     se registro un tercer vehiculo");
        } catch (SQLException | BikeRegisterException e) {
            System.out.println("RECHAZADO RN-03 tercer vehiculo -> " + e.getMessage());
        }

        try {
            acceso.registrarIngreso(bici.getId());
            System.out.println("OK        ingreso con la bicicleta");
        } catch (SQLException | BikeRegisterException e) {
            System.out.println("ERROR     " + e.getMessage());
        }

        try {
            acceso.registrarIngreso(bici.getId());
            System.out.println("ERROR     la bicicleta entro dos veces");
        } catch (SQLException | BikeRegisterException e) {
            System.out.println("RECHAZADO RN-05 entrar dos veces -> " + e.getMessage());
        }

        try {
            acceso.registrarIngreso(scooter.getId());
            System.out.println("ERROR     entro con el scooter estando dentro");
        } catch (SQLException | BikeRegisterException e) {
            System.out.println("RECHAZADO RN-08 otro vehiculo estando dentro -> " + e.getMessage());
        }

        try {
            acceso.registrarSalida(scooter.getId());
            System.out.println("ERROR     salio el scooter sin haber entrado");
        } catch (SQLException | BikeRegisterException e) {
            System.out.println("RECHAZADO RN-06 salir sin entrar -> " + e.getMessage());
        }

        try {
            registro.eliminarVehiculo(bici.getId());
            System.out.println("ERROR     se elimino un vehiculo que esta dentro");
        } catch (SQLException | BikeRegisterException e) {
            System.out.println("RECHAZADO RN-10 eliminar estando dentro -> " + e.getMessage());
        }

        try {
            acceso.registrarSalida(bici.getId());
            System.out.println("OK        salida de la bicicleta");
            acceso.registrarIngreso(scooter.getId());
            System.out.println("OK        ahora si entra con el scooter");
            acceso.registrarSalida(scooter.getId());
            System.out.println("OK        salida del scooter");
            System.out.println("Estacionamientos disponibles: " + acceso.estacionamientosDisponibles());
        } catch (SQLException | BikeRegisterException e) {
            System.out.println("ERROR     " + e.getMessage());
        }
    }


}