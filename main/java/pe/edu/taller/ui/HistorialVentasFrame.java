package pe.edu.taller.ui;

import pe.edu.taller.datos.VentaDAO;
import pe.edu.taller.model.DetalleVenta;
import pe.edu.taller.model.Venta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HistorialVentasFrame extends JInternalFrame {
    private final VentaDAO ventaDAO = new VentaDAO();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID Venta", "Fecha", "Documento", "Cliente", "Producto", "Cantidad", "Precio", "Subtotal"}, 0
    );
    private final JTable tabla = new JTable(modelo);

    public HistorialVentasFrame() {
        super("Historial de ventas", true, true, true, true);
        setSize(1000, 520);
        construir();
        cargar();
    }

    private void construir() {
        JButton btnActualizar = UiUtil.boton("Actualizar");
        btnActualizar.addActionListener(e -> cargar());

        setLayout(new BorderLayout());
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(btnActualizar, BorderLayout.SOUTH);
    }

    private void cargar() {
        modelo.setRowCount(0);
        for (Venta v : ventaDAO.listar()) {
            for (DetalleVenta d : v.getDetalles()) {
                modelo.addRow(new Object[]{
                        v.getIdVenta(),
                        v.getFecha(),
                        v.getCliente().getDocumento(),
                        v.getCliente().getNombres(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotal()
                });
            }
        }
    }
}
