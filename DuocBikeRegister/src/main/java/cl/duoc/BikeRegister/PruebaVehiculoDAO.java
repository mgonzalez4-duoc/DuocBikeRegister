package cl.duoc.BikeRegister;

import cl.duoc.BikeRegister.Repository.VehiculoDAO;
import cl.duoc.BikeRegister.model.Bicicleta;

// Crea un vehículo de prueba, útil para probar conexión y escritura en BB.DD.

public class PruebaVehiculoDAO {

    public static void main(String[] args) {

        Bicicleta bicicleta = new Bicicleta();

        bicicleta.setRutUsuario("12345678");
        bicicleta.setMarca("Trek");
        bicicleta.setModelo("Marlin 5");
        bicicleta.setColor("Negro");
        bicicleta.setNumeroSerie("BIKE-001");

        VehiculoDAO dao = new VehiculoDAO();

        try {
            dao.registrar(bicicleta);
            System.out.println("Vehículo registrado correctamente");

        } catch (Exception e) {
            System.out.println("No se pudo registrar el vehículo");
            e.printStackTrace();
        }
    }
}