public class Producto {
    private String nombre;
    private double precio;

    public Producto(String nombreRecibido, double precioRecibido) {
        this.nombre = nombreRecibido.toUpperCase();

        if (precioRecibido >= 0) {
            this.precio = precioRecibido;
        } else {
            this.precio = 0;
        }
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }
}