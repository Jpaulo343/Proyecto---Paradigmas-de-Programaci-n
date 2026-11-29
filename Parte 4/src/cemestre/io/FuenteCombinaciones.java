package cemestre.io;

import cemestre.modelo.Combinacion;
import java.io.IOException;
import java.util.List;

// Define el método que usa la interfaz gráfica para pedir la lista de combinaciones
// se implementa en AdaptadorProlog con los datos que lee de Prolog
public interface FuenteCombinaciones {

    // Devuelve todas las combinaciones, las válidas y las rechazadas
    // Lanza IOException si el archivo no se pudo leer
    List<Combinacion> obtenerCombinaciones() throws IOException;
}
