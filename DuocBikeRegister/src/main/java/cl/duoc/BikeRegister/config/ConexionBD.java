package cl.duoc.BikeRegister.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3307/duoc_bike_register";

    private static final String USER = "root";

    private static final String PASSWORD = "";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String obtenerUsuario() {
        return USER;
    }

    public static String obtenerPassword() {
        return PASSWORD;
    }
}
