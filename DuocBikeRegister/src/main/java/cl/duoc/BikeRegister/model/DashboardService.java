package cl.duoc.BikeRegister.model;

import cl.duoc.BikeRegister.config.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardService {

    public ResumenDashboard obtenerResumen() throws SQLException {

        String sqlUsuarios =
                "SELECT COUNT(DISTINCT u.rut) " +
                "FROM usuarios u LEFT JOIN vehiculos v ON u.rut = v.rut_usuario";

        String sqlVehiculos =
                "SELECT COUNT(v.id) " +
                "FROM usuarios u JOIN vehiculos v ON u.rut = v.rut_usuario";

        String sqlDentro =
                "SELECT COUNT(DISTINCT r.vehiculo_id) " +
                "FROM registros_acceso r " +
                "JOIN vehiculos v ON r.vehiculo_id = v.id " +
                "WHERE r.fecha_salida IS NULL";

        String sqlIngresos =
                "SELECT COUNT(r.id) " +
                "FROM registros_acceso r " +
                "JOIN vehiculos v ON r.vehiculo_id = v.id " +
                "WHERE DATE(r.fecha_ingreso) = CURDATE()";

        String sqlSalidas =
                "SELECT COUNT(r.id) " +
                "FROM registros_acceso r " +
                "JOIN vehiculos v ON r.vehiculo_id = v.id " +
                "WHERE r.fecha_salida IS NOT NULL " +
                "AND DATE(r.fecha_salida) = CURDATE()";

        try (Connection conexion = ConexionBD.conectar()) {

            int usuarios = contar(conexion, sqlUsuarios);
            int vehiculos = contar(conexion, sqlVehiculos);
            int dentro = contar(conexion, sqlDentro);
            int ingresos = contar(conexion, sqlIngresos);
            int salidas = contar(conexion, sqlSalidas);

            return new ResumenDashboard(
                    usuarios, vehiculos, dentro, ingresos, salidas
            );
        }
    }

    private int contar(Connection conexion, String sql) throws SQLException {

        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
}
