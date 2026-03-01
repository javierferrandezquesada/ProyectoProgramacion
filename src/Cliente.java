import java.time.LocalDate;
import java.util.ArrayList;

public class Cliente {

    private String nombre;
    private String apellidos;
    private LocalDate fechaDeAlta;
    private String telefono;
    private String direccion;

    public Cliente(String nombre, String apellidos, String telefono, String direccion) {
        this.nombre = nombre.toLowerCase();
        this.apellidos = apellidos.toUpperCase();
        this.fechaDeAlta = LocalDate.now();
        this.telefono = telefono;
        this.direccion = direccion;
    }
}