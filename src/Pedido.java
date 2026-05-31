import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Gestiona los productos del pedido, el cálculo del importe total
 * y el estado del pedido.
 * @author Javier Ferrández
 * @version 1.3
 */
public class Pedido implements Serializable {
    // Atributo para que no me de más errores de carga por el serialVersionUID
    private static final long serialVersionUID = 1L;

    private Cliente cliente;
    private LocalDateTime fechaHora;
    private ArrayList<Producto> listaProductos = new ArrayList<>();
    private double importeTotal;
    private PasarelaDePago pago;
    private String estado = "PENDIENTE";

    /**
     * Crea un nuevo pedido asociado a un cliente específico y registra
     * la fecha y hora en el momento de su creación.
     * @param cliente El objeto Cliente que realiza el pedido.
     */
    public Pedido(Cliente cliente) {
        this.cliente = cliente;
        this.fechaHora = LocalDateTime.now();
    }

    /**
     * Añade un producto a la lista actual y actualiza el importe total.
     * Solo funciona si el pedido no ha sido pagado.
     * @param producto El objeto Producto que vamos a añadir.
     */
    public void agregarProducto(Producto producto) {
        // Solo permite agregar si no está pagado
        if (pago == null || pago.getCodigoPago() == 0) {
            listaProductos.add(producto);
            this.importeTotal = this.importeTotal + producto.getPrecio();
        }
    }

    /**
     * Elimina un producto de la lista basándose en su posición.
     * @param posicion Posición del producto en la Lista.
     */
    public void eliminarProducto(int posicion) {
        // Solo podemos borrar si el pedido NO está pagado
        if (this.pago == null) {

            // Comprobamos que la posición sea válida (que exista en la lista)
            if (posicion >= 0 && posicion < listaProductos.size()) {

                // Restamos el precio del producto que vamos a quitar del total
                Producto productoAEliminar = listaProductos.get(posicion);
                this.importeTotal = this.importeTotal - productoAEliminar.getPrecio();

                // Lo quitamos de la lista
                listaProductos.remove(posicion);

                System.out.println("Producto eliminado correctamente.");

            } else {
                System.out.println("Error: La posición indicada no existe.");
            }

        } else {
            System.out.println("No se puede eliminar: El pedido ya está bloqueado por pago.");
        }
    }


    /**
     * Procesa el pago del pedido. Si es válido, actualiza el estado a "PAGADO"
     * y fija la fecha definitiva de cierre del pedido.
     * @param tipoDePago Métod0 de pago (EFECTIVO, TARJETA, CUENTA).
     * @param datoParaValidar Dato con el que pagas (dinero entregado, nº tarjeta, etc.).
     */
    public void pagar(String tipoDePago, String datoParaValidar) {

        // Si ya está pagado, no hacemos nada y avisamos
        if (this.pago != null && this.pago.getCodigoPago() != 0) {
            System.out.println("Este pedido ya ha sido pagado.");
            return;
        }

        // Creamos el objeto pasarela pasando el importe acumulado hasta ahora.
        this.pago = new PasarelaDePago(this.importeTotal);

        // Procesamos el tipo de pago elegido
        // si el cliente añade productos antes de pagar, la pasarela siempre tendrá el precio actualizado.
        if (tipoDePago.equalsIgnoreCase("EFECTIVO")) {
            // El datoParaValidar aquí es el dinero que entrega el cliente
            double dineroEntregado = Double.parseDouble(datoParaValidar);
            this.pago.pagarEfectivo(dineroEntregado);

        } else if (tipoDePago.equalsIgnoreCase("TARJETA")) {
            // El datoParaValidar aquí es el número de la tarjeta
            this.pago.pagarTarjeta(datoParaValidar);

        } else if (tipoDePago.equalsIgnoreCase("CUENTA")) {
            // El datoParaValidar aquí es el número de cuenta
            this.pago.pagarCuenta(datoParaValidar);
        }

        // Si la pasarela generó el código, actualizamos estado y fecha
        if (this.pago.getCodigoPago() != 0) {
            this.estado = "PAGADO";
            this.fechaHora = LocalDateTime.now();
            this.cliente.agregarPedidoAlHistorial(this);
        }
    }

    /**
     * Genera el ticket de compra agrupando productos repetidos y calculando importes.
     * @return Representación del pedido.
     */
    @Override
    public String toString() {

        String ticket = "CANT.   PRODUCTO             PRECIO UD.   TOTAL\n";
        ticket += "------- -------------------- ------------ ----------\n";

        ArrayList<Producto> yaImpresos = new ArrayList<>();

        // Recorremos cada producto de la lista
        for (Producto actual : listaProductos) {

            // Si no lo hemos procesado ya
            if (yaImpresos.contains(actual) == false) {

                // Segundo for-each: contamos cuántas veces está ese producto
                int cantidad = 0;
                for (Producto producto : listaProductos) {
                    if (producto == actual) {
                        cantidad++;
                    }
                }

                double subtotal = cantidad * actual.getPrecio();

                String nombre = actual.getNombre();

                while (nombre.length() < 20) {
                    nombre += " ";
                }

                // Construimos la línea del ticket
                ticket += cantidad + "       " + nombre + " " + actual.getPrecio() + " €      " + subtotal + " €\n";

                // Marcamos como impreso
                yaImpresos.add(actual);
            }
        }


        ticket += "-----------------------------------------------------\n";
        ticket += "                               TOTAL PEDIDO: " + this.importeTotal + " €";

        return ticket;
    }


    /**
     * Obtiene el cliente que ha realizado este pedido.
     * @return El objeto Cliente asociado al pedido.
     */
    public Cliente getCliente() {
        return cliente;
    }

    /**
     * Obtiene el código único de pago del pedido a través de su pasarela.
     * @return El código de pago si está pagado, o 0 si el pago está pendiente.
     */
    public long getCodigoPago() {
        return (pago != null) ? pago.getCodigoPago() : 0;
    }

    /**
     * Obtiene el importe total acumulado del pedido basado en sus productos.
     * @return El valor total del pedido en euros.
     */
    public double getImporteTotal() {
        return importeTotal;
    }

    /**
     * Asigna o vincula una pasarela de pago específica a este pedido.
     * @param pasarelaDePago El objeto PasarelaDePago que gestionará el cobro.
     */
    public void setPago(PasarelaDePago pasarelaDePago) {
        this.pago = pasarelaDePago;
    }

    /**
     * Obtiene una copia de la lista de productos incluidos actualmente en el pedido.
     * @return Una nueva lista con los objetos Producto del pedido.
     */
    public java.util.List<Producto> getProductos() {
        return new java.util.ArrayList<>(listaProductos);
    }

}