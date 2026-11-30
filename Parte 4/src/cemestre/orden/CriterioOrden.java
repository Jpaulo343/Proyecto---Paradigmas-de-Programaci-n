package cemestre.orden;

import cemestre.modelo.Combinacion;
import java.util.Comparator;

// Patrón Strategy
// Define el contrato que deben cumplir todos los criterios de ordenamiento.
public interface CriterioOrden {

    // Nombre legible que se mostrará en el JComboBox de la interfaz
    String getNombre();

    // Comparador para usar con Collections.sort o List.sort
    Comparator<Combinacion> getComparador();
}
