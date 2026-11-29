package cemestre.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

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
        if (this.rutaArchivo == null || this.rutaArchivo.trim().isEmpty()) {
            throw new IOException("La ruta del archivo JSON no puede estar vacía.");
        }
        Path path = Paths.get(this.rutaArchivo);
        if (!Files.exists(path) || Files.isDirectory(path)) {
            throw new IOException("No se encontró el archivo JSON en la ruta: " + path.toAbsolutePath());
        }
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

    /**
     * Lee el archivo y lo convierte con ParserJson.
     * Las salidas de Prolog y el catálogo de C tienen un objeto como raíz.
     *
     * @return El objeto raíz del JSON como Map (llave -> valor).
     * @throws IOException Si el archivo no existe, no se puede leer o su raíz no es un objeto.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> cargarDatos() throws IOException {
        Object raiz;
        try {
            raiz = new ParserJson(cargarJson()).parsear(); // texto -> Map/List/String/Long/Boolean
        } catch (IllegalArgumentException e) {
            throw new IOException("JSON inválido en " + rutaArchivo + ": " + e.getMessage());
        }
        if (!(raiz instanceof Map)) { // la raíz debe ser { ... }, no [ ... ]
            throw new IOException("Se esperaba un objeto JSON en la raíz de " + rutaArchivo);
        }
        return (Map<String, Object>) raiz;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void setRutaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }
}
