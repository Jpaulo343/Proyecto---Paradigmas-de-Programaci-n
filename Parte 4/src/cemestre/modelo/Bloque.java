package cemestre.modelo;

// Representa una sesión de clase en un día y una franja de horas
public class Bloque {

    private final String dia;
    private final String inicio;
    private final String fin;

    public Bloque(String dia, String inicio, String fin) {
        this.dia = dia;
        this.inicio = inicio;
        this.fin = fin;
    }

    public String getDia() {
        return dia;
    }

    public String getInicio() {
        return inicio;
    }

    public String getFin() {
        return fin;
    }

    // Devuelve la hora en minutos para poder comparar y sacar promedios
    public int getInicioMinutos() {
        return aMinutos(inicio);
    }

    public int getFinMinutos() {
        return aMinutos(fin);
    }

    // Pasa una hora como 07:30 a minutos desde la medianoche
    private static int aMinutos(String hora) {
        String[] partes = hora.split(":");
        return Integer.parseInt(partes[0]) * 60 + Integer.parseInt(partes[1]);
    }

    @Override
    public String toString() {
        return dia + " " + inicio + "-" + fin;
    }
}
