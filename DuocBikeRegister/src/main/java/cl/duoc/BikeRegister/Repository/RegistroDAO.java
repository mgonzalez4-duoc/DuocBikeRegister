package cl.duoc.BikeRegister.Repository;

import cl.duoc.BikeRegister.config.ConexionBD;
import cl.duoc.BikeRegister.model.Usuario;
import cl.duoc.BikeRegister.model.Vehiculo;
import cl.duoc.BikeRegister.model.Bicicleta;
import cl.duoc.BikeRegister.model.Scooter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RegistroDAO {
    public boolean registrarCompleto(Usuario u, Vehiculo v) throws SQLException {
        String sqlU = "INSERT INTO usuarios (rut,dv,nombre,apellido,carrera,telefono,correo) VALUES (?,?,?,?,?,?,?)";
        String sqlV = "INSERT INTO vehiculos (rut_usuario,tipo,marca,modelo,color,numero_serie,aro,es_electrico) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = ConexionBD.conectar()) {
            if (c == null) throw new SQLException("No fue posible conectar con MySQL.");
            c.setAutoCommit(false);
            try (PreparedStatement pu = c.prepareStatement(sqlU); PreparedStatement pv = c.prepareStatement(sqlV)) {
                pu.setString(1,u.getRut()); pu.setString(2,u.getDv()); pu.setString(3,u.getNombre()); pu.setString(4,u.getApellido()); pu.setString(5,u.getCarrera()); pu.setString(6,u.getTelefono()); pu.setString(7,u.getCorreo()); pu.executeUpdate();
                pv.setString(1,u.getRut()); pv.setString(2,v.getTipo()); pv.setString(3,v.getMarca()); pv.setString(4,v.getModelo()); pv.setString(5,v.getColor()); pv.setString(6,v.getNumeroSerie());
                // aro (posicion 7) solo para bicicletas; es_electrico (posicion 8) solo para scooters
                if (v instanceof Bicicleta) {
                    pv.setDouble(7, ((Bicicleta) v).getAro());
                    pv.setNull(8, Types.BOOLEAN);
                } else {
                    pv.setNull(7, Types.DECIMAL);
                    pv.setBoolean(8, ((Scooter) v).isEsElectrico());
                }
                pv.executeUpdate();
                c.commit(); return true;
            } catch (SQLException ex) { c.rollback(); throw ex; }
        }
    }
    public List<String[]> listar(String filtro) throws SQLException {
        List<String[]> filas = new ArrayList<>();
        String sql = "SELECT u.rut,u.dv,u.nombre,u.apellido,u.carrera,u.telefono,u.correo,v.tipo,v.marca,v.modelo,v.color,v.numero_serie FROM usuarios u LEFT JOIN vehiculos v ON v.rut_usuario=u.rut WHERE (?='' OR u.rut LIKE ?) ORDER BY u.apellido,u.nombre";
        try (Connection c=ConexionBD.conectar()) {
            if(c==null) throw new SQLException("No fue posible conectar con MySQL.");
            try (PreparedStatement p=c.prepareStatement(sql)) {
                p.setString(1, filtro); p.setString(2, "%"+filtro+"%");
                try(ResultSet r=p.executeQuery()) { while(r.next()) { String[] a=new String[12]; for(int i=0;i<12;i++) a[i]=r.getString(i+1); filas.add(a); } }
            }
        }
        return filas;
    }
    public boolean actualizar(Usuario u, Vehiculo v) throws SQLException {
        String su="UPDATE usuarios SET dv=?,nombre=?,apellido=?,carrera=?,telefono=?,correo=? WHERE rut=?";
        String sv="UPDATE vehiculos SET tipo=?,marca=?,modelo=?,color=?,numero_serie=? WHERE rut_usuario=?";
        try(Connection c=ConexionBD.conectar()) { if(c==null) throw new SQLException("No fue posible conectar con MySQL."); c.setAutoCommit(false);
            try(PreparedStatement pu=c.prepareStatement(su); PreparedStatement pv=c.prepareStatement(sv)) {
                pu.setString(1,u.getDv());pu.setString(2,u.getNombre());pu.setString(3,u.getApellido());pu.setString(4,u.getCarrera());pu.setString(5,u.getTelefono());pu.setString(6,u.getCorreo());pu.setString(7,u.getRut());pu.executeUpdate();
                pv.setString(1,v.getTipo());pv.setString(2,v.getMarca());pv.setString(3,v.getModelo());pv.setString(4,v.getColor());pv.setString(5,v.getNumeroSerie());pv.setString(6,u.getRut());pv.executeUpdate(); c.commit(); return true;
            } catch(SQLException e){c.rollback();throw e;}
        }
    }
    public boolean eliminar(String rut) throws SQLException {
        try(Connection c=ConexionBD.conectar()) { if(c==null) throw new SQLException("No fue posible conectar con MySQL."); c.setAutoCommit(false);
            try(PreparedStatement pv=c.prepareStatement("DELETE FROM vehiculos WHERE rut_usuario=?"); PreparedStatement pu=c.prepareStatement("DELETE FROM usuarios WHERE rut=?")) {
                pv.setString(1,rut);pv.executeUpdate();pu.setString(1,rut);int n=pu.executeUpdate();c.commit();return n>0;
            } catch(SQLException e){c.rollback();throw e;}
        }
    }
}
