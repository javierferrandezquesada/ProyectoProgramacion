import java.io.Serializable;

/**
 * Simula una pasarela de pagos que valida diferentes métodos de pago y
 * genera códigos de pago basados en el tiempo del momento en el que se hace el pedido.
 * @author Javier Ferrández
 * @version 1.4
 */

public class PasarelaDePago implements Serializable {

    // Atributo para que no me de más errores de carga por el serialVersionUID
    private static final long serialVersionUID = 1L;

    private double importe;
    private long codigoPago;

    /**
     * Crea una nueva pasarela para un importe específico.
     * @param importe Cantidad que se debe cobrar en el pedido.
     */
    public PasarelaDePago(double importe) {
        // Redondea el importe a dos decimales
        // Si el cliente mete mas de dos decimales, se redondea a dos decimales
        this.importe = Math.round(importe * 100.0) / 100.0;
        this.codigoPago = 0;
    }


    /**
     * Finaliza la transacción de forma interna.
     * Pone el importe pendiente a cero y genera un código de pago único
     * basado en el tiempo actual del sistema (System.currentTimeMillis).
     */
    private void confirmarPago() {
        // Ponemos el importe a 0 porque ya se ha cobrado la deuda
        this.importe = 0;

        // Generamos un codigo único con la fecha actual, esta es la función para LocalDate
        // Ya que Date esta deprecated
        this.codigoPago = System.currentTimeMillis();
    }


    /**
     * Procesa el pago en efectivo.
     * Verifica que la cantidad entregada sea igual o superior al importe del pedido.
     * @param entrega Cantidad de dinero físico aportada por el cliente.
     */
    public void pagarEfectivo(double entrega) {
        if (entrega >= this.importe) {
            double cambio = entrega - this.importe;
            Utils.desglosarCambio(cambio);
            confirmarPago();
        } else {
            System.out.println("Dinero insuficiente.");
        }
    }


    /**
     * Valida y procesa el cobro mediante tarjeta de crédito.
     * Limpia la cadena de caracteres extraños, comprueba que tenga 16 dígitos
     * y aplica el algoritmo de validación
     * @param numero String con el número de la tarjeta.
     */
    public void pagarTarjeta(String numero) {
        String limpia = Utils.limpiarCadena(numero);
        if (limpia.length() == 16 && Utils.esTarjetaValida(limpia)) {
            System.out.println("Tarjeta aceptada.");
            confirmarPago();
        } else {
            System.out.println("Tarjeta no válida.");
        }
    }


    /**
     * Valida y procesa el cobro mediante cuenta bancaria (20 dígitos).
     * El métod0 extrae los bloques correspondientes y verifica que los
     * dígitos de control (posiciones 9 y 10) coincidan con el cálculo
     * de los algoritmos
     * @param cuenta String de 20 dígitos que representa la cuenta bancaria.
     */
    public void pagarCuenta(String cuenta) {
        String limpia = Utils.limpiarCadena(cuenta);
        if (limpia.length() == 20) {
            // Lógica de los dos dígitos de control
            String entidadOficina = limpia.substring(0, 8);
            int digitoControl1 = Utils.calcularDigitoControl("00" + entidadOficina);
            int digitoControl2 = Utils.calcularDigitoControl(limpia.substring(10));

            String digitoControlCalculado = "" + digitoControl1 + digitoControl2;
            String digitoControlReal = limpia.substring(8, 10);

            if (digitoControlCalculado.equals(digitoControlReal)) {
                System.out.println("Cuenta bancaria correcta.");
                confirmarPago();
            } else {
                System.out.println("Dígitos de control de cuenta erróneos.");
            }
        } else {
            System.out.println("El numero de cuenta no es válido, no tiene 20 números");
        }
    }

    /**
     * Obtiene el código único de pago generado para la transacción.
     * @return El código de pago (timestamp) si la transacción finalizó con éxito, o 0 si no se ha pagado.
     */
    public long getCodigoPago() {
        return codigoPago;
    }
}

