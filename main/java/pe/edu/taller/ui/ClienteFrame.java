package pe.edu.taller.ui;

import pe.edu.taller.datos.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ClienteFrame extends JInternalFrame {
    private final Cliente cliente = new Cliente();

    private final JTextField txtId = new JTextField();
    private final JTextField txtDocumento = new JTextField();
    private final JTextField txtNombres = new JTextField();
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtDireccion = new JTextField();
    private final JTextField txtBuscar = new JTextField();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Documento", "Nombres", "Teléfono", "Dirección"}, 0
    );
    private final JTable tabla = new JTable(modelo);

    public ClienteFrame() {
        super("Gestión de clientes", true, true, true, true);
        setSize(850, 480);
        construir();
        cargarTabla(cliente.listar());
    }

    private void construir() {
        txtId.setEditable(false);

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos del cliente"));

        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Documento:")); form.add(txtDocumento);
        form.add(new JLabel("Nombres:")); form.add(txtNombres);
        form.add(new JLabel("Teléfono:")); form.add(txtTelefono);
        form.add(new JLabel("Dirección:")); form.add(txtDireccion);
        form.add(new JLabel("")); form.add(new JLabel(""));

        JButton btnNuevo = UiUtil.boton("Nuevo");
        JButton btnGuardar = UiUtil.boton("Guardar");
        JButton btnModificar = UiUtil.boton("Modificar");
        JButton btnEliminar = UiUtil.boton("Desactivar");
        JButton btnBuscar = UiUtil.boton("Buscar");

        btnNuevo.addActionListener(e -> limpiar());
        btnGuardar.addActionListener(e -> guardar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnBuscar.addActionListener(e -> cargarTabla(cliente.buscar(txtBuscar.getText())));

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

    private pe.edu.taller.model.Cliente leerFormulario() {
        pe.edu.taller.model.Cliente c = new pe.edu.taller.model.Cliente();
        if (!txtId.getText().isBlank()) c.setIdCliente(Integer.parseInt(txtId.getText()));
        c.setDocumento(txtDocumento.getText().trim());
        c.setNombres(txtNombres.getText().trim());
        c.setTelefono(txtTelefono.getText().trim());
        c.setDireccion(txtDireccion.getText().trim());
        c.setActivo(true);
        return c;
    }

    private void guardar() {
        try {
            cliente.registrar(leerFormulario());
            UiUtil.info(this, "Cliente registrado.");
            limpiar();
            cargarTabla(cliente.listar());
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    private void modificar() {
        try {
            if (txtId.getText().isBlank()) throw new IllegalArgumentException("Seleccione un cliente.");
            cliente.modificar(leerFormulario());
            UiUtil.info(this, "Cliente modificado.");
            limpiar();
            cargarTabla(cliente.listar());
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    private void eliminar() {
        try {
            if (txtId.getText().isBlank()) throw new IllegalArgumentException("Seleccione un cliente.");
            cliente.eliminar(Integer.parseInt(txtId.getText()));
            UiUtil.info(this, "Cliente desactivado.");
            limpiar();
            cargarTabla(cliente.listar());
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    private void cargarTabla(List<pe.edu.taller.model.Cliente> clientes) {
        modelo.setRowCount(0);
        for (pe.edu.taller.model.Cliente c : clientes) {
            modelo.addRow(new Object[]{
                    c.getIdCliente(), c.getDocumento(), c.getNombres(), c.getTelefono(), c.getDireccion()
            });
        }
    }

    private void seleccionarFila() {
        if (tabla.getSelectedRow() < 0) return;
        int row = tabla.getSelectedRow();
        txtId.setText(modelo.getValueAt(row, 0).toString());
        txtDocumento.setText(modelo.getValueAt(row, 1).toString());
        txtNombres.setText(modelo.getValueAt(row, 2).toString());
        txtTelefono.setText(modelo.getValueAt(row, 3) == null ? "" : modelo.getValueAt(row, 3).toString());
        txtDireccion.setText(modelo.getValueAt(row, 4) == null ? "" : modelo.getValueAt(row, 4).toString());
    }

    private void limpiar() {
        txtId.setText("");
        txtDocumento.setText("");
        txtNombres.setText("");
        txtTelefono.setText("");
        txtDireccion.setText("");
        tabla.clearSelection();
    }
}
