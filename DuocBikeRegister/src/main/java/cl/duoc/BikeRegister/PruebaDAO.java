package cl.duoc.BikeRegister;

import cl.duoc.BikeRegister.Repository.RegistroAccesoDAO;
import cl.duoc.BikeRegister.Repository.UsuarioDAO;
import cl.duoc.BikeRegister.Repository.VehiculoDAO;
import cl.duoc.BikeRegister.model.Bicicleta;
import cl.duoc.BikeRegister.model.RegistroAcceso;
import cl.duoc.BikeRegister.model.Scooter;
import cl.duoc.BikeRegister.model.Usuario;
import cl.duoc.BikeRegister.model.Vehiculo;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

// Prueba el CRUD de los 3 DAO contra MySQL. Necesita XAMPP encendido.
// Se puede ejecutar varias veces: al inicio borra al usuario de prueba.
public class PruebaDAO {

    public static void main(String[] args) {

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        VehiculoDAO vehiculoDAO = new VehiculoDAO();
        RegistroAccesoDAO accesoDAO = new RegistroAccesoDAO();

        try {
            // limpieza (si ya existia, se borra junto con sus vehiculos)
            usuarioDAO.eliminar("33333333");

            System.out.println("1. Registrar usuario");
            Usuario pedro = new Usuario("33333333", "3", "Pedro", "Soto", "Informática", null, "pedro@duocuc.cl");
            usuarioDAO.registrar(pedro);
            System.out.println("   Buscado: " + usuarioDAO.buscarPorRut("33333333"));

            System.out.println("2. Registrar una bicicleta y un scooter");
            Bicicleta bici = new Bicicleta("33333333", "Trek", "Marlin 5", "Negro", "PRUEBA-B1", 27.5);
            Scooter scooter = new Scooter("33333333", "Xiaomi", "Mi 4", "Gris", "PRUEBA-S1", true);
            vehiculoDAO.registrar(bici);
            vehiculoDAO.registrar(scooter);
            System.out.println("   Ids generados: " + bici.getId() + " y " + scooter.getId());

            System.out.println("3. Listar vehiculos del usuario");
            List<Vehiculo> vehiculos = vehiculoDAO.listarPorUsuario("33333333");
            for (Vehiculo v : vehiculos) {
                System.out.println("   " + v.describir());
            }
            System.out.println("   Cantidad: " + vehiculoDAO.contarPorUsuario("33333333"));

            System.out.println("4. Actualizar el color de la bicicleta");
            bici.setColor("Azul");
            vehiculoDAO.actualizar(bici);
            System.out.println("   " + vehiculoDAO.buscarPorId(bici.getId()).describir());

            System.out.println("5. Registrar ingreso y salida");
            RegistroAcceso visita = new RegistroAcceso(bici, LocalDateTime.now());
            accesoDAO.registrarIngreso(visita);
            System.out.println("   Visita abierta del usuario: " + (accesoDAO.buscarAbiertoPorUsuario("33333333") != null));
            accesoDAO.registrarSalida(visita.getId(), LocalDateTime.now());
            System.out.println("   Despues de la salida: " + (accesoDAO.buscarAbiertoPorUsuario("33333333") != null));

            System.out.println("6. Eliminar usuario (se borran sus vehiculos y visitas)");
            usuarioDAO.eliminar("33333333");
            System.out.println("   Vehiculos que quedan: " + vehiculoDAO.contarPorUsuario("33333333"));

        } catch (SQLException e) {
            System.out.println("ERROR de base de datos: " + e.getMessage());
        }
    }
}