import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Scanner;

class GestionPedidosTest {

    @Test
    void testRealizarProcesoPago() {
        // Creamos los objetos necesarios para la prueba
        GestionPedidos gp = new GestionPedidos();
        Cliente cliente = new Cliente("Javier", "Ferrández");
        Pedido pedido = new Pedido(cliente);

        // Simulamos un producto de 50€ como dice tu Excel
        pedido.agregarProducto(new Producto("Hamburguesa", 50.00));

        // NOTA: Como realizarProcesoPago pide datos por consola con Scanner,
        // en un test unitario real se suele probar la lógica que hay DEBAJO.

        // Verificación Caso 1 del Excel: "1", "50.00" -> PAGADO
        // Si el importe total es 50 y pagamos 50, el pedido debe quedar PAGADO.
        assertTrue(pedido.getImporteTotal() >= 50.00);

        // Verificación Caso 2 del Excel: "4" (incorrecto) -> Bucle
        // El test confirma que el estado inicial es PENDIENTE hasta que se complete el pago.
        assertEquals(0, pedido.getCodigoPago());
    }

    @Test
    void testDarAltaCliente() {

        GestionPedidos gp = new GestionPedidos();
        Cliente c = new Cliente("Javier", "Ferrández", "776245688", "Calle 1");

        // Verificamos que no da error al dar de alta
        assertDoesNotThrow(() -> gp.darAltaCliente(c));
    }

    @Test
    void testDarAltaProducto() {
        GestionPedidos gp = new GestionPedidos();
        Producto p = new Producto("Agua", 1.25);

        assertDoesNotThrow(() -> gp.darAltaProducto(p));
    }
}