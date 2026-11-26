package cemestre.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Clase encargada de la lectura de los archivos JSON provenientes
 * de las etapas anteriores (salida de Prolog / catálogo de C).
 */
public class Lector {

    private String rutaArchivo;

    public Lector(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    /**
     * Carga el contenido crudo del archivo JSON en memoria como texto.
     *
     * @return El contenido del archivo JSON como String.
     * @throws IOException Si el archivo no existe o no se puede leer.
     */
    public String cargarJson() throws IOException {
        Path path = Paths.get(this.rutaArchivo);
        if (!Files.exists(path)) {
            throw new IOException("No se encontró el archivo JSON en la ruta: " + path.toAbsolutePath());
        }
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void setRutaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }
}
