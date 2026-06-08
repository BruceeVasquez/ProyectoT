package pe.edu.taller.ui;

import pe.edu.taller.datos.ProductoDAO;
import pe.edu.taller.datos.RecomendacionDAO;
import pe.edu.taller.model.Producto;
import pe.edu.taller.model.RecomendacionPrecio;
import pe.edu.taller.service.RecomendadorPrecio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RecomendacionFrame extends JInternalFrame {
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final RecomendacionDAO recomendacionDAO = new RecomendacionDAO();
    private final RecomendadorPrecio recomendador = new RecomendadorPrecio();

    private final JComboBox<Producto> cboProducto = new JComboBox<>();
    private final JTextArea txtMotivo = new JTextArea();
    private final JLabel lblResultado = new JLabel("Seleccione un producto y genere una recomendación.");
    private RecomendacionPrecio recomendacionActual;

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Código", "Producto", "Precio actual", "Precio recomendado", "Instalación"}, 0
    );
    private final JTable tabla = new JTable(modelo);

    public RecomendacionFrame() {
        super("Recomendación de precios", true, true, true, true);
        setSize(950, 570);
        construir();
        cargarProductos();
    }

    private void construir() {
        JPanel superior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        superior.add(new JLabel("Producto:"));
        cboProducto.setPreferredSize(new Dimension(320, 28));
        superior.add(cboProducto);

        JButton btnGenerar = UiUtil.boton("Generar recomendación");
        JButton btnAceptar = UiUtil.boton("Aceptar y actualizar precio");
        JButton btnReporte = UiUtil.boton("Generar reporte de todos");

        btnGenerar.addActionListener(e -> generar());
        btnAceptar.addActionListener(e -> aceptar());
        btnReporte.addActionListener(e -> generarReporte());

        superior.add(btnGenerar);
        superior.add(btnAceptar);
        superior.add(btnReporte);

        txtMotivo.setEditable(false);
        txtMotivo.setLineWrap(true);
        txtMotivo.setWrapStyleWord(true);

        JPanel centro = new JPanel(new GridLayout(2, 1));
        centro.add(new JScrollPane(txtMotivo));
        centro.add(new JScrollPane(tabla));

        lblResultado.setFont(new Font("Arial", Font.BOLD, 15));

        setLayout(new BorderLayout(8, 8));
        add(superior, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(lblResultado, BorderLayout.SOUTH);
    }

    private void cargarProductos() {
        cboProducto.removeAllItems();
        for (Producto p : productoDAO.listar()) {
            cboProducto.addItem(p);
        }
    }

    private void generar() {
        try {
            Producto p = (Producto) cboProducto.getSelectedItem();
            if (p == null) throw new IllegalArgumentException("Seleccione un producto.");
            recomendacionActual = recomendador.recomendarPrecio(p);
            recomendacionDAO.registrar(recomendacionActual);

            txtMotivo.setText(recomendacionActual.getMotivo());
            lblResultado.setText("Precio actual: S/ " + String.format("%.2f", p.getPrecioVenta())
                    + " | Precio recomendado: S/ " + String.format("%.2f", recomendacionActual.getPrecioRecomendado()));
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    private void aceptar() {
        try {
            if (recomendacionActual == null) throw new IllegalArgumentException("Primero genere una recomendación.");
            int op = JOptionPane.showConfirmDialog(this,
                    "¿Desea actualizar el precio del producto a S/ " +
                            String.format("%.2f", recomendacionActual.getPrecioRecomendado()) + "?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (op != JOptionPane.YES_OPTION) return;

            productoDAO.actualizarPrecio(
                    recomendacionActual.getProducto().getIdProducto(),
                    recomendacionActual.getPrecioRecomendado()
            );
            UiUtil.info(this, "Precio actualizado correctamente.");
            cargarProductos();
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    private void generarReporte() {
        modelo.setRowCount(0);
        for (Producto p : productoDAO.listar()) {
            RecomendacionPrecio r = recomendador.recomendarPrecio(p);
            modelo.addRow(new Object[]{
                    p.getCodigo(), p.getNombre(),
                    String.format("%.2f", p.getPrecioVenta()),
                    String.format("%.2f", r.getPrecioRecomendado()),
                    p.getTipoInstalacion()
            });
        }
    }
}
