import java.time.LocalDateTime;
import java.util.ArrayList;

public class Pedido {
    private Cliente cliente;
    private LocalDateTime fechaHora;
    private ArrayList<Producto> listaProductos = new ArrayList<>();
    private double importeTotal;
    private PasarelaDePago pago;
    private String estado = "PENDIENTE";

    public Pedido(Cliente cliente) {
        this.cliente = cliente;
        this.fechaHora = LocalDateTime.now();
    }

    public void agregarProducto(Producto producto) {
        // Solo permite agregar si no está pagado
        if (pago == null || pago.getCodigoPago() == 0) {
            listaProductos.add(producto);
            this.importeTotal = this.importeTotal + producto.getPrecio();
        }
    }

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

    public void pagar(String tipoDePago, String datoParaValidar) {

        // Si ya está pagado, no hacemos nada y avisamos
        if (this.pago != null && this.pago.getCodigoPago() != 0) {
            System.out.println("Este pedido ya ha sido pagado.");
            return;
        }

        // Creamos el objeto pasarela pasando el importe acumulado hasta ahora.
        this.pago = new PasarelaDePago(this.importeTotal);

        // Procesamos el tipo de pago elegido
        // creación del objeto de la Pasarela con el importe total acumulado
        // si el cliente añade productos antes de pagar, la pasarela siempre tendrá el precio actualizado."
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
        }
    }

    public long getCodigoPago() {
        return (pago != null) ? pago.getCodigoPago() : 0;
    }
}