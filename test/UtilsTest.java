import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UtilsTest {

    @Test
    void testLimpiarCadena() {
        // Valores de entrada del Excel -> Resultados esperados
        assertEquals("766285633", Utils.limpiarCadena("766 28 56 33"));
        assertEquals("666554433", Utils.limpiarCadena("666-55-44-33"));
        assertEquals("20201220", Utils.limpiarCadena("2020/12/20"));
        assertEquals("766285633", Utils.limpiarCadena("766 28-56/33"));
        assertEquals("", Utils.limpiarCadena(null));
        assertEquals("", Utils.limpiarCadena(""));
        assertEquals("ABC123", Utils.limpiarCadena("ABC 123"));
        assertEquals("123.456", Utils.limpiarCadena("123.456"));
        assertEquals("766285633", Utils.limpiarCadena(" 766 28 56 33 "));
    }

    @Test
    void testEsTelefonoValido() {
        // Valores de entrada (String) -> Resultado (Boolean)
        assertTrue(Utils.esTelefonoValido("766 28 56 33"));
        assertTrue(Utils.esTelefonoValido("612 34 56 78"));
        assertFalse(Utils.esTelefonoValido("91234567"));    // Longitud 8
        assertFalse(Utils.esTelefonoValido("6123456789"));  // Longitud 10
        assertFalse(Utils.esTelefonoValido("612-34a-567")); // Contiene letras
        assertFalse(Utils.esTelefonoValido(null));          // Nulo
        assertFalse(Utils.esTelefonoValido("512345678"));   // Empieza por 5
    }
}