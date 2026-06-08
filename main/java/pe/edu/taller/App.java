package pe.edu.taller;

import pe.edu.taller.datos.ConexionBD;
import pe.edu.taller.ui.LoginFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ConexionBD.probarConexion();
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                new LoginFrame().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar a SQL Server.\n\n" +
                        "Primero ejecuta el script sql/schema_sql_server.sql y revisa usuario/contraseña en ConexionBD.java.\n\n" +
                        "Detalle: " + e.getMessage(),
                        "Error de conexión", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
