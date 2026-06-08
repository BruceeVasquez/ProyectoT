package pe.edu.taller.ui;

import pe.edu.taller.model.Usuario;

import javax.swing.*;

public class MainFrame extends JFrame {
    private final JDesktopPane desktop = new JDesktopPane();
    private final Usuario usuario;

    public MainFrame(Usuario usuario) {
        this.usuario = usuario;
        setTitle("Sistema de Recomendación de Precios - Usuario: " + usuario.getNombre());
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        construirMenu();
        setContentPane(desktop);
    }

    private void construirMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu menuMantenimiento = new JMenu("Mantenimiento");

        JMenuItem itemClientes = new JMenuItem("Clientes");
        itemClientes.addActionListener(e -> abrir(new ClienteFrame()));

        JMenuItem itemProductos = new JMenuItem("Productos");
        itemProductos.addActionListener(e -> abrir(new ProductoFrame()));

        menuMantenimiento.add(itemClientes);
        menuMantenimiento.add(itemProductos);

        JMenu menuVentas = new JMenu("Ventas");
        JMenuItem itemRegistrarVenta = new JMenuItem("Registrar venta");
        itemRegistrarVenta.addActionListener(e -> abrir(new VentaFrame()));
        JMenuItem itemImportar = new JMenuItem("Importar ventas CSV");
        itemImportar.addActionListener(e -> abrir(new ImportarVentasFrame()));
        JMenuItem itemHistorial = new JMenuItem("Historial de ventas");
        itemHistorial.addActionListener(e -> abrir(new HistorialVentasFrame()));
        menuVentas.add(itemRegistrarVenta);
        menuVentas.add(itemImportar);
        menuVentas.add(itemHistorial);

        JMenu menuAnalisis = new JMenu("Análisis");
        JMenuItem itemResumen = new JMenuItem("Reporte de ventas por producto");
        itemResumen.addActionListener(e -> abrir(new ReporteVentasFrame()));
        JMenuItem itemRecomendar = new JMenuItem("Recomendación de precios");
        itemRecomendar.addActionListener(e -> abrir(new RecomendacionFrame()));
        menuAnalisis.add(itemResumen);
        menuAnalisis.add(itemRecomendar);

        JMenu menuSesion = new JMenu("Sesión");
        JMenuItem itemSalir = new JMenuItem("Cerrar sesión");
        itemSalir.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        menuSesion.add(itemSalir);

        barra.add(menuMantenimiento);
        barra.add(menuVentas);
        barra.add(menuAnalisis);
        barra.add(menuSesion);
        setJMenuBar(barra);
    }

    private void abrir(JInternalFrame frame) {
        desktop.add(frame);
        frame.setVisible(true);
        try {
            frame.setSelected(true);
        } catch (Exception ignored) {}
    }
}
