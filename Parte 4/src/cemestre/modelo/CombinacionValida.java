package cemestre.modelo;

import java.util.List;

// Combinación que cumple todas las reglas de Prolog
public class CombinacionValida extends Combinacion {

    public CombinacionValida(int id, int creditosTotales, List<Curso> cursos) {
        super(id, creditosTotales, cursos);
    }

    @Override
    public boolean esValida() {
        return true;
    }

    @Override
    public String getEstado() {
        return "Válida";
    }
}
