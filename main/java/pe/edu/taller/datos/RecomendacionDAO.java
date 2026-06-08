package pe.edu.taller.datos;

import pe.edu.taller.model.RecomendacionPrecio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

public class RecomendacionDAO {
    public boolean registrar(RecomendacionPrecio r) {
        String sql = """
                INSERT INTO recomendaciones(id_producto, precio_actual, precio_recomendado, motivo, fecha_recomendacion)
                VALUES(?, ?, ?, ?, ?)
                """;
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, r.getProducto().getIdProducto());
            ps.setDouble(2, r.getPrecioActual());
            ps.setDouble(3, r.getPrecioRecomendado());
            ps.setString(4, r.getMotivo());
            ps.setTimestamp(5, Timestamp.valueOf(r.getFechaRecomendacion()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar recomendación: " + e.getMessage(), e);
        }
    }
}
