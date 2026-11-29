package cemestre.io;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Convierte el texto de un JSON en objetos de Java:
//   { ... }      -> Map<String, Object>
//   [ ... ]      -> List<Object>
//   "texto"      -> String
//   123 / 12.3   -> Long / Double
//   true / false -> Boolean
//   null         -> null
// Recorre el texto carácter por carácter con un índice (pos).
public class ParserJson {

    private final String texto;
    private int pos; // posición del carácter que se está leyendo

    public ParserJson(String texto) {
        this.texto = texto;
        this.pos = 0;
    }

    // lee el JSON completo y devuelve el valor raíz
    public Object parsear() {
        Object valor = leerValor();
        saltarEspacios();
        if (pos < texto.length()) {
            throw error("Contenido extra después del JSON");
        }
        return valor;
    }

    // ve el primer carácter para saber qué tipo de valor viene
    private Object leerValor() {
        saltarEspacios();
        if (pos >= texto.length()) {
            throw error("Fin inesperado del archivo");
        }
        char c = texto.charAt(pos);
        if (c == '{') {
            return leerObjeto();
        } else if (c == '[') {
            return leerArreglo();
        } else if (c == '"') {
            return leerTexto();
        } else if (c == '-' || Character.isDigit(c)) {
            return leerNumero();
        } else if (texto.startsWith("true", pos)) {
            pos += 4;
            return true;
        } else if (texto.startsWith("false", pos)) {
            pos += 5;
            return false;
        } else if (texto.startsWith("null", pos)) {
            pos += 4;
            return null;
        }
        throw error("Carácter inesperado '" + c + "'");
    }

    // Lee pares "llave": valor separados por comas hasta encontrar '}'.
    private Map<String, Object> leerObjeto() {
        Map<String, Object> objeto = new LinkedHashMap<>(); // LinkedHashMap mantiene el orden del archivo
        esperar('{');
        saltarEspacios();
        if (siguienteEs('}')) { // objeto vacío
            pos++;
            return objeto;
        }
        while (true) {
            saltarEspacios();
            String llave = leerTexto();
            saltarEspacios();
            esperar(':');
            objeto.put(llave, leerValor());
            saltarEspacios();
            if (siguienteEs(',')) {
                pos++; // hay otro par
            } else {
                esperar('}');
                return objeto;
            }
        }
    }

    // Lee valores separados por comas hasta encontrar ']'.
    private List<Object> leerArreglo() {
        List<Object> lista = new ArrayList<>();
        esperar('[');
        saltarEspacios();
        if (siguienteEs(']')) { // arreglo vacío
            pos++;
            return lista;
        }
        while (true) {
            lista.add(leerValor());
            saltarEspacios();
            if (siguienteEs(',')) {
                pos++; // hay otro elemento
            } else {
                esperar(']');
                return lista;
            }
        }
    }

    // Lee un texto entre comillas
    private String leerTexto() {
        esperar('"');
        StringBuilder sb = new StringBuilder();
        while (pos < texto.length()) {
            char c = texto.charAt(pos++);
            if (c == '"') {
                return sb.toString(); // comilla de cierre
            }
            if (c == '\\') {
                if (pos >= texto.length()) {
                    throw error("Secuencia de escape sin terminar");
                }
                char esc = texto.charAt(pos++);
                switch (esc) {
                    case '"':  sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/':  sb.append('/'); break;
                    case 'b':  sb.append('\b'); break;
                    case 'f':  sb.append('\f'); break;
                    case 'n':  sb.append('\n'); break;
                    case 'r':  sb.append('\r'); break;
                    case 't':  sb.append('\t'); break;
                    case 'u':
                        if (pos + 4 > texto.length()) {
                            throw error("Escape unicode incompleto");
                        }
                        String hex = texto.substring(pos, pos + 4);
                        try {
                            sb.append((char) Integer.parseInt(hex, 16));
                        } catch (NumberFormatException e) {
                            throw error("Escape unicode inválido '\\u" + hex + "'");
                        }
                        pos += 4;
                        break;
                    default:
                        throw error("Secuencia de escape no válida '\\" + esc + "'");
                }
            } else {
                sb.append(c);
            }
        }
        throw error("Texto sin cerrar");
    }

    // Lee un número
    private Number leerNumero() {
        int inicio = pos;
        if (siguienteEs('-')) {
            pos++;
        }
        int inicioDigitos = pos;
        while (pos < texto.length() && Character.isDigit(texto.charAt(pos))) {
            pos++;
        }
        if (pos == inicioDigitos) {
            throw error("Número inválido");
        }
        boolean esDecimal = false;
        if (siguienteEs('.')) {
            esDecimal = true;
            pos++;
            int inicioFrac = pos;
            while (pos < texto.length() && Character.isDigit(texto.charAt(pos))) {
                pos++;
            }
            if (pos == inicioFrac) {
                throw error("Se esperaban dígitos después del punto decimal");
            }
        }
        if (siguienteEs('e') || siguienteEs('E')) {
            esDecimal = true;
            pos++;
            if (siguienteEs('+') || siguienteEs('-')) {
                pos++;
            }
            int inicioExp = pos;
            while (pos < texto.length() && Character.isDigit(texto.charAt(pos))) {
                pos++;
            }
            if (pos == inicioExp) {
                throw error("Exponente numérico inválido");
            }
        }
        String numTexto = texto.substring(inicio, pos);
        if (esDecimal) {
            return Double.parseDouble(numTexto);
        }
        return Long.parseLong(numTexto);
    }

    // Salta espacios en blanco hasta encontrar un carácter no blanco
    private void saltarEspacios() {
        while (pos < texto.length() && Character.isWhitespace(texto.charAt(pos))) {
            pos++;
        }
    }

    // Verifica si el carácter actual es el esperado
    private boolean siguienteEs(char c) {
        return pos < texto.length() && texto.charAt(pos) == c;
    }

    // Avanza si el carácter actual es el esperado
    private void esperar(char c) {
        if (!siguienteEs(c)) {
            throw error("Se esperaba '" + c + "'");
        }
        pos++;
    }

    private IllegalArgumentException error(String mensaje) {
        return new IllegalArgumentException(mensaje + " (posición " + pos + ")");
    }
}
