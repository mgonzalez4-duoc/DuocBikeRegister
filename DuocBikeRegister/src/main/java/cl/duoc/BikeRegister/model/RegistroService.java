package cl.duoc.BikeRegister.model;

import cl.duoc.BikeRegister.Repository.RegistroAccesoDAO;
import cl.duoc.BikeRegister.Repository.UsuarioDAO;
import cl.duoc.BikeRegister.Repository.VehiculoDAO;
import cl.duoc.BikeRegister.config.Configuracion;

import java.sql.SQLException;
import java.util.List;

// Reglas de negocio de estudiantes y vehiculos.

public class RegistroService {

    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private RegistroAccesoDAO accesoDAO = new RegistroAccesoDAO();

    // USUARIOS

    public void registrarUsuario(Usuario usuario) throws SQLException, BikeRegisterException {
        validarUsuario(usuario);

        // El rut no se puede repetir
        if (usuarioDAO.buscarPorRut(usuario.getRut()) != null) {
            throw new ReglaNegocioException("Ya existe un estudiante con RUT " + usuario.getRutFormateado() + ".");
        }
        usuarioDAO.registrar(usuario);
    }

    public Usuario buscarUsuario(String rut) throws SQLException {
        return usuarioDAO.buscarPorRut(rut);
    }

    public List<Usuario> listarUsuarios(String filtro) throws SQLException {
        return usuarioDAO.listar(filtro);
    }

    public void actualizarUsuario(Usuario usuario) throws SQLException, BikeRegisterException {
        validarUsuario(usuario);
        usuarioDAO.actualizar(usuario);
    }

    public void eliminarUsuario(String rut) throws SQLException, BikeRegisterException {
        // No se puede eliminar a alguien que se encuentre "dentro"
        if (accesoDAO.buscarAbiertoPorUsuario(rut) != null) {
            throw new ReglaNegocioException("No se puede eliminar: el estudiante está dentro del establecimiento.");
        }
        usuarioDAO.eliminar(rut);
    }

    // VEHICULOS

    public void registrarVehiculo(Vehiculo vehiculo) throws SQLException, BikeRegisterException {
        validarVehiculo(vehiculo);

        // El dueño tiene que existir
        Usuario dueno = usuarioDAO.buscarPorRut(vehiculo.getRutUsuario());
        if (dueno == null) {
            throw new ReglaNegocioException("No existe un estudiante con RUT " + vehiculo.getRutUsuario() + ".");
        }

        // Implementa maximo de vehiculos por estudiante
        int cantidad = vehiculoDAO.contarPorUsuario(vehiculo.getRutUsuario());
        if (cantidad >= Configuracion.MAX_VEHICULOS_POR_USUARIO) {
            throw new ReglaNegocioException(dueno.getNombreCompleto() + " ya tiene " + cantidad
                    + " vehículos registrados. Debe eliminar uno antes de agregar otro.");
        }

        // El numero de serie no se puede repetir
        if (vehiculoDAO.buscarPorSerie(vehiculo.getNumeroSerie()) != null) {
            throw new ReglaNegocioException("Ya existe un vehículo con el número de serie " + vehiculo.getNumeroSerie() + ".");
        }

        vehiculoDAO.registrar(vehiculo);
    }

    public List<Vehiculo> listarVehiculosDe(String rut) throws SQLException {
        return vehiculoDAO.listarPorUsuario(rut);
    }

    public List<Vehiculo> listarTodosLosVehiculos() throws SQLException {
        return vehiculoDAO.listarTodos();
    }

    public void actualizarVehiculo(Vehiculo vehiculo) throws SQLException, BikeRegisterException {
        validarVehiculo(vehiculo);
        vehiculoDAO.actualizar(vehiculo);
    }

    public void eliminarVehiculo(int id) throws SQLException, BikeRegisterException {
        // No se puede eliminar un vehiculo que esta dentro
        if (accesoDAO.buscarAbiertoPorVehiculo(id) != null) {
            throw new ReglaNegocioException("No se puede eliminar: el vehículo está dentro del establecimiento.");
        }
        vehiculoDAO.eliminar(id);
    }

    // ------------------------------------------------------- VALIDACIONES

    private void validarUsuario(Usuario u) throws DatosInvalidosException {
        // El rut debe ser valido
        if (!RutUtil.esValido(u.getRut(), u.getDv())) {
            throw new DatosInvalidosException("El RUT no es válido: revisa el dígito verificador.");
        }
        if (estaVacio(u.getNombre()) || estaVacio(u.getApellido()) || estaVacio(u.getCarrera())) {
            throw new DatosInvalidosException("Nombre, apellido y carrera son obligatorios.");
        }
    }

    private void validarVehiculo(Vehiculo v) throws DatosInvalidosException {
        if (estaVacio(v.getMarca()) || estaVacio(v.getModelo())
                || estaVacio(v.getColor()) || estaVacio(v.getNumeroSerie())) {
            throw new DatosInvalidosException("Marca, modelo, color y número de serie son obligatorios.");
        }
        if (v instanceof Bicicleta) {
            Bicicleta bici = (Bicicleta) v;
            if (bici.getAro() < 12 || bici.getAro() > 29) {
                throw new DatosInvalidosException("El aro debe estar entre 12 y 29 pulgadas.");
            }
        }
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    // Busca un vehiculo por su numero de serie (vista Control de acceso)
    public Vehiculo buscarVehiculoPorSerie(String numeroSerie) throws SQLException {
        return vehiculoDAO.buscarPorSerie(numeroSerie);
    }

    // Devuelve "Nombre Apellido" del estudiante. Si no lo encuentra, devuelve el rut.
    public String nombreEstudiante(String rut) throws SQLException {
        Usuario usuario = usuarioDAO.buscarPorRut(rut);
        if (usuario == null) {
            return rut;
        }
        return usuario.getNombreCompleto();
    }
}