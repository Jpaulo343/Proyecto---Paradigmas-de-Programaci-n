package cemestre.io;

import cemestre.modelo.Bloque;
import cemestre.modelo.Combinacion;
import cemestre.modelo.CombinacionRechazada;
import cemestre.modelo.CombinacionValida;
import cemestre.modelo.Curso;
import cemestre.modelo.Grupo;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Patrón Adapter
// El Lector devuelve el JSON de Prolog como mapas y listas
// y esta clase lo convierte en objetos Combinacion, Curso, Grupo y Bloque
public class AdaptadorProlog implements FuenteCombinaciones {

    private final Lector lector; // es quien lee el archivo, esta clase solo convierte lo que lee

    public AdaptadorProlog(Lector lector) {
        this.lector = lector;
    }

    // Método que pide la interfaz FuenteCombinaciones
    @Override
    public List<Combinacion> obtenerCombinaciones() throws IOException {
        Map<String, Object> raiz = lector.cargarDatos(); // el JSON completo como Map
        List<Combinacion> combinaciones = new ArrayList<>();
        // raiz tiene la llave "combinaciones" con la lista de todas las combinaciones
        for (Object elemento : lista(raiz, "combinaciones")) {
            combinaciones.add(aCombinacion(mapa(elemento))); // cada elemento es un Map con una combinación
        }
        return combinaciones;
    }

    // Convierte el Map de una combinación en un objeto Combinacion
    // Si el campo cumple es true se crea una CombinacionValida, si no una CombinacionRechazada
    private Combinacion aCombinacion(Map<String, Object> datos) {
        int id = entero(datos, "id");
        int creditos = entero(datos, "creditos_totales");
        // Primero se convierten todos los cursos de la combinación
        List<Curso> cursos = new ArrayList<>();
        for (Object elemento : lista(datos, "cursos")) {
            cursos.add(aCurso(mapa(elemento)));
        }
        if (Boolean.TRUE.equals(datos.get("cumple"))) {
            return new CombinacionValida(id, creditos, cursos);
        }
        // Las rechazadas guardan además la razón y el detalle que escribió Prolog
        return new CombinacionRechazada(id, creditos, cursos,
                texto(datos, "razon"), texto(datos, "detalle"));
    }

    // Convierte el Map de un curso en un objeto Curso
    private Curso aCurso(Map<String, Object> datos) {
        // Cada horario es un Map con dia, inicio y fin, y se convierte en un Bloque
        List<Bloque> bloques = new ArrayList<>();
        for (Object elemento : lista(datos, "horarios")) {
            Map<String, Object> b = mapa(elemento);
            bloques.add(new Bloque(texto(b, "dia"), texto(b, "inicio"), texto(b, "fin")));
        }
        Grupo grupo = new Grupo(entero(datos, "grupo"), texto(datos, "codigo_opcion"), bloques);
        return new Curso(texto(datos, "codigo"), texto(datos, "nombre"), texto(datos, "carrera"),
                texto(datos, "area"), entero(datos, "creditos"), grupo);
    }

    // Saca un campo y si no existe avisa cuál falta
    private static Object campo(Map<String, Object> datos, String llave) {
        if (!datos.containsKey(llave)) {
            throw new IllegalArgumentException("Falta el campo '" + llave + "' en la salida de Prolog");
        }
        return datos.get(llave);
    }

    // Para campos de texto como codigo o nombre
    private static String texto(Map<String, Object> datos, String llave) {
        return String.valueOf(campo(datos, llave));
    }

    // Para campos numéricos como id o creditos
    private static int entero(Map<String, Object> datos, String llave) {
        return ((Number) campo(datos, llave)).intValue();
    }

    // Para campos que son listas como cursos u horarios
    private static List<?> lista(Map<String, Object> datos, String llave) {
        return (List<?>) campo(datos, llave);
    }

    // Convierte un elemento de una lista en Map
    @SuppressWarnings("unchecked")
    private static Map<String, Object> mapa(Object valor) {
        return (Map<String, Object>) valor;
    }
}
