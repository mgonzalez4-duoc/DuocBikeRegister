package cl.duoc.BikeRegister.util;

import cl.duoc.BikeRegister.config.ConexionBD;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class RespaldoBD {

    private static final String RUTA_MYSQLDUMP =
            "C:\\Program Files\\MySQL\\MySQL Server 26.10\\bin\\mysqldump.exe";

    private static final String BASE_DATOS = "duoc_bike_register";

    public static void generarRespaldo(Path destino)
            throws IOException, InterruptedException {

        if (!Files.exists(Path.of(RUTA_MYSQLDUMP))) {
            throw new IOException("No se encontró mysqldump.exe.");
        }

        ProcessBuilder proceso = new ProcessBuilder(
                RUTA_MYSQLDUMP,
                "--user=" + ConexionBD.obtenerUsuario(),
                "--host=localhost",
                "--port=3306",
                "--databases",
                BASE_DATOS,
                "--result-file=" + destino.toAbsolutePath()
        );

        // Utilizar la contraseña configurada en ConexionBD.
        proceso.environment().put(
                "MYSQL_PWD",
                ConexionBD.obtenerPassword()
        );

        proceso.redirectErrorStream(true);

        Process ejecutar = proceso.start();

        String resultado = new String(
                ejecutar.getInputStream().readAllBytes()
        );

        int codigo = ejecutar.waitFor();

        if (codigo != 0) {
            throw new IOException(
                    "Error al generar el respaldo: " + resultado
            );
        }

        if (!Files.exists(destino) || Files.size(destino) == 0) {
            throw new IOException("El archivo de respaldo está vacío.");
        }
    }
}