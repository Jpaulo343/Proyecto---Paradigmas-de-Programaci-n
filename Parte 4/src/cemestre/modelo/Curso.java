package cemestre.modelo;

// Curso que forma parte de una combinación junto con el grupo elegido
public class Curso {

    private final String codigo;
    private final String nombre;
    private final String carrera;
    private final String area;
    private final int creditos;
    private final Grupo grupo;

    public Curso(String codigo, String nombre, String carrera, String area, int creditos, Grupo grupo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.carrera = carrera;
        this.area = area;
        this.creditos = creditos;
        this.grupo = grupo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCarrera() {
        return carrera;
    }

    public String getArea() {
        return area;
    }

    public int getCreditos() {
        return creditos;
    }

    public Grupo getGrupo() {
        return grupo;
    }

    @Override
    public String toString() {
        return codigo + " " + nombre + " (G" + grupo.getNumero() + ")";
    }
}
