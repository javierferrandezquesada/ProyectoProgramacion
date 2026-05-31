import javax.swing.JOptionPane;

public class Main {
    public static void main(String[] args) {
        GestionPedidos app = new GestionPedidos();

        // Iniciar el programa por consola (Descomentar linea y comentar las lineas de la interfaz)
        // app.iniciarPrograma();


        // Iniciar el programa con interfaz
        int respuesta = JOptionPane.showConfirmDialog(null, "¿Desea cargar un fichero de datos inicial?", "Carga Inicial", JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {
            String fichero = JOptionPane.showInputDialog("Introduce el nombre del fichero:");
            if (fichero != null && !fichero.isEmpty()) {
                app.cargarDatos(fichero);
            }
        } else {
            app.cargarClientesPredeterminados();
            app.cargarCatalogoProductos();
        }

        javax.swing.SwingUtilities.invokeLater(() -> {
            MainFrame ventana = new MainFrame(app);
            ventana.setVisible(true);
        });
    }
}