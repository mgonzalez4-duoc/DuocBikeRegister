package cl.duoc.BikeRegister.Repository;

import cl.duoc.BikeRegister.config.ConexionBD;
import cl.duoc.BikeRegister.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public void registrar (Usuario usuario) throws SQLException{
        String sql = "INSERT INTO usuarios (rut, dv, nombre, apellido, carrera, telefono, correo) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.conectar(); PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setString(1, usuario.getRut());
            ps.setString(2, usuario.getDv());
            ps.setString(3, usuario.getNombre());
            ps.setString(4, usuario.getApellido());
            ps.setString(5, usuario.getCarrera());
            ps.setString(6, usuario.getTelefono());
            ps.setString(7, usuario.getCorreo());

            ps.executeUpdate();

        }
    }

    public Usuario buscarPorRut(String rut) throws SQLException{
        String sql = "SELECT rut, dv, nombre, apellido, carrera, telefono, correo " +
                "FROM usuarios WHERE rut = ?";
        try(Connection conexion = ConexionBD.conectar();
            PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setString(1, rut);

            try(ResultSet resultado = ps.executeQuery()){
                if (resultado.next()){
                    return crearUsuario(resultado);
                }
            }
        }
        return null;
    }

    public List<Usuario> listar(String filtro) throws SQLException{
        List<Usuario> lista = new ArrayList<>();
        if (filtro == null){
            filtro = "";
        }

        String patron = "%" + filtro.trim() + "%";

        String sql = "SELECT rut, dv, nombre, apellido, carrera, telefono, correo " +
                     "FROM usuarios WHERE rut LIKE ? OR nombre LIKE ? OR apellido LIKE ? " +
                     "ORDER BY apellido, nombre";

        try(Connection conexion = ConexionBD.conectar();
            PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);

            try (ResultSet resultado = ps.executeQuery()){
                while (resultado.next()){
                    lista.add(crearUsuario(resultado));
                }
            }
        }
        return lista;
    }

    public boolean actualizar(Usuario usuario) throws SQLException{
        String sql = "UPDATE usuarios SET dv = ?, nombre = ?, apellido = ?, carrera = ?, telefono = ?, correo = ? WHERE rut = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setString(1, usuario.getDv());
            ps.setString(2, usuario.getNombre());
            ps.setString(3, usuario.getApellido());
            ps.setString(4, usuario.getCarrera());
            ps.setString(5, usuario.getTelefono());
            ps.setString(6, usuario.getCorreo());
            ps.setString(7, usuario.getRut());

            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    public boolean eliminar (String rut) throws SQLException{
        String sql = "DELETE FROM usuarios WHERE  rut = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)){

            ps.setString(1, rut);
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    private Usuario crearUsuario(ResultSet resultado) throws SQLException{
        return new Usuario(
                resultado.getString("rut"),
                resultado.getString("dv"),
                resultado.getString("nombre"),
                resultado.getString("apellido"),
                resultado.getString("carrera"),
                resultado.getString("telefono"),
                resultado.getString("correo")
        );
    }
}
