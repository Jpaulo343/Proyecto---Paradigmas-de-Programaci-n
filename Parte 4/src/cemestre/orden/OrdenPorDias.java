package cemestre.orden;

import cemestre.modelo.Bloque;
import cemestre.modelo.Combinacion;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

// Criterio: menos días distintos con clase en el TEC (de menor a mayor).
// Si dos combinaciones tienen la misma cantidad de días, se desempata por id.
public class OrdenPorDias implements CriterioOrden {

    @Override
    public String getNombre() {
        return "Menos días en el TEC";
    }

    @Override
    public Comparator<Combinacion> getComparador() {
        return Comparator
                .comparingInt(OrdenPorDias::diasDistintos)
                .thenComparingInt(Combinacion::getId);
    }

    // Cuenta cuántos días distintos (LUN, MAR, ...) aparecen en los bloques
    private static int diasDistintos(Combinacion c) {
        Set<String> dias = new HashSet<>();
        for (Bloque b : c.getBloques()) {
            dias.add(b.getDia());
        }
        return dias.size();
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
