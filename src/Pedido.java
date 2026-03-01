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
}