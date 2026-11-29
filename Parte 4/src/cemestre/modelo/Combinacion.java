package cemestre.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Clase base para las combinaciones que evaluó Prolog
// Cada subclase decide si es válida y cómo se describe
public abstract class Combinacion {

    private final int id;
    private final int creditosTotales;
    private final List<Curso> cursos;

    protected Combinacion(int id, int creditosTotales, List<Curso> cursos) {
        this.id = id;
        this.creditosTotales = creditosTotales;
        this.cursos = new ArrayList<>(cursos);
    }

    public abstract boolean esValida();

    // Texto que se muestra en la lista de la interfaz
    public abstract String getEstado();

    public int getId() {
        return id;
    }

    public int getCreditosTotales() {
        return creditosTotales;
    }

    public List<Curso> getCursos() {
        return Collections.unmodifiableList(cursos);
    }

    // Junta los horarios de todos los cursos en una sola lista
    public List<Bloque> getBloques() {
        List<Bloque> bloques = new ArrayList<>();
        for (Curso curso : cursos) {
            bloques.addAll(curso.getGrupo().getHorarios());
        }
        return bloques;
    }

    @Override
    public String toString() {
        return "Combinación " + id + " - " + creditosTotales + " créditos - " + getEstado();
    }
}
