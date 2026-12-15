package cl.duoc.BikeRegister;

import cl.duoc.BikeRegister.model.BikeRegisterException;
import cl.duoc.BikeRegister.Repository.Exportador;
import cl.duoc.BikeRegister.Repository.ExportadorCsv;
import cl.duoc.BikeRegister.Repository.ExportadorJson;
import cl.duoc.BikeRegister.model.Bicicleta;
import cl.duoc.BikeRegister.model.Scooter;
import cl.duoc.BikeRegister.model.Usuario;
import cl.duoc.BikeRegister.model.Vehiculo;

import java.io.File;
import java.util.ArrayList;

// Exporta datos de prueba a CSV y JSON (no necesita la base de datos).
// Los archivos quedan en la carpeta del proyecto.
public class PruebaExportacion {

    public static void main(String[] args) {

        ArrayList<Usuario> usuarios = new ArrayList<>();
        usuarios.add(new Usuario("12345678", "5", "Ana", "Pérez; Soto", "Informática", "912345678", "ana@duocuc.cl"));
        usuarios.add(new Usuario("11111111", "1", "José \"Pepe\"", "Muñoz", "Diseño", null, null));

        ArrayList<Vehiculo> vehiculos = new ArrayList<>();
        vehiculos.add(new Bicicleta("12345678", "Trek", "Marlin 5", "Negro", "TRK-001", 27.5));
        vehiculos.add(new Scooter("11111111", "Xiaomi", "Mi 4", "Gris", "XMI-002", false));

        // Polimorfismo: el mismo codigo sirve para los dos formatos
        Exportador[] formatos = {new ExportadorCsv(), new ExportadorJson()};

        for (Exportador formato : formatos) {
            try {
                File archivoUsuarios = new File("usuarios." + formato.getExtension());
                File archivoVehiculos = new File("vehiculos." + formato.getExtension());

                formato.exportar(usuarios, archivoUsuarios);
                formato.exportar(vehiculos, archivoVehiculos);

                System.out.println(formato.getNombre() + " creado en: " + archivoUsuarios.getAbsolutePath());

            } catch (BikeRegisterException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}