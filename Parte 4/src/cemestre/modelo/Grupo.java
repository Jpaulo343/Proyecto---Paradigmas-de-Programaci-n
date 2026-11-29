package cemestre.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Grupo elegido para un curso con sus horarios
public class Grupo {

    private final int numero;
    private final String codigoOpcion; // en los comodines es el código de la actividad real
    private final List<Bloque> horarios;

    public Grupo(int numero, String codigoOpcion, List<Bloque> horarios) {
        this.numero = numero;
        this.codigoOpcion = codigoOpcion;
        this.horarios = new ArrayList<>(horarios); // se copia para que no la cambien desde afuera
    }

    public int getNumero() {
        return numero;
    }

    public String getCodigoOpcion() {
        return codigoOpcion;
    }

    // Se devuelve en modo solo lectura
    public List<Bloque> getHorarios() {
        return Collections.unmodifiableList(horarios);
    }
}
