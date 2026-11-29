package cemestre.modelo;

import java.util.List;

// Combinación que Prolog rechazó, guarda la regla que incumple y su explicación
public class CombinacionRechazada extends Combinacion {

    private final String razon;
    private final String detalle;

    public CombinacionRechazada(int id, int creditosTotales, List<Curso> cursos, String razon, String detalle) {
        super(id, creditosTotales, cursos);
        this.razon = razon;
        this.detalle = detalle;
    }

    public String getRazon() {
        return razon;
    }

    public String getDetalle() {
        return detalle;
    }

    @Override
    public boolean esValida() {
        return false;
    }

    @Override
    public String getEstado() {
        return "Rechazada: " + detalle;
    }
}
