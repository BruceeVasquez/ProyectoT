package pe.edu.taller.datos;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Cliente {

    public boolean registrar(pe.edu.taller.model.Cliente cliente) {
        validarCliente(cliente);
        String sql = """
                INSERT INTO clientes(documento, nombres, telefono, direccion, activo)
                VALUES(?, ?, ?, ?, ?)
                """;
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cliente.getDocumento());
            ps.setString(2, cliente.getNombres());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getDireccion());
            ps.setBoolean(5, cliente.isActivo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar cliente: " + e.getMessage(), e);
        }
    }

    public boolean modificar(pe.edu.taller.model.Cliente cliente) {
        validarCliente(cliente);
        String sql = """
                UPDATE clientes SET documento=?, nombres=?, telefono=?, direccion=?, activo=?
                WHERE id_cliente=?
                """;
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cliente.getDocumento());
            ps.setString(2, cliente.getNombres());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getDireccion());
            ps.setBoolean(5, cliente.isActivo());
            ps.setInt(6, cliente.getIdCliente());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al modificar cliente: " + e.getMessage(), e);
        }
    }

    public boolean eliminar(int idCliente) {
        String sql = "UPDATE clientes SET activo = 0 WHERE id_cliente = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al desactivar cliente: " + e.getMessage(), e);
        }
    }

    public pe.edu.taller.model.Cliente buscarPorId(int idCliente) {
        String sql = "SELECT * FROM clientes WHERE id_cliente = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar cliente: " + e.getMessage(), e);
        }
        return null;
    }

    public pe.edu.taller.model.Cliente buscarPorDocumento(String documento) {
        String sql = "SELECT * FROM clientes WHERE documento = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, documento);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar cliente por documento: " + e.getMessage(), e);
        }
        return null;
    }

    public List<pe.edu.taller.model.Cliente> listar() {
        String sql = "SELECT * FROM clientes WHERE activo = 1 ORDER BY nombres";
        List<pe.edu.taller.model.Cliente> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<pe.edu.taller.model.Cliente> buscar(String texto) {
        String sql = """
                SELECT * FROM clientes
                WHERE activo = 1 AND (documento LIKE ? OR nombres LIKE ? OR telefono LIKE ?)
                ORDER BY nombres
                """;
        List<pe.edu.taller.model.Cliente> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            String filtro = "%" + texto + "%";
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtro);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    private pe.edu.taller.model.Cliente mapear(ResultSet rs) throws SQLException {
        pe.edu.taller.model.Cliente c = new pe.edu.taller.model.Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setDocumento(rs.getString("documento"));
        c.setNombres(rs.getString("nombres"));
        c.setTelefono(rs.getString("telefono"));
        c.setDireccion(rs.getString("direccion"));
        c.setActivo(rs.getBoolean("activo"));
        return c;
    }

    private void validarCliente(pe.edu.taller.model.Cliente c) {
        if (c.getDocumento() == null || c.getDocumento().isBlank()) {
            throw new IllegalArgumentException("El documento del cliente es obligatorio.");
        }
        if (c.getNombres() == null || c.getNombres().isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
    }
}
