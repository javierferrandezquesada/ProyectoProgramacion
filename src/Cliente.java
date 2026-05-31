import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Representa a un cliente y almacena sus datos personales,
 * dirección y un historial de los pedidos que ha pagado satisfactoriamente.
 * @author Javier Ferrández
 * @version 1.3
 */
public class Cliente implements Serializable {

    // Atributo para que no me de más errores de carga por el serialVersionUID
    private static final long serialVersionUID = 1L;

    private String nombre;
    private String apellidos;
    private LocalDate fechaDeAlta;
    private String telefono;
    private String direccion;
    private ArrayList<Pedido> historial = new ArrayList<>();


    /**
     * Constructor que pasa el nombre a minúsculas y apellidos a mayúsculas,
     * y valida el teléfono.
     * @param nombre Nombre del cliente.
     * @param apellidos Apellidos del cliente.
     * @param telefono Teléfono de contacto
     * @param direccion Domicilio.
     * @throws IllegalArgumentException Si el teléfono no es válido.
     */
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

    /**
     * Constructor secundario que inicializa un cliente únicamente con su nombre
     * y apellidos, transformándolos a minúsculas y mayúsculas respectivamente.
     * @param nombre Nombre del cliente.
     * @param apellidos Apellidos del cliente.
     */
    public Cliente(String nombre, String apellidos) {
        this.nombre = nombre.toLowerCase();
        this.apellidos = apellidos.toUpperCase();

    }


    /**
     * Registra un pedido en el historial del cliente. Solo acepta pedidos pagados
     * y evita duplicados comparando el código de pago.
     * @param nuevoPedido El pedido finalizado a registrar.
     */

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

    /**
     * Muestra por consola el historial completo de los pedidos que el cliente
     * ha pagado satisfactoriamente hasta la fecha.
     */
    public void mostrarHistorialPedidos() {
        System.out.println("Historial de pedidos de: " + this.nombre + " " + this.apellidos);
        if (historial.isEmpty()) {
            System.out.println("Este cliente aún no ha realizado pedidos pagados.");
        } else {
            for (Pedido p : historial) {
                System.out.println("\n----------------------------------");
                System.out.println(p.toString());
            }
        }
    }


    /**
     * Inicia el proceso de creación de un nuevo pedido para este cliente.
     * @return Un objeto Pedido con el nuevo pedido.
     */
    public Pedido realizarPedido() {
        // El cliente crea el pedido para sí mismo (this)
        Pedido nuevoPedido = new Pedido(this);
        return nuevoPedido;
    }


    /**
     * Obtiene el número de teléfono limpio del cliente.
     * @return Cadena con el teléfono sin espacios ni caracteres especiales.
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Obtiene el nombre del cliente en minúsculas.
     * @return El nombre del cliente.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene los apellidos del cliente en mayúsculas.
     * @return Los apellidos del cliente.
     */
    public String getApellidos() {
        return apellidos;
    }

    /**
     * Obtiene una copia de la lista del historial de pedidos del cliente.
     * @return Una nueva lista que contiene los pedidos pagados.
     */
    public java.util.List<Pedido> getHistorial() {
        return new java.util.ArrayList<>(historial);
    }

    /**
     * Obtiene la dirección o domicilio del cliente.
     * @return La dirección del cliente.
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Obtiene la fecha en la que el cliente fue dado de alta en el sistema.
     * @return Objeto LocalDate con la fecha de alta.
     */
    public java.time.LocalDate getFechaDeAlta() {
        return fechaDeAlta;
    }

}