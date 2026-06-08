package pe.edu.taller.ui;

import pe.edu.taller.datos.Cliente;
import pe.edu.taller.datos.ProductoDAO;
import pe.edu.taller.datos.VentaDAO;
import pe.edu.taller.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class VentaFrame extends JInternalFrame {
    private final Cliente cliente = new Cliente();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();

    private final JComboBox<pe.edu.taller.model.Cliente> cboCliente = new JComboBox<>();
    private final JComboBox<Producto> cboProducto = new JComboBox<>();
    private final JTextField txtFecha = new JTextField(LocalDate.now().toString());
    private final JTextField txtCantidad = new JTextField();
    private final JTextField txtPrecio = new JTextField();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Producto", "Cantidad", "Precio unitario", "Subtotal"}, 0
    );
    private final JTable tabla = new JTable(modelo);
    private Venta ventaActual = new Venta();

    public VentaFrame() {
        super("Registrar venta", true, true, true, true);
        setSize(900, 520);
        construir();
        cargarClientes();
        cargarProductos();
    }

    private void construir() {
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos de venta"));

        form.add(new JLabel("Cliente:")); form.add(cboCliente);
        form.add(new JLabel("Fecha yyyy-mm-dd:")); form.add(txtFecha);
        form.add(new JLabel("Producto:")); form.add(cboProducto);
        form.add(new JLabel("Cantidad:")); form.add(txtCantidad);
        form.add(new JLabel("Precio unitario:")); form.add(txtPrecio);
        form.add(new JLabel("")); form.add(new JLabel(""));

        cboProducto.addActionListener(e -> {
            Producto p = (Producto) cboProducto.getSelectedItem();
            if (p != null) txtPrecio.setText(String.valueOf(p.getPrecioVenta()));
        });

        JButton btnAgregar = UiUtil.boton("Agregar producto");
        JButton btnGuardar = UiUtil.boton("Guardar venta");
        JButton btnLimpiar = UiUtil.boton("Limpiar");

        btnAgregar.addActionListener(e -> agregarDetalle());
        btnGuardar.addActionListener(e -> guardarVenta());
        btnLimpiar.addActionListener(e -> limpiar());

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(btnAgregar);
        acciones.add(btnGuardar);
        acciones.add(btnLimpiar);

        setLayout(new BorderLayout(8, 8));
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(acciones, BorderLayout.SOUTH);
    }

    private void cargarClientes() {
        cboCliente.removeAllItems();
        for (pe.edu.taller.model.Cliente c : cliente.listar()) {
            cboCliente.addItem(c);
        }
    }

    private void cargarProductos() {
        cboProducto.removeAllItems();
        for (Producto p : productoDAO.listar()) {
            cboProducto.addItem(p);
        }
    }

    private void agregarDetalle() {
        try {
            Producto p = (Producto) cboProducto.getSelectedItem();
            if (p == null) throw new IllegalArgumentException("Debe seleccionar un producto.");
            int cantidad = UiUtil.leerEntero(txtCantidad.getText(), "cantidad");
            double precio = UiUtil.leerDouble(txtPrecio.getText(), "precio unitario");

            DetalleVenta d = new DetalleVenta(p, cantidad, precio);
            ventaActual.agregarDetalle(d);
            modelo.addRow(new Object[]{p.getNombre(), cantidad, precio, d.getSubtotal()});
            txtCantidad.setText("");
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    private void guardarVenta() {
        try {
            pe.edu.taller.model.Cliente cliente = (pe.edu.taller.model.Cliente) cboCliente.getSelectedItem();
            if (cliente == null) throw new IllegalArgumentException("Debe seleccionar un cliente.");

            ventaActual.setCliente(cliente);
            ventaActual.setFecha(LocalDate.parse(txtFecha.getText().trim()));
            ventaDAO.registrar(ventaActual);
            UiUtil.info(this, "Venta registrada. Total: S/ " + String.format("%.2f", ventaActual.getTotal()));
            limpiar();
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    private void limpiar() {
        ventaActual = new Venta();
        modelo.setRowCount(0);
        txtFecha.setText(LocalDate.now().toString());
        txtCantidad.setText("");
        Producto p = (Producto) cboProducto.getSelectedItem();
        txtPrecio.setText(p != null ? String.valueOf(p.getPrecioVenta()) : "");
    }
}
