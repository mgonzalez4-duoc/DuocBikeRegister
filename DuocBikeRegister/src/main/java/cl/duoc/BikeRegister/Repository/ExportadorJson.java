package cl.duoc.BikeRegister.Repository;

import cl.duoc.BikeRegister.model.BikeRegisterException;
import cl.duoc.BikeRegister.model.Exportable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

// Exporta a JSON escrito a mano (sin librerias).
public class ExportadorJson implements Exportador {

    @Override
    public String getNombre() {
        return "JSON";
    }

    @Override
    public String getExtension() {
        return "json";
    }

    @Override
    public void exportar(List<? extends Exportable> datos, File archivo)
            throws BikeRegisterException {

        if (datos == null || datos.isEmpty()) {
            throw new BikeRegisterException("No hay datos para exportar.");
        }

        try (PrintWriter escritor = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream(archivo),
                        StandardCharsets.UTF_8))) {

            escritor.println("[");

            for (int i = 0; i < datos.size(); i++) {
                String[] claves = datos.get(i).encabezados();
                String[] valores = datos.get(i).valores();

                String objeto = "  {";

                for (int j = 0; j < claves.length; j++) {
                    if (j > 0) {
                        objeto = objeto + ", ";
                    }

                    objeto = objeto + texto(claves[j]) + ": " + texto(valores[j]);
                }

                objeto = objeto + "}";

                // Todos los objetos llevan coma, menos el ultimo.
                if (i < datos.size() - 1) {
                    objeto = objeto + ",";
                }

                escritor.println(objeto);
            }

            escritor.println("]");

        } catch (IOException e) {
            throw new BikeRegisterException(
                    "No se pudo escribir el archivo JSON: " + e.getMessage(), e);
        }
    }

    // Pone el texto entre comillas y escapa caracteres especiales.
    private String texto(String valor) {
        if (valor == null) {
            return "null";
        }

        String limpio = valor.replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + limpio + "\"";
    }
}