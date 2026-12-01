package cemestre.orden;

import cemestre.modelo.Bloque;
import cemestre.modelo.Combinacion;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Criterio: menos huecos entre clases (de menor a mayor).
// Un "hueco" es el tiempo libre entre dos bloques del mismo día
// (fin de un bloque y el inicio del siguiente).
// Se suman los minutos de hueco de todos los días para obtener el total.
public class OrdenPorHuecos implements CriterioOrden {

    @Override
    public String getNombre() {
        return "Menos huecos entre clases";
    }

    @Override
    public Comparator<Combinacion> getComparador() {
        return Comparator
                .comparingInt(OrdenPorHuecos::minutosDeHueco)
                .thenComparingInt(Combinacion::getId);
    }

    // Suma todos los minutos de hueco entre bloques consecutivos por día
    private static int minutosDeHueco(Combinacion c) {
        // Agrupa los bloques por día
        Map<String, List<Bloque>> porDia = new HashMap<>();
        for (Bloque b : c.getBloques()) {
            porDia.computeIfAbsent(b.getDia(), k -> new ArrayList<>()).add(b);
        }

        int totalHueco = 0;
        for (List<Bloque> bloques : porDia.values()) {
            // Ordena los bloques del día por hora de inicio
            bloques.sort(Comparator.comparingInt(Bloque::getInicioMinutos));
            // Acumula el tiempo entre el fin de un bloque y el inicio del siguiente
            for (int i = 1; i < bloques.size(); i++) {
                int gap = bloques.get(i).getInicioMinutos() - bloques.get(i - 1).getFinMinutos();
                if (gap > 10) { // 10 minutos o menos es el receso normal entre lecciones, no es hueco
                    totalHueco += gap;
                }
            }
        }
        return totalHueco;
    }

    // Se devuelve el nombre del criterio para mostrarlo en la interfaz
    @Override
    public String toString() {
        return getNombre();
    }
}
