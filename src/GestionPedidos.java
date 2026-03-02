import java.time.LocalDate;
import java.util.*;

/**
 * Clase principal de lógica que une la interacción entre
 * el catálogo de productos, los clientes y la interfaz de usuario.
 * @author Javier Ferrández
 * @version 1.0
 */

public class GestionPedidos {
    private Map<String, Cliente> clientes = new HashMap<>();
    private Map<String, Producto> productos = new TreeMap<>();


    /**
     * Inicia el bucle principal de la aplicación que incluye la solicitud del teléfono,
     * la selección de productos y el proceso de pago.
     */
    public void iniciarPrograma() {
        Scanner sc = new Scanner(System.in);

        cargarClientesPredeterminados();
        cargarCatalogoProductos();

        System.out.print("INTRODUZCA TELÉFONO (0 SALIR): ");
        String entrada = sc.nextLine();

        if (!entrada.equals("0")) {
            String telLimpio = Utils.limpiarCadena(entrada);

            if (clientes.containsKey(telLimpio)) {
                Cliente clienteActual = clientes.get(telLimpio);
                Pedido nuevoPedido = clienteActual.realizarPedido();

                while (nuevoPedido.getCodigoPago() == 0) {
                    int opcion = -1;
                    while (opcion != 0) {
                        System.out.println("\nRealizando pedido el " + LocalDate.now() + "... Su pedido:");
                        System.out.println(nuevoPedido);

                        System.out.println("\nAgregue los productos que desee a su pedido (0 para finalizar el pedido):");
                        ArrayList<Producto> listaTemporal = new ArrayList<>(productos.values());

                        for (int i = 0; i < listaTemporal.size(); i++) {
                            Producto p = listaTemporal.get(i);
                            System.out.println((i + 1) + ".- " + p.getNombre() + "\t\t" + p.getPrecio() + "€");
                        }

                        System.out.print("Elige un producto: ");
                        opcion = sc.nextInt();
                        sc.nextLine();

                        if (opcion > 0 && opcion <= listaTemporal.size()) {
                            nuevoPedido.agregarProducto(listaTemporal.get(opcion - 1));
                        }
                    }

                    System.out.println("\nResumen de su pedido:");
                    System.out.println(nuevoPedido);
                    System.out.print("¿Continuar? (S/N): ");
                    String continuar = sc.nextLine();

                    if (continuar.equalsIgnoreCase("s")) {
                        realizarProcesoPago(nuevoPedido, sc);
                    }
                }
            } else {
                System.out.println("ERROR: El cliente no existe!");
            }
        }
        System.out.println("GRACIAS POR USAR NUESTRO SOFTWARE!");
    }



    /**
     * Gestiona el menú de selección de métod0 de pago y vincula el resultado
     * de la pasarela con el pedido y el historial del cliente.
     * @param pedido El pedido actual a cobrar.
     * @param sc Scanner para la entrada de datos.
     */
    private void realizarProcesoPago(Pedido pedido, Scanner sc) {
        PasarelaDePago pasarela = new PasarelaDePago(pedido.getImporteTotal());
        System.out.println("\nIMPORTE " + pedido.getImporteTotal() + " €.");
        System.out.println("1.- EFECTIVO.\n2.- TARJETA.\n3.- CUENTA.");
        System.out.print("Seleccione un método de pago: ");
        int metodo = sc.nextInt();
        sc.nextLine();

        if (metodo == 1) {
            sc.nextLine();
            System.out.print("Introduce la cantidad a entregar: ");
            double entrega = sc.nextDouble();
            pasarela.pagarEfectivo(entrega);
        } else if (metodo == 2) {
            System.out.print("Introduce número de tarjeta: ");
            pasarela.pagarTarjeta(sc.nextLine());
        } else if (metodo == 3) {
            System.out.print("Introduce número de cuenta: ");
            pasarela.pagarCuenta(sc.nextLine());
        }

        if (pasarela.getCodigoPago() != 0) {
            pedido.setPago(pasarela);
            pedido.getCliente().agregarPedidoAlHistorial(pedido);

            System.out.println("OPERACIÓN REALIZADA CON ÉXITO.");
            System.out.println("PEDIDO: " + pedido.getCodigoPago() + "  ESTADO: PAGADO");


        }

    }

    public void darAltaCliente(Cliente cliente) {
        clientes.put(cliente.getTelefono(), cliente);
    }

    public void darAltaProducto(Producto producto) {
        productos.put(producto.getNombre(), producto);
    }

    /**
     * Registra los clientes iniciales en el sistema para pruebas.
     */
    private void cargarClientesPredeterminados() {
        darAltaCliente(new Cliente("Javier", "Ferrández", "776245688", "Calle 1"));
    }

    /**
     * Inicializa el catálogo de productos disponibles.
     */
    private void cargarCatalogoProductos() {
        darAltaProducto(new Producto("Agua", 1.25));
        darAltaProducto(new Producto("Bocadillo", 3.5));
        darAltaProducto(new Producto("Cerveza", 1.25));
        darAltaProducto(new Producto("CocaCola", 1.7));
        darAltaProducto(new Producto("Hamburguesa", 8));
        darAltaProducto(new Producto("Pizza", 8));
    }
}
