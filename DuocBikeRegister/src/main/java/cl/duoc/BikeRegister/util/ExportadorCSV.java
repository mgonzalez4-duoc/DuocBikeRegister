package cl.duoc.BikeRegister.util;

import cl.duoc.BikeRegister.config.ConexionBD;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class ExportadorCSV {

    public static void exportarTabla(String tabla, Path destino)
            throws SQLException, IOException {

        String[] tablasPermitidas = {
                "usuarios",
                "vehiculos",
                "registros_acceso"
        };

        boolean permitida = false;

        for (String nombre : tablasPermitidas) {
            if (nombre.equals(tabla)) {
                permitida = true;
                break;
            }
        }

        if (!permitida) {
            throw new IllegalArgumentException("Tabla no permitida.");
        }

        String sql = "SELECT * FROM " + tabla;

        try (Connection conexion = ConexionBD.conectar()) {

            if (conexion == null) {
                throw new SQLException("No fue posible conectar con MySQL.");
            }

            try (Statement sentencia = conexion.createStatement();
                 ResultSet resultado = sentencia.executeQuery(sql);
                 BufferedWriter escritor = Files.newBufferedWriter(
                         destino, StandardCharsets.UTF_8)) {

                ResultSetMetaData meta = resultado.getMetaData();

                int columnas = meta.getColumnCount();

                // Encabezados
                for (int i = 1; i <= columnas; i++) {
                    if (i > 1) escritor.write(";");

                    escritor.write(escapar(meta.getColumnName(i)));
                }

                escritor.newLine();

                // Datos
                while (resultado.next()) {

                    for (int i = 1; i <= columnas; i++) {
                        if (i > 1) escritor.write(";");

                        escritor.write(escapar(resultado.getString(i)));
                    }

                    escritor.newLine();
                }
            }
        }
    }

    private static String escapar(String valor) {

        if (valor == null) {
            return "";
        }

        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}