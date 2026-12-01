package cemestre.orden;

import cemestre.modelo.Combinacion;
import java.util.Comparator;

// Criterio: más créditos primero (de mayor a menor).
// Permite al estudiante ver primero las combinaciones que priorizan
// la carga académica dentro de los límites de política.
// En caso de empate se ordena por id ascendente para ser determinista.
public class OrdenPorCreditos implements CriterioOrden {

    @Override
    public String getNombre() {
        return "Más créditos primero";
    }

    @Override
    public Comparator<Combinacion> getComparador() {
        return Comparator
                .comparingInt(Combinacion::getCreditosTotales).reversed()
                .thenComparingInt(Combinacion::getId);
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
