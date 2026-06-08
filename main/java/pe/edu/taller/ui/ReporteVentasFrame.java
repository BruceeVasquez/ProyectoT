package pe.edu.taller.ui;

import pe.edu.taller.model.ResumenProducto;
import pe.edu.taller.service.AnalizadorVentas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReporteVentasFrame extends JInternalFrame {
    private final AnalizadorVentas analizadorVentas = new AnalizadorVentas();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Código", "Producto", "Categoría", "Cantidad vendida", "N° ventas", "Ingresos", "Ganancia estimada"}, 0
    );
    private final JTable tabla = new JTable(modelo);

    public ReporteVentasFrame() {
        super("Reporte de ventas por producto", true, true, true, true);
        setSize(950, 520);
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
        for (ResumenProducto r : analizadorVentas.generarResumenPorProducto()) {
            modelo.addRow(new Object[]{
                    r.getProducto().getCodigo(),
                    r.getProducto().getNombre(),
                    r.getProducto().getCategoria(),
                    r.getCantidadVendida(),
                    r.getNumeroVentas(),
                    String.format("%.2f", r.getIngresos()),
                    String.format("%.2f", r.getGananciaEstimada())
            });
        }
    }
}
