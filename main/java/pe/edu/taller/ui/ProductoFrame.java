package pe.edu.taller.ui;

import pe.edu.taller.datos.ProductoDAO;
import pe.edu.taller.model.Producto;
import pe.edu.taller.model.TipoInstalacion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductoFrame extends JInternalFrame {
    private final ProductoDAO productoDAO = new ProductoDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtCodigo = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtCategoria = new JTextField();
    private final JTextField txtPrecioCompra = new JTextField();
    private final JTextField txtPrecioVenta = new JTextField();
    private final JTextField txtMargen = new JTextField();
    private final JComboBox<TipoInstalacion> cboTipo = new JComboBox<>(TipoInstalacion.values());
    private final JTextField txtBuscar = new JTextField();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Código", "Nombre", "Categoría", "P. Compra", "P. Venta", "Margen %", "Instalación"}, 0
    );
    private final JTable tabla = new JTable(modelo);

    public ProductoFrame() {
        super("Gestión de productos", true, true, true, true);
        setSize(950, 520);
        construir();
        cargarTabla(productoDAO.listar());
    }

    private void construir() {
        txtId.setEditable(false);

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos del producto"));

        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Código:")); form.add(txtCodigo);
        form.add(new JLabel("Nombre:")); form.add(txtNombre);
        form.add(new JLabel("Categoría:")); form.add(txtCategoria);
        form.add(new JLabel("Precio compra:")); form.add(txtPrecioCompra);
        form.add(new JLabel("Precio venta:")); form.add(txtPrecioVenta);
        form.add(new JLabel("Margen esperado %:")); form.add(txtMargen);
        form.add(new JLabel("Tipo instalación:")); form.add(cboTipo);

        JButton btnNuevo = UiUtil.boton("Nuevo");
        JButton btnGuardar = UiUtil.boton("Guardar");
        JButton btnModificar = UiUtil.boton("Modificar");
        JButton btnEliminar = UiUtil.boton("Desactivar");
        JButton btnBuscar = UiUtil.boton("Buscar");

        btnNuevo.addActionListener(e -> limpiar());
        btnGuardar.addActionListener(e -> guardar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnBuscar.addActionListener(e -> cargarTabla(productoDAO.buscar(txtBuscar.getText())));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(btnNuevo);
        acciones.add(btnGuardar);
        acciones.add(btnModificar);
        acciones.add(btnEliminar);
        acciones.add(new JLabel("Buscar:"));
        txtBuscar.setColumns(18);
        acciones.add(txtBuscar);
        acciones.add(btnBuscar);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> seleccionarFila());

        setLayout(new BorderLayout(8, 8));
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(acciones, BorderLayout.SOUTH);
    }

    private Producto leerFormulario() {
        Producto p = new Producto();
        if (!txtId.getText().isBlank()) p.setIdProducto(Integer.parseInt(txtId.getText()));
        p.setCodigo(txtCodigo.getText().trim());
        p.setNombre(txtNombre.getText().trim());
        p.setCategoria(txtCategoria.getText().trim());
        p.setPrecioCompra(UiUtil.leerDouble(txtPrecioCompra.getText(), "precio de compra"));
        p.setPrecioVenta(UiUtil.leerDouble(txtPrecioVenta.getText(), "precio de venta"));
        p.setMargenGananciaEsperado(UiUtil.leerDouble(txtMargen.getText(), "margen esperado"));
        p.setTipoInstalacion((TipoInstalacion) cboTipo.getSelectedItem());
        p.setActivo(true);
        return p;
    }

    private void guardar() {
        try {
            productoDAO.registrar(leerFormulario());
            UiUtil.info(this, "Producto registrado.");
            limpiar();
            cargarTabla(productoDAO.listar());
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    private void modificar() {
        try {
            if (txtId.getText().isBlank()) throw new IllegalArgumentException("Seleccione un producto.");
            productoDAO.modificar(leerFormulario());
            UiUtil.info(this, "Producto modificado.");
            limpiar();
            cargarTabla(productoDAO.listar());
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    private void eliminar() {
        try {
            if (txtId.getText().isBlank()) throw new IllegalArgumentException("Seleccione un producto.");
            productoDAO.eliminar(Integer.parseInt(txtId.getText()));
            UiUtil.info(this, "Producto desactivado.");
            limpiar();
            cargarTabla(productoDAO.listar());
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    private void cargarTabla(List<Producto> productos) {
        modelo.setRowCount(0);
        for (Producto p : productos) {
            modelo.addRow(new Object[]{
                    p.getIdProducto(), p.getCodigo(), p.getNombre(), p.getCategoria(),
                    p.getPrecioCompra(), p.getPrecioVenta(), p.getMargenGananciaEsperado(),
                    p.getTipoInstalacion()
            });
        }
    }

    private void seleccionarFila() {
        if (tabla.getSelectedRow() < 0) return;
        int row = tabla.getSelectedRow();
        txtId.setText(modelo.getValueAt(row, 0).toString());
        txtCodigo.setText(modelo.getValueAt(row, 1).toString());
        txtNombre.setText(modelo.getValueAt(row, 2).toString());
        txtCategoria.setText(modelo.getValueAt(row, 3).toString());
        txtPrecioCompra.setText(modelo.getValueAt(row, 4).toString());
        txtPrecioVenta.setText(modelo.getValueAt(row, 5).toString());
        txtMargen.setText(modelo.getValueAt(row, 6).toString());
        cboTipo.setSelectedItem(TipoInstalacion.desdeTexto(modelo.getValueAt(row, 7).toString()));
    }

    private void limpiar() {
        txtId.setText("");
        txtCodigo.setText("");
        txtNombre.setText("");
        txtCategoria.setText("");
        txtPrecioCompra.setText("");
        txtPrecioVenta.setText("");
        txtMargen.setText("");
        cboTipo.setSelectedIndex(0);
        tabla.clearSelection();
    }
}
