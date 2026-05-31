import java.io.Serializable;

/**
 * Representa un producto individual que puede ser añadido a un pedido.
 * Contiene el nombre y el precio.
 * @author Javier Ferrández
 * @version 1.2
 */


public class Producto implements Serializable {
    // Atributo para que no me de más errores de carga por el serialVersionUID
    private static final long serialVersionUID = 1L;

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

    /**
     * Obtiene el nombre del producto en mayúsculas.
     * @return El nombre del artículo.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene el precio de venta actual del producto.
     * @return El precio del artículo en euros.
     */
    public double getPrecio() {
        return precio;
    }

    /**
     * Actualiza el precio del producto. Solo se aplicará el cambio
     * si el valor introducido es mayor o igual a cero.
     * @param nuevo El nuevo precio asignado al artículo.
     */
    public void setPrecio(double nuevo) {
        if (nuevo >= 0) this.precio = nuevo;
    }

}