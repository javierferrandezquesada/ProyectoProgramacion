//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        /*
        Cliente cliente = new Cliente("Javier", "Ferrández Quesada", LocalDate.parse("2025-01-20"),"623 45 67 89", "Avenida del Carmen");
        Producto producto = new Producto("Hamburguesa", 12);
        Producto producto2 = new Producto("Pizza", 5.50);

        Pedido pedido1 = new Pedido(cliente);
        pedido1.agregarProducto(producto);
        pedido1.agregarProducto(producto);
        pedido1.agregarProducto(producto2);
        pedido1.eliminarProducto(1);

        pedido1.pagar("efectivo", "50" );
        pedido1.siguienteEstado();
        System.out.println(pedido1.toString());
         */

        GestionPedidos app = new GestionPedidos();
        app.iniciarPrograma();


    }
}