import java.io.*;
import java.util.*;

/**
 * Clase principal de lógica que une la interacción entre
 * el catálogo de productos, los clientes y la interfaz de usuario.
 * @author Javier Ferrández
 * @version 1.7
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

        String opcionCarga = "";
        while (!opcionCarga.equals("1") && !opcionCarga.equals("2")) {
            System.out.println("1. Cargar datos desde fichero");
            System.out.println("2. Iniciar con datos de prueba");
            System.out.print("Seleccione una opción (1 o 2): ");
            opcionCarga = sc.nextLine();

            if (!opcionCarga.equals("1") && !opcionCarga.equals("2")) {
                System.out.println("Opción incorrecta. Escribe 1 o 2.");
            }
        }

        if (opcionCarga.equals("1")) {
            System.out.print("Introduce el nombre del fichero a cargar: ");
            cargarDatos(sc.nextLine());
        } else {
            cargarClientesPredeterminados();
            cargarCatalogoProductos();
            System.out.println("Iniciando con datos de prueba...");
        }


        Cliente clienteActual = null;
        boolean terminarPrograma = false;

        while (clienteActual == null && !terminarPrograma) {
            System.out.println("\n--- MENÚ DE ACCESO ---");
            System.out.println("1. Iniciar Sesión (Teléfono)");
            System.out.println("2. Registrar nuevo cliente");
            System.out.println("3. Listar todos los clientes");
            System.out.println("4. Ver catálogo de productos");
            System.out.println("5. Cargar fichero adicional");
            System.out.println("6. Guardar en fichero existente");
            System.out.println("7. Añadir un nuevo producto");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");
            String seleccionMenuCliente = sc.nextLine();

            if (seleccionMenuCliente.equals("1")) {
                System.out.print("Introduce el teléfono del cliente: ");
                String telefonoBusqueda = Utils.limpiarCadena(sc.nextLine());

                if (clientes.containsKey(telefonoBusqueda)) {
                    clienteActual = clientes.get(telefonoBusqueda);
                    System.out.println("Bienvenido/a, " + clienteActual.getNombre());
                } else {
                    System.out.println("Error: No existe ningún cliente con ese número.");
                }
            } else if (seleccionMenuCliente.equals("2")) {
                System.out.print("Teléfono para la nueva alta: ");
                String telefonoNuevoCliente = Utils.limpiarCadena(sc.nextLine());

                if (Utils.esTelefonoValido(telefonoNuevoCliente)) {
                    clienteActual = menuAltaCliente(sc, telefonoNuevoCliente);
                } else {
                    System.out.println("Error: El teléfono introducido no es válido.");
                }
            } else if (seleccionMenuCliente.equals("3")) {
                listarClientes();
            } else if (seleccionMenuCliente.equals("4")) {
                listarProductos();
            } else if (seleccionMenuCliente.equals("5")) {
                System.out.print("Introduce el nombre del fichero adicional a cargar: ");
                cargarFicheroAdicional(sc.nextLine());
            } else if (seleccionMenuCliente.equals("6")) {
                System.out.print("Introduce el nombre del fichero existente donde fusionar los datos: ");
                guardarFicheroExistente(sc.nextLine());
            }else if (seleccionMenuCliente.equals("7")) {
                System.out.print("Introduce el nombre del nuevo producto: ");
                String nomProd = sc.nextLine().toUpperCase();

                if (productos.containsKey(nomProd)) {
                    System.out.println("Error: Ese producto ya existe en el catálogo.");
                } else {
                    System.out.print("Introduce el precio del producto: ");
                    double precioProd = Double.parseDouble(sc.nextLine());

                    Producto nuevoP = new Producto(nomProd, precioProd);
                    productos.put(nomProd, nuevoP);
                    System.out.println("Producto añadido con éxito al catálogo.");
                }
            } else if (seleccionMenuCliente.equals("0")) {
                terminarPrograma = true;
            } else {
                System.out.println("Opción incorrecta.");
            }
        }


        if (clienteActual != null) {
            boolean volverAlMenuAcceso = false;

            while (!volverAlMenuAcceso) {
                System.out.println("\n--- BIENVENIDO/A " + clienteActual.getNombre().toUpperCase() + " ---");
                System.out.println("1. Realizar nuevo pedido");
                System.out.println("2. Consultar mis pedidos anteriores");
                System.out.println("0. Cerrar sesión y volver");
                System.out.print("Seleccione una opción: ");
                String opcionPanel = sc.nextLine();

                if (opcionPanel.equals("1")) {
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

                                if (posicionTicket.matches("[0-9]+")) {
                                    int posicion = Integer.parseInt(posicionTicket);

                                    if (posicion > 0 && posicion <= nuevoPedido.getProductos().size()) {
                                        nuevoPedido.eliminarProducto(posicion - 1);
                                        System.out.println("Producto eliminado.");
                                    } else {
                                        System.out.println("Error: Esa posición no existe en tu ticket.");
                                    }
                                } else {
                                    System.out.println("Posición no válida. Debe ser un número entero.");
                                }

                            } else if (entradaOpcion.length() >= 1 && entradaOpcion.matches("[0-9]+")) {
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

                        System.out.println("\n--- RESUMEN ---");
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
                    }

                }
                else if (opcionPanel.equals("2")) {
                    clienteActual.mostrarHistorialPedidos();
                }
                else if (opcionPanel.equals("0")) {
                    volverAlMenuAcceso = true;
                }
                else {
                    System.out.println("Opción no válida.");
                }
            }
        }

        System.out.println("\n¿Desea guardar los cambios antes de salir?");
        System.out.println("1. Guardar de forma normal (Sobrescribir archivo)");
        System.out.println("2. Guardar y combinar en archivo existente ");
        System.out.println("0. Salir sin guardar");
        System.out.print("Seleccione opción: ");
        String opcionGuardar = sc.nextLine();

        if (opcionGuardar.equals("1")) {
            System.out.print("Introduce el nombre del fichero para guardar: ");
            guardarDatos(sc.nextLine());
        } else if (opcionGuardar.equals("2")) {
            System.out.print("Introduce el nombre del fichero existente donde fusionar los datos: ");
            guardarFicheroExistente(sc.nextLine());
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
            pedido.pagar("EFECTIVO", entregaString);

        } else if (metodo == 2) {
            System.out.print("Introduce número de tarjeta: ");
            pedido.pagar("TARJETA", sc.nextLine());

        } else if (metodo == 3) {
            System.out.print("Introduce número de cuenta: ");
            pedido.pagar("CUENTA", sc.nextLine());
        }

        if (pedido.getCodigoPago() != 0) {
            System.out.println("OPERACIÓN REALIZADA CON ÉXITO.");
            System.out.println("PEDIDO: " + pedido.getCodigoPago() + "  ESTADO: PAGADO");
        }
    }

    /**
     * Registra un nuevo cliente en el mapa utilizando su teléfono como clave.
     * @param cliente El objeto Cliente que se va a dar de alta.
     */
    public void darAltaCliente(Cliente cliente) {
        clientes.put(cliente.getTelefono(), cliente);
    }

    /**
     * Registra un nuevo producto en el catálogo utilizando su nombre como clave.
     * @param producto El objeto Producto que se va a añadir al catálogo.
     */
    public void darAltaProducto(Producto producto) {
        productos.put(producto.getNombre(), producto);
    }

    /**
     * Registra los clientes iniciales en el sistema para pruebas.
     */
    void cargarClientesPredeterminados() {
        darAltaCliente(new Cliente("Javier", "Ferrández", "776245688", "Calle 1"));
    }

    /**
     * Inicializa el catálogo de productos disponibles.
     */
    void cargarCatalogoProductos() {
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

    private Cliente menuAltaCliente(Scanner sc, String telefono) {
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Apellidos: ");
        String apellido = sc.nextLine();
        System.out.print("Dirección: ");
        String direccion = sc.nextLine();

        Cliente nuevo = new Cliente(nombre, apellido, telefono, direccion);
        darAltaCliente(nuevo);
        System.out.println("Cliente registrado correctamente.");
        return nuevo;
    }


    /**
     * Guarda el estado actual de la aplicación (clientes y productos)
     * en un fichero
     * @param nombreFichero Nombre del archivo donde se almacenarán los datos.
     */
    public void guardarDatos(String nombreFichero) {
        File file = new File(nombreFichero);
        try {
            FileOutputStream fos = new FileOutputStream(file);
            ObjectOutputStream oos = new ObjectOutputStream(fos);

            oos.writeObject(clientes);
            oos.writeObject(productos);

            oos.close();
            fos.close();
            System.out.println("Datos guardados correctamente.");

        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    /**
     * Recupera los datos de clientes y productos desde un fichero
     * Si el fichero no existe o ocurre un error, inicializa el catálogo con datos de prueba.
     * @param nombreFichero Nombre del archivo desde el que se cargarán los datos.
     */
    public void cargarDatos(String nombreFichero) {
        File file = new File(nombreFichero);
        if (file.isFile()) {
            try {
                FileInputStream fis = new FileInputStream(file);
                ObjectInputStream ois = new ObjectInputStream(fis);

                clientes = (Map<String, Cliente>) ois.readObject();
                productos = (Map<String, Producto>) ois.readObject();

                ois.close();
                fis.close();

                System.out.println("Datos cargados correctamente.");
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Error en la carga: " + e.getMessage());
                cargarCatalogoProductos();
            }
        } else {
            System.out.println("El fichero no existe.");
            cargarCatalogoProductos();
        }
    }

    /**
     * Muestra una lista de todos los clientes registrados
     * mostrando su nombre, apellidos y teléfono.
     */
    public void listarClientes() {
        System.out.println("\n--- CLIENTES REGISTRADOS ---");
        if (clientes.isEmpty()) {
            System.out.println("No hay clientes registrados.");
        } else {
            for (Cliente cliente : clientes.values()) {
                System.out.println("Nombre: " + cliente.getNombre() + " " + cliente.getApellidos() +
                        " | Teléfono: " + cliente.getTelefono());
            }
        }
    }

    /**
     * Muestra por consola el catálogo de productos junto con sus precios.
     */
    public void listarProductos() {
        System.out.println("\n--- CATÁLOGO DE PRODUCTOS ---");
        if (productos.isEmpty()) {
            System.out.println("El catálogo está vacío.");
        } else {
            for (Producto producto : productos.values()) {
                System.out.println("- " + producto.getNombre() + ": " + producto.getPrecio() + "€");
            }
        }
    }

    /**
     * Busca un cliente por su número de teléfono en el mapa.
     */
    public Cliente getClientePorTelefono(String telefono) {
        return clientes.get(Utils.limpiarCadena(telefono));
    }

    /**
     * Busca un producto en el catálogo por su nombre (en mayúsculas).
     */
    public Producto getProductoPorNombre(String nombre) {
        if (nombre == null) return null;
        return productos.get(nombre.toUpperCase());
    }

    /**
     * Elimina un producto del catálogo por su nombre.
     */
    public boolean eliminarProductoPorNombre(String nombre) {
        if (nombre == null) return false;
        String nombreUpper = nombre.toUpperCase();
        if (productos.containsKey(nombreUpper)) {
            productos.remove(nombreUpper);
            return true;
        }
        return false;
    }

    /**
     * Obtiene la colección completa de todos los clientes registrados en el sistema.
     * @return Un objeto Collection con todos los clientes.
     */
    public Collection<Cliente> getClientes() {
        return clientes.values();
    }

    /**
     * Obtiene la colección completa de todos los productos disponibles en el catálogo.
     * @return Un objeto Collection con todos los productos.
     */
    public Collection<Producto> getProductos() {
        return productos.values();
    }

    /**
     * Añade un nuevo cliente al sistema asociándolo a su número de teléfono limpio.
     * Si el cliente proporcionado es nulo, no realiza ninguna acción.
     * @param cliente El objeto Cliente que se desea registrar.
     */
    public void agregarCliente(Cliente cliente) {
        if (cliente != null) {
            clientes.put(Utils.limpiarCadena(cliente.getTelefono()), cliente);
        }
    }

    /**
     * Lee un fichero de datos adicional y agrega los clientes y productos a la
     * sesión actual en memoria. Si un cliente (teléfono) o producto (nombre)
     * ya existe en memoria, se ignora para evitar sobrescribir los datos actuales.
     * @param nombreFichero Nombre del archivo a cargar.
     */
    public void cargarFicheroAdicional(String nombreFichero) {
        File file = new File(nombreFichero);

        if (file.isFile()) {
            try (FileInputStream fis = new FileInputStream(file);
                 ObjectInputStream ois = new ObjectInputStream(fis)) {

                // Leemos los mapas del fichero adicional
                Map<String, Cliente> clientesNuevos = (Map<String, Cliente>) ois.readObject();
                Map<String, Producto> productosNuevos = (Map<String, Producto>) ois.readObject();

                int clientesAnadidos = 0;
                int productosAnadidos = 0;

                // Añadir clientes evitando duplicados
                for (Map.Entry<String, Cliente> entry : clientesNuevos.entrySet()) {
                    String telefono = entry.getKey();
                    Cliente nuevoCliente = entry.getValue();

                    // Si el mapa actual no contiene ese teléfono, se añade
                    if (!this.clientes.containsKey(telefono)) {
                        this.clientes.put(telefono, nuevoCliente);
                        clientesAnadidos++;
                    }
                }

                // Añadir productos evitando duplicados
                for (Map.Entry<String, Producto> entry : productosNuevos.entrySet()) {
                    String nombreProducto = entry.getKey();
                    Producto nuevoProducto = entry.getValue();

                    if (!this.productos.containsKey(nombreProducto)) {
                        this.productos.put(nombreProducto, nuevoProducto);
                        productosAnadidos++;
                    }
                }

                System.out.println("Fichero adicional cargado con éxito.");
                System.out.println("Clientes nuevos añadidos: " + clientesAnadidos);
                System.out.println("Productos nuevos añadidos: " + productosAnadidos);

            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Error al cargar el fichero adicional: " + e.getMessage());
            }
        } else {
            System.out.println("El fichero especificado no existe.");
        }
    }

    /**
     * Exporta los datos actuales en memoria y los combina con los de un fichero existente.
     * Si el registro (cliente/producto) ya existe en el fichero, se actualiza con
     * la versión más reciente que tenemos en memoria.
     * @param nombreFichero Nombre del archivo donde se añadirán/combinarán los datos.
     */
    public void guardarFicheroExistente(String nombreFichero) {
        File file = new File(nombreFichero);

        // Mapas temporales para almacenar lo que ya haya en el archivo
        Map<String, Cliente> clientesFichero = new HashMap<>();
        Map<String, Producto> productosFichero = new TreeMap<>();

        if (file.isFile()) {
            try (FileInputStream fis = new FileInputStream(file);
                 ObjectInputStream ois = new ObjectInputStream(fis)) {

                clientesFichero = (Map<String, Cliente>) ois.readObject();
                productosFichero = (Map<String, Producto>) ois.readObject();
                System.out.println("Fichero previo detectado. Combinando datos...");

            } catch (IOException | ClassNotFoundException e) {
                System.out.println("No se pudo leer el fichero previo. Se creará uno nuevo. " + e.getMessage());
            }
        }

        clientesFichero.putAll(this.clientes);
        productosFichero.putAll(this.productos);

        // Sobrescribir el fichero con la información ya combinada
        try (FileOutputStream fos = new FileOutputStream(file);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {

            oos.writeObject(clientesFichero);
            oos.writeObject(productosFichero);
            System.out.println("Datos combinados y guardados correctamente en: " + nombreFichero);

        } catch (IOException e) {
            System.out.println("Error al guardar en el fichero existente: " + e.getMessage());
        }
    }
}
