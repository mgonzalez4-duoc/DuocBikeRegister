package cl.duoc.BikeRegister;

import cl.duoc.BikeRegister.Repository.UsuarioDAO;
import cl.duoc.BikeRegister.model.Usuario;

// Crea un usuario de prueba, útil para probar conexion y escritura en BB.DD


public class PruebaUsuarioDAO {

    public static void main(String[] args) {

        Usuario usuario = new Usuario(
                "12345678",
                "5",
                "Juan",
                "Perez",
                "Ingenieria Informatica",
                "912345678",
                "juan@gmail.com"
        );

        UsuarioDAO dao = new UsuarioDAO();

        try {
            dao.registrar(usuario);
            System.out.println("Usuario registrado correctamente");
        } catch (Exception e) {
            System.out.println("No se pudo registrar el usuario");
            e.printStackTrace();
        }
    }
}
