package cemestre;

import cemestre.vista.VentanaPrincipal;
import javax.swing.SwingUtilities;

// abre la ventana principal
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
