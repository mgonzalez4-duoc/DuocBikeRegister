package cl.duoc.BikeRegister.config;


import java.sql.Connection;
import java.sql.SQLException;

public class pruebaConexion {

    public static void main(String[] args) {


        try (Connection conexion = ConexionBD.conectar()){
            System.out.println("DuocBikeRegister conectado exitosamente");
        } catch (SQLException e) {
            System.out.println("No se pudo conectar: " + e.getMessage());
        }

    }
}