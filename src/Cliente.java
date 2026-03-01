import java.time.LocalDate;
import java.util.ArrayList;

public class Cliente {

    private String nombre;
    private String apellidos;
    private LocalDate fechaDeAlta;
    private String telefono;
    private String direccion;
    private ArrayList<Pedido> historial = new ArrayList<>();

    public Cliente(String nombre, String apellidos,  String telefono, String direccion) {
        this.nombre = nombre.toLowerCase();
        this.apellidos = apellidos.toUpperCase();
        this.fechaDeAlta = LocalDate.now();

        if (!Utils.esTelefonoValido(telefono)) {
            throw new IllegalArgumentException("Error: El teléfono " + telefono + " no es válido.");
        }
        this.telefono = Utils.limpiarCadena(telefono);

        this.direccion = direccion;
    }
    public Cliente(String nombre, String apellidos) {
        this.nombre = nombre.toLowerCase();
        this.apellidos = apellidos.toUpperCase();

    }




    public void agregarPedidoAlHistorial(Pedido nuevoPedido) {
        if (nuevoPedido != null && nuevoPedido.getCodigoPago() != 0) {
            boolean esRepetido = false;

            for (Pedido pedido : historial) {
                // Comparamos los códigos únicos de pago
                if (pedido.getCodigoPago() == nuevoPedido.getCodigoPago()) {
                    esRepetido = true;
                    break;
                }
            }

            if (!esRepetido) {
                historial.add(nuevoPedido);
            }
        }
    }

    public Pedido realizarPedido() {
        // El cliente crea el pedido para sí mismo (this)
        Pedido nuevoPedido = new Pedido(this);
        return nuevoPedido;
    }


    public String getTelefono() {
        return telefono;
    }

}