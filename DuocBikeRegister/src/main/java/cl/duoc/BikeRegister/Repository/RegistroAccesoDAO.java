package cl.duoc.BikeRegister.Repository;

import cl.duoc.BikeRegister.config.ConexionBD;
import cl.duoc.BikeRegister.model.RegistroAcceso;
import cl.duoc.BikeRegister.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RegistroAccesoDAO {

    private VehiculoDAO vehiculoDAO = new VehiculoDAO();

    public void registrarIngreso(RegistroAcceso registro) throws SQLException{
        String sql = "INSERT INTO registros_acceso (vehiculo_id, fecha_ingreso) VALUES (?, ?)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, registro.getVehiculo().getId());
            ps.setTimestamp(2, Timestamp.valueOf(registro.getFechaIngreso()));
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()){
                if (claves.next()) {
                    registro.setId(claves.getInt(1));
                }
            }
        }
    }

    public boolean registrarSalida (int idRegistro, LocalDateTime fechaSalida) throws SQLException{
        String sql = "UPDATE registros_acceso SET fecha_salida = ? WHERE id = ?";

        try(Connection conexion = ConexionBD.conectar();
            PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setTimestamp(1, Timestamp.valueOf(fechaSalida));
            ps.setInt(2, idRegistro);
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    public RegistroAcceso buscarAbiertoPorVehiculo(int idVehiculo) throws SQLException{
        String sql = "SELECT id, vehiculo_id, fecha_ingreso, fecha_salida " +
                "FROM registros_acceso WHERE vehiculo_id = ? AND fecha_salida IS NULL";

        try(Connection conexion = ConexionBD.conectar();
            PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setInt(1, idVehiculo);

            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return crearRegistro(rs);
                }
            }
        } return null;
    }

    public RegistroAcceso buscarAbiertoPorUsuario(String rutUsuario) throws SQLException{
        String sql = "SELECT r.id, r.vehiculo_id, r.fecha_ingreso, r.fecha_salida " +
                "FROM registros_acceso r JOIN vehiculos v ON v.id = r.vehiculo_id " +
                "WHERE v.rut_usuario = ? AND r.fecha_salida IS NULL";
        try(Connection conexion = ConexionBD.conectar();
            PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setString(1, rutUsuario);

            try(ResultSet rs = ps.executeQuery()){
                if (rs.next()){
                    return crearRegistro(rs);
                }
            }
        } return null;
    }

    public List<RegistroAcceso> listarAbiertos() throws SQLException {
        return listarConSql("SELECT id, vehiculo_id, fecha_ingreso, fecha_salida " +
                "FROM registros_acceso WHERE fecha_salida IS NULL ORDER BY fecha_ingreso");
    }

    public List<RegistroAcceso> listarTodos() throws SQLException {
        return listarConSql("SELECT id, vehiculo_id, fecha_ingreso, fecha_salida " +
                "FROM registros_acceso ORDER BY fecha_ingreso DESC");
    }

    public int contarAbiertos() throws SQLException {

        String sql = "SELECT COUNT(id) FROM registros_acceso WHERE fecha_salida IS NULL";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    private List<RegistroAcceso> listarConSql(String sql) throws SQLException {

        List<RegistroAcceso> lista = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                lista.add(crearRegistro(resultado));
            }
        }
        return lista;
    }


    private RegistroAcceso crearRegistro(ResultSet rs) throws SQLException {
        RegistroAcceso registro = new RegistroAcceso();
        registro.setId(rs.getInt("id"));

        Vehiculo vehiculo = vehiculoDAO.buscarPorId(rs.getInt("vehiculo_id"));
        registro.setVehiculo(vehiculo);

        registro.setFechaIngreso(rs.getTimestamp("fecha_ingreso").toLocalDateTime());

        Timestamp salida = rs.getTimestamp("fecha_salida");
        if (salida != null) {
            registro.setFechaSalida(salida.toLocalDateTime());
        }
        return registro;
    }

    // ===== Etapa 8: consultas para el Inicio (dashboard) =====

    // Cuantos vehiculos de un tipo estan dentro ahora ("Bicicleta" o "Scooter")
    public int contarAbiertosPorTipo(String tipo) throws SQLException {

        String sql = "SELECT COUNT(r.id) FROM registros_acceso r " +
                "JOIN vehiculos v ON v.id = r.vehiculo_id " +
                "WHERE r.fecha_salida IS NULL AND v.tipo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, tipo);

            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        }
    }

    // Cuantos ingresos hubo desde una fecha y hora (por ejemplo, hoy a las 00:00)
    public int contarIngresosDesde(LocalDateTime desde) throws SQLException {
        return contarDesde("SELECT COUNT(id) FROM registros_acceso WHERE fecha_ingreso >= ?", desde);
    }

    // Cuantas salidas hubo desde una fecha y hora
    public int contarSalidasDesde(LocalDateTime desde) throws SQLException {
        return contarDesde("SELECT COUNT(id) FROM registros_acceso WHERE fecha_salida >= ?", desde);
    }

    // Las ultimas visitas que tuvieron movimiento (ingreso o salida), la mas nueva primero
    public List<RegistroAcceso> listarRecientes(int cantidad) throws SQLException {

        List<RegistroAcceso> lista = new ArrayList<>();
        // Si la visita ya salio, su ultimo movimiento es la salida; si no, el ingreso
        String sql = "SELECT id, vehiculo_id, fecha_ingreso, fecha_salida " +
                "FROM registros_acceso " +
                "ORDER BY COALESCE(fecha_salida, fecha_ingreso) DESC LIMIT ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, cantidad);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(crearRegistro(resultado));
                }
            }
        }
        return lista;
    }

    // Ejecuta un COUNT que recibe una fecha como parametro
    private int contarDesde(String sql, LocalDateTime desde) throws SQLException {

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setTimestamp(1, Timestamp.valueOf(desde));

            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        }
    }
}
