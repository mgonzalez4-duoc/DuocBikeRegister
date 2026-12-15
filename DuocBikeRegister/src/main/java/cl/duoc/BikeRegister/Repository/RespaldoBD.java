package cl.duoc.BikeRegister.Repository;

import cl.duoc.BikeRegister.config.ConexionBD;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Genera una copia completa de la base de datos en un archivo .sql
// usando el programa mysqldump, que viene con MySQL (idea de Estefano).
public class RespaldoBD {

    // Ruta de mysqldump en XAMPP. Con MySQL Server seria, por ejemplo:
    // "C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysqldump.exe"
    private static final String RUTA_MYSQLDUMP = "C:\\xampp\\mysql\\bin\\mysqldump.exe";

    private static final String BASE_DATOS = "duoc_bike_register";
    private static final String PUERTO = "3307";

    public static void generarRespaldo(Path destino) throws IOException, InterruptedException {

        if (!Files.exists(Path.of(RUTA_MYSQLDUMP))) {
            throw new IOException("No se encontró mysqldump en " + RUTA_MYSQLDUMP);
        }

        // Es como escribir en la consola:
        // mysqldump --user=root --host=127.0.0.1 --port=3307 --databases duoc_bike_register --result-file=...
        ProcessBuilder proceso = new ProcessBuilder(
                RUTA_MYSQLDUMP,
                "--user=" + ConexionBD.obtenerUsuario(),
                "--host=127.0.0.1",
                "--port=" + PUERTO,
                "--databases", BASE_DATOS,
                "--result-file=" + destino.toAbsolutePath()
        );
        proceso.environment().put("MYSQL_PWD", ConexionBD.obtenerPassword());
        proceso.redirectErrorStream(true);

        Process ejecucion = proceso.start();
        String salida = new String(ejecucion.getInputStream().readAllBytes());
        int codigo = ejecucion.waitFor();

        if (codigo != 0) {
            throw new IOException("mysqldump terminó con error: " + salida);
        }
        if (!Files.exists(destino) || Files.size(destino) == 0) {
            throw new IOException("El archivo de respaldo quedó vacío.");
        }
    }
}
