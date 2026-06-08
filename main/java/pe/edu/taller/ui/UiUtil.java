package pe.edu.taller.ui;

import javax.swing.*;
import java.awt.*;

public class UiUtil {
    private UiUtil() {}

    public static JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setFocusPainted(false);
        return b;
    }

    public static void error(Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static double leerDouble(String texto, String campo) {
        try {
            double v = Double.parseDouble(texto.trim());
            if (v < 0) throw new NumberFormatException();
            return v;
        } catch (Exception e) {
            throw new IllegalArgumentException("Valor inválido en " + campo + ".");
        }
    }

    public static int leerEntero(String texto, String campo) {
        try {
            int v = Integer.parseInt(texto.trim());
            if (v <= 0) throw new NumberFormatException();
            return v;
        } catch (Exception e) {
            throw new IllegalArgumentException("Valor inválido en " + campo + ".");
        }
    }
}
