package pe.edu.taller.ui;

import pe.edu.taller.datos.UsuarioDAO;
import pe.edu.taller.model.Usuario;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField txtUsuario = new JTextField("admin", 18);
    private final JPasswordField txtClave = new JPasswordField("admin123", 18);
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public LoginFrame() {
        setTitle("Inicio de sesión");
        setSize(360, 220);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        construir();
    }

    private void construir() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("Sistema de Recomendación de Precios", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 15));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titulo, gbc);

        gbc.gridwidth = 1; gbc.gridy++;
        panel.add(new JLabel("Usuario:"), gbc);
        gbc.gridx = 1;
        panel.add(txtUsuario, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        panel.add(txtClave, gbc);

        JButton btnIngresar = UiUtil.boton("Ingresar");
        btnIngresar.addActionListener(e -> ingresar());

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        panel.add(btnIngresar, gbc);

        setContentPane(panel);
    }

    private void ingresar() {
        String usuario = txtUsuario.getText();
        String clave = new String(txtClave.getPassword());

        Usuario u = usuarioDAO.autenticar(usuario, clave);
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.");
            return;
        }

        new MainFrame(u).setVisible(true);
        dispose();
    }
}
