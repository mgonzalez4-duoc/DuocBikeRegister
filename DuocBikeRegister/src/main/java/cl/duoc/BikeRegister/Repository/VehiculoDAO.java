package cl.duoc.BikeRegister.Repository;

import cl.duoc.BikeRegister.config.ConexionBD;
import cl.duoc.BikeRegister.model.Vehiculo;
import cl.duoc.BikeRegister.model.Bicicleta;
import cl.duoc.BikeRegister.model.Scooter;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;


public class VehiculoDAO {

    public void registrar(Vehiculo vehiculo) throws SQLException {

        String sql = "INSERT INTO vehiculos " +
                     "(rut_usuario, tipo, marca, modelo, color, numero_serie, aro, es_electrico) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, vehiculo.getRutUsuario());
            ps.setString(2, vehiculo.getTipo());
            ps.setString(3, vehiculo.getMarca());
            ps.setString(4, vehiculo.getModelo());
            ps.setString(5, vehiculo.getColor());
            ps.setString(6, vehiculo.getNumeroSerie());
            ponerDatosPropios(ps, vehiculo, 7);

            ps.executeUpdate();

            try(ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    if (claves.next()) {
                        vehiculo.setId(claves.getInt(1));
                    }
                }
            }

        }
    }

    public Vehiculo buscarPorId(int id) throws SQLException {
        String sql ="SELECT id, rut_usuario, tipo, marca, modelo, color, numero_serie, aro, es_electrico " +
                    "FROM vehiculos WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearVehiculo(rs);
                }
            }
        }
        return null;
    }

    public Vehiculo buscarPorSerie(String numeroSerie) throws SQLException {
        String sql = "SELECT id, rut_usuario, tipo, marca, modelo, color, numero_serie, aro, es_electrico " +
                     "FROM vehiculos WHERE numero_serie = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, numeroSerie);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearVehiculo(rs);
                }
            }
        }
        return null;
    }

    public List<Vehiculo> listarPorUsuario(String rutUsuario) throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT id, rut_usuario, tipo, marca, modelo, color, numero_serie, aro, es_electrico " +
                     "FROM vehiculos WHERE rut_usuario = ? ORDER BY id";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, rutUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(crearVehiculo(rs));
                }
            }
        }
        return lista;
    }

    public List<Vehiculo> listarTodos() throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT id, rut_usuario, tipo, marca, modelo, color, numero_serie, aro, es_electrico " +
                     "FROM vehiculos ORDER BY rut_usuario, id";

        try (Connection conexion = ConexionBD.conectar();
        PreparedStatement ps = conexion.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()){
            while(rs.next()){
                lista.add(crearVehiculo(rs));
            }
        }
        return lista;
    }

    public int contarPorUsuario(String rutUsuario) throws SQLException {
        String sql = "SELECT COUNT(id) FROM vehiculos WHERE rut_usuario = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, rutUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean actualizar(Vehiculo vehiculo) throws SQLException {
        String sql = "UPDATE vehiculos SET marca = ?, modelo = ?, color = ?, numero_serie = ?, aro = ?, es_electrico = ? " +
                     "WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
        PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, vehiculo.getMarca());
            ps.setString(2, vehiculo.getModelo());
            ps.setString(3, vehiculo.getColor());
            ps.setString(4, vehiculo.getNumeroSerie());
            ponerDatosPropios(ps, vehiculo, 5);
            ps.setInt(7, vehiculo.getId());

            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM vehiculos WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    private void ponerDatosPropios(PreparedStatement ps, Vehiculo vehiculo, int fila) throws SQLException {
        if (vehiculo instanceof Bicicleta) {
            Bicicleta bici = (Bicicleta) vehiculo;
            ps.setDouble(fila, bici.getAro());
            ps.setNull(fila + 1, Types.BOOLEAN);
        } else{
            Scooter scooter = (Scooter) vehiculo;
            ps.setNull(fila + 1, Types.DECIMAL);
            ps.setBoolean(fila + 1, scooter.isEsElectrico());
        }
    }

    private Vehiculo crearVehiculo(ResultSet rs) throws SQLException {
        Vehiculo vehiculo;
        String tipo = rs.getString("tipo");

        if (tipo.equals("Bicicleta")) {
            Bicicleta bici = new Bicicleta();
            bici.setAro(rs.getDouble("aro"));
            vehiculo = bici;
        } else{
            Scooter scooter = new Scooter();
            scooter.setEsElectrico(rs.getBoolean("es_electrico"));
            vehiculo = scooter;
        }

        vehiculo.setId(rs.getInt("id"));
        vehiculo.setRutUsuario(rs.getString("rut_usuario"));
        vehiculo.setMarca(rs.getString("marca"));
        vehiculo.setModelo(rs.getString("modelo"));
        vehiculo.setColor(rs.getString("color"));
        vehiculo.setNumeroSerie(rs.getString("numero_serie"));
        return vehiculo;
    }
}
