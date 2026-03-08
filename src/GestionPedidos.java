import java.util.*;

/**
 * Clase principal de lógica que une la interacción entre
 * el catálogo de productos, los clientes y la interfaz de usuario.
 * @author Javier Ferrández
 * @version 1.5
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

        Cliente clienteActual = null;
        boolean clienteEncontrado = false;

        while (!clienteEncontrado) {
            System.out.print("INTRODUZCA TELÉFONO (0 SALIR): ");
            String entrada = sc.nextLine();

            if (entrada.equals("0")) {
                System.out.println("Saliendo del programa...");
                return;
            }

            String telefonoLimpio = Utils.limpiarCadena(entrada);

            if (clientes.containsKey(telefonoLimpio)) {
                clienteActual = clientes.get(telefonoLimpio);
                clienteEncontrado = true;
            } else {
                System.out.println("ERROR: El cliente no existe. Pruebe de nuevo.");
            }
        }

        Pedido nuevoPedido = clienteActual.realizarPedido();

        // Gestión del pedido
        while (nuevoPedido.getCodigoPago() == 0) {

            boolean seguirAnadiendo = true;

            while (seguirAnadiendo) {
                System.out.println("\n--- CATÁLOGO DE PRODUCTOS ---");
                ArrayList<Producto> listaTemporal = new ArrayList<>(productos.values());

                for (int i = 0; i < listaTemporal.size(); i++) {
                    Producto p = listaTemporal.get(i);
                    System.out.println((i + 1) + ".- " + p.getNombre() + "\t\t" + p.getPrecio() + "€");
                }

                System.out.print("Elige un producto (0 para terminar, B para borrar): ");
                String entradaOpcion = sc.nextLine().toUpperCase();

                if (entradaOpcion.equals("B")) {
                    System.out.print("Introduce la posición del producto a borrar del ticket: ");
                    String posicionTicket = sc.nextLine();
                    if (posicionTicket.length() > 0 && posicionTicket.charAt(0) >= '1' && posicionTicket.charAt(0) <= '9') {
                        int pos = Integer.parseInt(posicionTicket);
                        nuevoPedido.eliminarProducto(pos - 1);
                        System.out.println("Producto eliminado.");
                    } else {
                        System.out.println("Posición no válida.");
                    }
                }
                else if (entradaOpcion.length() == 1 && entradaOpcion.charAt(0) >= '0' && entradaOpcion.charAt(0) <= '9') {
                    int opcionNumerica = Integer.parseInt(entradaOpcion);

                    if (opcionNumerica == 0) {
                        seguirAnadiendo = false;
                    } else if (opcionNumerica > 0 && opcionNumerica <= listaTemporal.size()) {
                        nuevoPedido.agregarProducto(listaTemporal.get(opcionNumerica - 1));
                    } else {
                        System.out.println("Esa opción no existe.");
                    }
                } else {
                    System.out.println("Error: Introduce un número o la letra 'B'.");
                }
            }

            System.out.println("\n--- RESUMEN FINAL ---");
            System.out.println(nuevoPedido);

            String respuesta = "";
            boolean respuestaValida = false;

            while (!respuestaValida) {
                System.out.print("¿Desea proceder al pago? (S/N): ");
                respuesta = sc.nextLine().toUpperCase();

                if (respuesta.equals("S") || respuesta.equals("N")) {
                    respuestaValida = true;
                } else {
                    System.out.println("Error: Por favor, pulse solo S para pagar o N para seguir comprando.");
                }
            }

            if (respuesta.equals("S")) {
                realizarProcesoPago(nuevoPedido, sc);
            }
            // Si es "N", el bucle principal se repite y vuelve a entrar en "seguirAnadiendo"
        }
        System.out.println("\nGRACIAS POR USAR NUESTRO SOFTWARE!");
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

        int metodo = 0;
        boolean metodoValido = false;

        while (!metodoValido) {
            System.out.println("1.- EFECTIVO.\n2.- TARJETA.\n3.- CUENTA.");
            System.out.print("Seleccione un método de pago: ");
            String entrada = sc.nextLine();


            if (entrada.length() == 1 && entrada.charAt(0) >= '1' && entrada.charAt(0) <= '3') {
                metodo = Integer.parseInt(entrada);
                metodoValido = true;
            } else {
                System.out.println("Error: Por favor, introduce un número válido (1, 2 o 3).");
            }
        }


        if (metodo == 1) {
            System.out.print("Introduce la cantidad a entregar: ");

            String entregaString = sc.nextLine();
            double entrega = Double.parseDouble(entregaString);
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
        darAltaProducto(new Producto("Espaguetis", 7));
        darAltaProducto(new Producto("Macarrones", 7));
        darAltaProducto(new Producto("Croquetas", 4));
    }
}
