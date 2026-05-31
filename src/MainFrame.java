import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

/**
 * Ventana principal de la aplicación para la gestión de pedidos mediante Java Swing.
 * * @author Javier Ferrández
 * @version 1.5
 */
public class MainFrame extends JFrame {

    private final GestionPedidos servicio;
    private Pedido pedidoActual;

    private final JTabbedPane pestanas = new JTabbedPane();

    private final DefaultTableModel modeloClientes = new DefaultTableModel(new Object[]{"Nombre", "Apellidos", "Teléfono"}, 0);
    private final JTable tablaClientes = new JTable(modeloClientes);
    private final JTextField campoBuscarTelefono = new JTextField(10);

    private final DefaultTableModel modeloCatalogo = new DefaultTableModel(new Object[]{"Producto", "Precio (€)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // Al devolver false, bloqueamos la edición en todas las celdas
        }
    };
    private final JTable tablaCatalogo = new JTable(modeloCatalogo);

    private final DefaultTableModel modeloTicket = new DefaultTableModel(new Object[]{"Cant.", "Producto", "Total (€)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tablaTicket = new JTable(modeloTicket);

    private final JLabel etiquetaTotal = new JLabel("Total: 0.0 €");
    private final JLabel etiquetaClienteInfo = new JLabel("Cliente actual: Ninguno");

    /**
     * Construye la ventana principal y arranca los componentes de la interfaz.
     * * @param servicio Instancia del servicio que contiene la lógica de negocio.
     */
    public MainFrame(GestionPedidos servicio) {
        this.servicio = servicio;

        setTitle("Gestión de Pedidos");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        pestanas.addTab("Clientes", crearPestanaClientes());
        pestanas.addTab("Realizar Pedido", crearPestanaPedidos());
        add(pestanas, BorderLayout.CENTER);

        actualizarTablaClientes();
        actualizarTablaCatalogo();
    }

    /**
     * Crea y configura el panel correspondiente a la pestaña de clientes.
     * * @return JPanel configurado con el buscador y la tabla de clientes.
     */
    private JPanel crearPestanaClientes() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel panelBotones = new JPanel();
        panelBotones.add(new JLabel("Teléfono:"));
        panelBotones.add(campoBuscarTelefono);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarCliente());
        panelBotones.add(btnBuscar);

        JButton btnNuevo = new JButton("Alta Cliente");
        btnNuevo.addActionListener(e -> crearNuevoCliente());
        panelBotones.add(btnNuevo);

        panel.add(panelBotones, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaClientes), BorderLayout.CENTER);

        return panel;
    }

    /**
     * Crea y configura el panel correspondiente a la pestaña de realización de pedidos.
     * * @return JPanel configurado para gestionar el flujo de un pedido.
     */
    private JPanel crearPestanaPedidos() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel panelCabecera = new JPanel();
        JButton btnEmpezar = new JButton("1. Identificar Cliente (por Teléfono)");
        btnEmpezar.addActionListener(e -> empezarPedido());
        panelCabecera.add(btnEmpezar);
        panelCabecera.add(etiquetaClienteInfo);

        panel.add(panelCabecera, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new GridLayout(1, 2));

        JPanel panelIzquierdo = new JPanel(new BorderLayout());
        panelIzquierdo.add(new JLabel("Catálogo (Doble clic para añadir)"), BorderLayout.NORTH);
        panelIzquierdo.add(new JScrollPane(tablaCatalogo), BorderLayout.CENTER);

        tablaCatalogo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    agregarProductoAlTicket();
                }
            }
        });

        JPanel panelDerecho = new JPanel(new BorderLayout());
        panelDerecho.add(new JLabel("Ticket Actual"), BorderLayout.NORTH);
        panelDerecho.add(new JScrollPane(tablaTicket), BorderLayout.CENTER);

        panelCentro.add(panelIzquierdo);
        panelCentro.add(panelDerecho);
        panel.add(panelCentro, BorderLayout.CENTER);

        JPanel panelPie = new JPanel();
        panelPie.add(etiquetaTotal);
        JButton btnPagar = new JButton("2. Cobrar Pedido");
        btnPagar.addActionListener(e -> pagarPedido());
        panelPie.add(btnPagar);

        panel.add(panelPie, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Sincroniza la tabla de clientes visual con los datos del servicio.
     */
    private void actualizarTablaClientes() {
        modeloClientes.setRowCount(0);
        for (Cliente cliente : servicio.getClientes()) {
            modeloClientes.addRow(new Object[]{cliente.getNombre(), cliente.getApellidos(), cliente.getTelefono()});
        }
    }

    /**
     * Sincroniza la tabla del catálogo visual con los productos del servicio.
     */
    private void actualizarTablaCatalogo() {
        modeloCatalogo.setRowCount(0);
        for (Producto producto : servicio.getProductos()) {
            modeloCatalogo.addRow(new Object[]{producto.getNombre(), producto.getPrecio()});
        }
    }

    /**
     * Sincroniza el ticket visual agrupando productos repetidos y recalculando totales.
     */
    private void actualizarTablaTicket() {
        modeloTicket.setRowCount(0);
        if (pedidoActual == null) return;

        Map<Producto, Integer> contador = new HashMap<>();
        for (Producto producto : pedidoActual.getProductos()) {
            contador.put(producto, contador.getOrDefault(producto, 0) + 1);
        }

        for (Map.Entry<Producto, Integer> fila : contador.entrySet()) {
            Producto producto = fila.getKey();
            int cantidad = fila.getValue();
            double subtotal = producto.getPrecio() * cantidad;
            modeloTicket.addRow(new Object[]{cantidad, producto.getNombre(), subtotal});
        }

        etiquetaTotal.setText("Total: " + pedidoActual.getImporteTotal() + " €");
    }

    /**
     * Busca un cliente por número de teléfono y refresca la tabla con el resultado.
     */
    private void buscarCliente() {
        String telefono = campoBuscarTelefono.getText();
        Cliente cliente = servicio.getClientePorTelefono(telefono);

        modeloClientes.setRowCount(0);
        if (cliente != null) {
            modeloClientes.addRow(new Object[]{cliente.getNombre(), cliente.getApellidos(), cliente.getTelefono()});
        } else {
            JOptionPane.showMessageDialog(this, "Cliente no encontrado");
            actualizarTablaClientes();
        }
    }

    /**
     * Despliega un formulario emergente para dar de alta a un nuevo cliente.
     */
    private void crearNuevoCliente() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre:");
        String apellidos = JOptionPane.showInputDialog(this, "Apellidos:");
        String telefono = JOptionPane.showInputDialog(this, "Teléfono:");
        String direccion = JOptionPane.showInputDialog(this, "Dirección:");

        if (telefono != null && !telefono.isEmpty()) {
            try {
                Cliente nuevo = new Cliente(nombre, apellidos, telefono, direccion);
                servicio.agregarCliente(nuevo);
                actualizarTablaClientes();
                JOptionPane.showMessageDialog(this, "Cliente guardado.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    /**
     * Inicia un nuevo flujo de pedido identificando al cliente mediante su teléfono.
     */
    private void empezarPedido() {
        String telefono = JOptionPane.showInputDialog(this, "Teléfono del cliente:");
        Cliente cliente = servicio.getClientePorTelefono(telefono);

        if (cliente != null) {
            pedidoActual = cliente.realizarPedido();
            etiquetaClienteInfo.setText("Cliente actual: " + cliente.getNombre());
            actualizarTablaTicket();
        } else {
            JOptionPane.showMessageDialog(this, "Cliente no existe. Dale de alta primero.");
        }
    }

    /**
     * Agrega el producto seleccionado de la tabla catálogo al pedido en curso.
     */
    private void agregarProductoAlTicket() {
        if (pedidoActual == null) {
            JOptionPane.showMessageDialog(this, "Inicia un pedido primero.");
            return;
        }

        int fila = tablaCatalogo.getSelectedRow();
        if (fila != -1) {
            String nombreProducto = (String) modeloCatalogo.getValueAt(fila, 0);
            Producto producto = servicio.getProductoPorNombre(nombreProducto);

            if (producto != null) {
                pedidoActual.agregarProducto(producto);
                actualizarTablaTicket();
            }
        }
    }

    /**
     * Procesa el cobro en efectivo del pedido actual, vincula el pago y limpia la sesión de compra.
     */
    private void pagarPedido() {
        if (pedidoActual == null || pedidoActual.getImporteTotal() == 0) return;

        PasarelaDePago pasarela = new PasarelaDePago(pedidoActual.getImporteTotal());
        pasarela.pagarEfectivo(pedidoActual.getImporteTotal());
        pedidoActual.setPago(pasarela);

        pedidoActual.getCliente().getHistorial().add(pedidoActual);

        JOptionPane.showMessageDialog(this, "Pago completado. Total: " + pedidoActual.getImporteTotal() + "€");

        pedidoActual = null;
        etiquetaClienteInfo.setText("Cliente actual: Ninguno");
        actualizarTablaTicket();
    }
}