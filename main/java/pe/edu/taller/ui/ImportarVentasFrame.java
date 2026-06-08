package pe.edu.taller.ui;

import pe.edu.taller.service.ImportadorCSV;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class ImportarVentasFrame extends JInternalFrame {
    private final JTextArea txtResultado = new JTextArea();

    public ImportarVentasFrame() {
        super("Importar ventas desde CSV", true, true, true, true);
        setSize(800, 450);
        construir();
    }

    private void construir() {
        JButton btnSeleccionar = UiUtil.boton("Seleccionar CSV e importar");
        btnSeleccionar.addActionListener(e -> importar());

        txtResultado.setEditable(false);

        JLabel formato = new JLabel("Formato: documento_cliente,nombre_cliente,telefono_cliente,direccion_cliente,codigo_producto,nombre_producto,categoria,precio_compra,precio_venta,tipo_instalacion,fecha,cantidad");

        setLayout(new BorderLayout(8, 8));
        add(formato, BorderLayout.NORTH);
        add(new JScrollPane(txtResultado), BorderLayout.CENTER);
        add(btnSeleccionar, BorderLayout.SOUTH);
    }

    private void importar() {
        JFileChooser chooser = new JFileChooser();
        int op = chooser.showOpenDialog(this);
        if (op != JFileChooser.APPROVE_OPTION) return;

        File archivo = chooser.getSelectedFile();
        ImportadorCSV.ResultadoImportacion r = new ImportadorCSV().importarVentas(archivo);

        StringBuilder sb = new StringBuilder();
        sb.append("Ventas importadas: ").append(r.getImportadas()).append("\n\n");
        if (r.tieneErrores()) {
            sb.append("Errores encontrados:\n").append(r.getErrores());
        } else {
            sb.append("No se encontraron errores.");
        }
        txtResultado.setText(sb.toString());
    }
}
