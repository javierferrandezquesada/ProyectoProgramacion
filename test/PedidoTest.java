import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PedidoTest {
    Pedido pedido;
    Producto p1;

    @BeforeEach
    void setUp() {
        pedido = new Pedido(new Cliente("Test", "User"));
        p1 = new Producto("Pizza", 10.00);
    }

    @Test
    void testAgregarProducto() {
        // Entradas de importes del Excel: 45.50, 8.44, 1234.56, 0.01
        pedido.agregarProducto(new Producto("A", 45.50));
        assertEquals(45.50, pedido.getImporteTotal());

        pedido.agregarProducto(new Producto("B", 8.44));
        assertEquals(53.94, pedido.getImporteTotal());
    }

    @Test
    void testEliminarProducto() {
        pedido.agregarProducto(p1); // Posicion 0

        // Entrada: Posicion 0 -> Salida: Importe resta el precio
        pedido.eliminarProducto(0);
        assertEquals(0.0, pedido.getImporteTotal());

        // Entrada: Posición no existe (Ej: 10) -> Salida: Error/No cambia
        pedido.agregarProducto(p1);
        pedido.eliminarProducto(10);
        assertEquals(10.0, pedido.getImporteTotal());
    }

    @Test
    void testPagar() {
        pedido.agregarProducto(new Producto("C", 50.00));

        // Entrada: EFECTIVO, 50.00 -> Estado: PAGADO
        pedido.pagar("EFECTIVO", "50.00");
        assertNotEquals(0, pedido.getCodigoPago());

        // Entrada: Pedido ya pagado -> Aviso
        pedido.pagar("TARJETA", "1234");
        // No debería cambiar el código de pago original
    }

    @Test
    void testToString() {
        // Entrada: Lista vacía
        assertTrue(pedido.toString().contains("TOTAL PEDIDO: 0.0 €"));

        // Entrada: 1 producto
        pedido.agregarProducto(p1);
        assertTrue(pedido.toString().contains("PIZZA"));
        assertTrue(pedido.toString().contains("10.0 €"));
    }
}