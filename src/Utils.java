
/**
 * Clase en la que tenemos métodos que llamaremos posteriormente para la limpieza de datos,
 * validación de teléfonos, tarjetas y cuentas bancarias, y el desglose del cambio.
 * @author Javier Ferrández
 * @version 1.0
 */

public class Utils {

    /**
     * Elimina barras, guiones y espacios para limpiar el String.
     * @param cadena El String a limpiar.
     * @return El String resultante ya limpio.
     */
    public static String limpiarCadena(String cadena) {
        if (cadena == null) {
            return "";
        }
        return cadena.replace(" ", "").replace("/", "").replace("-", "");
    }

    /**
     * Verifica si el teléfono es válido (9 dígito y que empiece por 6, 7, 8 o 9).
     * @param telefono String con el teléfono a validar.
     * @return true si el teléfono es válido, false si no lo es.
     */
    public static boolean esTelefonoValido(String telefono) {
        // Usamos el métod0 limpiarCadena para obtener la cadena pura
        String limpio = limpiarCadena(telefono);

        // Comprobar longitud exacta de 9
        if (limpio.length() != 9) {
            return false;
        }

        // Comprobar primer dígito (6, 7, 8 o 9)
        char primerDigito = limpio.charAt(0);
        if (primerDigito != '6' && primerDigito != '7' && primerDigito != '8' && primerDigito != '9') {
            return false;
        }

        // Comprobar que todos sean números
        for (int i = 0; i < limpio.length(); i++) {
            char caracter = limpio.charAt(i);

            if (caracter < '0' || caracter > '9') {
                return false;
            }
        }

        return true;
    }



    /**
     * Algoritmo para calcular el dígito de control de una cuenta bancaria.
     * @param codigo Bloque numérico de la cuenta utilizado para el cálculo.
     * @return El dígito de control resultante (0-9).
     */
    public static int calcularDigitoControl(String codigo) {
        int sumaProductos = 0;
        int factorActual = 1;

        for (int i = 0; i < 10; i++) {
            int digito = codigo.charAt(i) - '0';
            sumaProductos += (digito * factorActual);
            factorActual = (factorActual * 2) % 11;
        }

        int resto = sumaProductos % 11;
        int digitoControl = 11 - resto;

        if (digitoControl == 10){
            return 1;
        }
        if (digitoControl == 11){
            return 0;
        }
        return digitoControl;
    }



    /**
     * Valida un número de tarjeta de crédito
     * @param numTarjeta Cadena de 16 dígitos de la tarjeta.
     * @return true si es válida.
     */
    public static boolean esTarjetaValida(String numTarjeta) {
        int suma = 0;
        for (int i = 0; i < numTarjeta.length(); i++) {
            int digitoActual = numTarjeta.charAt(i) - '0';
            if (i % 2 == 0) { // Posiciones pares
                int digitoDoble = digitoActual * 2;
                suma += (digitoDoble >= 9) ? (digitoDoble - 9) : digitoDoble;
            } else { // Posiciones impares
                suma += digitoActual;
            }
        }
        return (suma % 10 == 0 && suma <= 150);
    }



    /**
     * Muestra por consola el desglose detallado de billetes y monedas para una
     * cantidad dada.
     * @param cambio Cantidad decimal a devolver al cliente.
     */
    public static void desglosarCambio(double cambio) {
        System.out.println("\n--- SU CAMBIO ---");
        int centimos = (int) Math.round(cambio * 100);

        int[] valores = {5000, 2000, 1000, 500, 200, 100, 50, 20, 10, 5, 2, 1};
        String[] nombres = {"50€", "20€", "10€", "5€", "2€", "1€", "50c", "20c", "10c", "5c", "2c", "1c"};

        for (int i = 0; i < valores.length; i++) {
            if (centimos >= valores[i]) {
                // Para saber cuantos billetes se debe entregar de un valor
                // Ej: 700 / 500 = 1, si tienes 700 debes entregar un billete de 500 y seguir
                int cantidad = centimos / valores[i];
                System.out.println(cantidad + " de " + nombres[i]);
                // Sacamos el sobrante para seguir
                centimos %= valores[i];
            }
        }
    }

}