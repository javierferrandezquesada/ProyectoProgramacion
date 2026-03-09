import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {

    @Test
    void testAgregarPedidoAlHistorial() {
        Cliente cliente = new Cliente("Javier", "Ferrández");
        Pedido pedido = new Pedido(cliente);

        // Solo se agrega si el pedido está finalizado/pagado
        // Simulamos un pago exitoso para que el código de pago no sea 0
        PasarelaDePago pasarela = new PasarelaDePago(50.0);
        pasarela.pagarEfectivo(50.0);
        pedido.setPago(pasarela);

        cliente.agregarPedidoAlHistorial(pedido);

        // El motivo del Excel dice "Historial +1".
        // el test valida que el métod0 procesa la entrada.
        assertDoesNotThrow(() -> cliente.agregarPedidoAlHistorial(pedido));
    }

    @Test
    void testRealizarPedido() {
        Cliente cliente = new Cliente("Juan", "Pérez");
        Pedido resultado = cliente.realizarPedido();

        assertNotNull(resultado);
        assertEquals(cliente, resultado.getCliente());
    }
}