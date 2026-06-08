package pe.edu.taller.datos;

import pe.edu.taller.model.Producto;
import pe.edu.taller.model.TipoInstalacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    public boolean registrar(Producto producto) {
        validarProducto(producto);
        String sql = """
                INSERT INTO productos(codigo, nombre, categoria, precio_compra, precio_venta,
                                      margen_ganancia_esperado, tipo_instalacion, activo)
                VALUES(?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            llenarParametrosProducto(ps, producto);
            ps.setBoolean(8, producto.isActivo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar producto: " + e.getMessage(), e);
        }
    }

    public boolean modificar(Producto producto) {
        validarProducto(producto);
        String sql = """
                UPDATE productos SET codigo=?, nombre=?, categoria=?, precio_compra=?, precio_venta=?,
                    margen_ganancia_esperado=?, tipo_instalacion=?, activo=?
                WHERE id_producto=?
                """;
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            llenarParametrosProducto(ps, producto);
            ps.setBoolean(8, producto.isActivo());
            ps.setInt(9, producto.getIdProducto());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al modificar producto: " + e.getMessage(), e);
        }
    }

    public boolean actualizarPrecio(int idProducto, double nuevoPrecio) {
        if (nuevoPrecio <= 0) throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        String sql = "UPDATE productos SET precio_venta=? WHERE id_producto=?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDouble(1, nuevoPrecio);
            ps.setInt(2, idProducto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar precio: " + e.getMessage(), e);
        }
    }

    public boolean eliminar(int idProducto) {
        String sql = "UPDATE productos SET activo = 0 WHERE id_producto = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar producto: " + e.getMessage(), e);
        }
    }

    public Producto buscarPorId(int idProducto) {
        String sql = "SELECT * FROM productos WHERE id_producto = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar producto: " + e.getMessage(), e);
        }
        return null;
    }

    public Producto buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM productos WHERE codigo = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar producto por código: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Producto> listar() {
        String sql = "SELECT * FROM productos WHERE activo = 1 ORDER BY nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar productos: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<Producto> buscar(String texto) {
        String sql = """
                SELECT * FROM productos
                WHERE activo = 1 AND (codigo LIKE ? OR nombre LIKE ? OR categoria LIKE ?)
                ORDER BY nombre
                """;
        List<Producto> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            String filtro = "%" + texto + "%";
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtro);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar productos: " + e.getMessage(), e);
        }
        return lista;
    }

    private void llenarParametrosProducto(PreparedStatement ps, Producto p) throws SQLException {
        ps.setString(1, p.getCodigo());
        ps.setString(2, p.getNombre());
        ps.setString(3, p.getCategoria());
        ps.setDouble(4, p.getPrecioCompra());
        ps.setDouble(5, p.getPrecioVenta());
        ps.setDouble(6, p.getMargenGananciaEsperado());
        ps.setString(7, p.getTipoInstalacion().name());
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setCategoria(rs.getString("categoria"));
        p.setPrecioCompra(rs.getDouble("precio_compra"));
        p.setPrecioVenta(rs.getDouble("precio_venta"));
        p.setMargenGananciaEsperado(rs.getDouble("margen_ganancia_esperado"));
        p.setTipoInstalacion(TipoInstalacion.desdeTexto(rs.getString("tipo_instalacion")));
        p.setActivo(rs.getBoolean("activo"));
        return p;
    }

    private void validarProducto(Producto p) {
        if (p.getCodigo() == null || p.getCodigo().isBlank()) throw new IllegalArgumentException("El código es obligatorio.");
        if (p.getNombre() == null || p.getNombre().isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
        if (p.getCategoria() == null || p.getCategoria().isBlank()) throw new IllegalArgumentException("La categoría es obligatoria.");
        if (p.getPrecioCompra() <= 0) throw new IllegalArgumentException("El precio de compra debe ser mayor que cero.");
        if (p.getPrecioVenta() <= 0) throw new IllegalArgumentException("El precio de venta debe ser mayor que cero.");
        if (p.getMargenGananciaEsperado() < 0) throw new IllegalArgumentException("El margen esperado no puede ser negativo.");
    }
}
