public class PasarelaDePago {

    private double importe;
    private long codigoPago;

    public PasarelaDePago(double importe) {
        this.importe = Math.round(importe * 100.0) / 100.0;
        this.codigoPago = 0;
    }

    private void confirmarPago() {
        // Ponemos el importe a 0 porque ya se ha cobrado la deuda
        this.importe = 0;

        // Generamos un codigo único con la fecha actual, esta es la función para LocalDate
        // Ya que Date esta deprecated
        this.codigoPago = System.currentTimeMillis();
    }

    public void pagarEfectivo(double entrega) {
        if (entrega >= this.importe) {
            double cambio = entrega - this.importe;
            Utils.desglosarCambio(cambio);
            confirmarPago();
        } else {
            System.out.println("Dinero insuficiente.");
        }
    }

    public void pagarTarjeta(String numero) {
        String limpia = Utils.limpiarCadena(numero);
        if (limpia.length() == 16 && Utils.esTarjetaValida(limpia)) {
            System.out.println("Tarjeta aceptada.");
            confirmarPago();
        } else {
            System.out.println("Tarjeta no válida.");
        }
    }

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
        }
    }

    public long getCodigoPago() {
        return codigoPago;
    }
}

