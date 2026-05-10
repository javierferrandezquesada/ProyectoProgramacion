import java.io.Serializable;

/**
 * Representa un producto individual que puede ser añadido a un pedido.
 * Contiene el nombre y el precio.
 * @author Javier Ferrández
 * @version 1.0
 */


public class Producto implements Serializable {
    private String nombre;
    private double precio;


    /**
     * Crea un producto asegurando que el nombre esté en mayúsculas y el precio
     * no sea negativo.
     * @param nombreRecibido Nombre del artículo.
     * @param precioRecibido Valor monetario del artículo.
     */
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