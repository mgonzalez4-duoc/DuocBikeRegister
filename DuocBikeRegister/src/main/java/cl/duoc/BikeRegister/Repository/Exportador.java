package cl.duoc.BikeRegister.Repository;

import cl.duoc.BikeRegister.model.BikeRegisterException;
import cl.duoc.BikeRegister.model.Exportable;

import java.io.File;
import java.util.List;

// Interfaz para los formatos de exportacion.
public interface Exportador {

    // Nombre del formato: CSV o JSON
    String getNombre();

    // Extension del archivo: csv o json
    String getExtension();

    // Escribe los datos en el archivo.
    void exportar(List<? extends Exportable> datos, File archivo)
            throws BikeRegisterException;
}