package cemestre.orden;

import cemestre.modelo.Bloque;
import cemestre.modelo.Combinacion;
import java.util.Comparator;
import java.util.List;

// Criterio: hora promedio de inicio más temprana (de menor a mayor).
// Se promedian los minutos de inicio de todos los bloques de la combinación.
// Una hora promedio más baja significa que los cursos comienzan antes en general.
// Si la combinación no tiene bloques, se trata como 0 minutos.
public class OrdenPorHoraInicio implements CriterioOrden {

    @Override
    public String getNombre() {
        return "Hora promedio de inicio (más temprana)";
    }

    @Override
    public Comparator<Combinacion> getComparador() {
        return Comparator
                .comparingDouble(OrdenPorHoraInicio::promedioInicioMinutos)
                .thenComparingInt(Combinacion::getId);
    }

    // Calcula el promedio de los minutos de inicio de todos los bloques
    private static double promedioInicioMinutos(Combinacion c) {
        List<Bloque> bloques = c.getBloques();
        if (bloques.isEmpty()) {
            return 0.0;
        }
        int suma = 0;
        for (Bloque b : bloques) {
            suma += b.getInicioMinutos();
        }
        return (double) suma / bloques.size();
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
