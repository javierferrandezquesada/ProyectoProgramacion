import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasarelaDePagoTest {

    @Test
    void testPagarEfectivo() {
        PasarelaDePago pasarela = new PasarelaDePago(50.0);

        // Entrada: 50.00 -> Pago aceptado
        pasarela.pagarEfectivo(50.00);
        assertNotEquals(0, pasarela.getCodigoPago());

        // Entrada: 5.00 (Insuficiente) -> Código 0
        PasarelaDePago pasarela2 = new PasarelaDePago(100.0);
        pasarela2.pagarEfectivo(5.00);
        assertEquals(0, pasarela2.getCodigoPago());
    }

    @Test
    void testPagarTarjeta() {
        PasarelaDePago pasarela = new PasarelaDePago(20.0);
        // Entrada: Número válido según Algoritmo de Luhn en tu Utils
        pasarela.pagarTarjeta("49927398716");
        // Nota: El resultado dependerá de si el número cumple suma % 10 == 0
    }
}