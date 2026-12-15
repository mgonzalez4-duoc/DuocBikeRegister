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

// Exporta a CSV separado por ";" (asi lo abre bien Excel en español)
public class ExportadorCsv implements Exportador {

    @Override
    public String getNombre() {
        return "CSV";
    }

    @Override
    public String getExtension() {
        return "csv";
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

            // Caracter invisible para que Excel reconozca UTF-8.
            escritor.print('\uFEFF');

            // Primera línea: encabezados.
            escritor.println(unirFila(datos.get(0).encabezados()));

            // Una línea por cada objeto.
            for (Exportable fila : datos) {
                escritor.println(unirFila(fila.valores()));
            }

        } catch (IOException e) {
            throw new BikeRegisterException(
                    "No se pudo escribir el archivo CSV: " + e.getMessage(), e);
        }
    }

    // Junta los valores utilizando ";"
    private String unirFila(String[] valores) {
        String linea = "";

        for (int i = 0; i < valores.length; i++) {
            if (i > 0) {
                linea = linea + ";";
            }
            linea = linea + limpiar(valores[i]);
        }

        return linea;
    }

    // Evita que los caracteres especiales rompan las columnas.
    private String limpiar(String valor) {
        if (valor == null) {
            return "";
        }

        if (valor.contains(";") || valor.contains("\"")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }

        return valor;
    }
}