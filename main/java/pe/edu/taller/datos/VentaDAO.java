package pe.edu.taller.datos;

import pe.edu.taller.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    public boolean registrar(Venta venta) {
        if (venta.getCliente() == null || venta.getCliente().getIdCliente() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un cliente para la venta.");
        }
        if (venta.getDetalles() == null || venta.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un detalle.");
        }

        String sqlVenta = "INSERT INTO ventas(id_cliente, fecha, total) VALUES(?, ?, ?)";
        String sqlDetalle = """
                INSERT INTO detalle_ventas(id_venta, id_producto, cantidad, precio_unitario, subtotal)
                VALUES(?, ?, ?, ?, ?)
                """;

        try (Connection cn = ConexionBD.conectar()) {
            cn.setAutoCommit(false);

            try (PreparedStatement psVenta = cn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                venta.calcularTotal();
                psVenta.setInt(1, venta.getCliente().getIdCliente());
                psVenta.setDate(2, Date.valueOf(venta.getFecha()));
                psVenta.setDouble(3, venta.getTotal());
                psVenta.executeUpdate();

                ResultSet keys = psVenta.getGeneratedKeys();
                if (!keys.next()) throw new SQLException("No se pudo obtener el ID de la venta.");
                int idVenta = keys.getInt(1);
                venta.setIdVenta(idVenta);

                try (PreparedStatement psDetalle = cn.prepareStatement(sqlDetalle)) {
                    for (DetalleVenta d : venta.getDetalles()) {
                        d.calcularSubtotal();
                        psDetalle.setInt(1, idVenta);
                        psDetalle.setInt(2, d.getProducto().getIdProducto());
                        psDetalle.setInt(3, d.getCantidad());
                        psDetalle.setDouble(4, d.getPrecioUnitario());
                        psDetalle.setDouble(5, d.getSubtotal());
                        psDetalle.addBatch();
                    }
                    psDetalle.executeBatch();
                }

                cn.commit();
                return true;
            } catch (Exception e) {
                cn.rollback();
                throw e;
            }
        } catch (Exception e) {
            throw new RuntimeException("Error al registrar venta: " + e.getMessage(), e);
        }
    }

    public List<Venta> listar() {
        String sql = """
                SELECT v.*, c.documento, c.nombres, c.telefono, c.direccion, c.activo
                FROM ventas v
                INNER JOIN clientes c ON c.id_cliente = v.id_cliente
                ORDER BY v.fecha DESC, v.id_venta DESC
                """;
        List<Venta> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Venta v = mapearVenta(rs);
                v.setDetalles(listarDetalles(v.getIdVenta()));
                lista.add(v);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar ventas: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<DetalleVenta> listarDetalles(int idVenta) {
        String sql = """
                SELECT dv.*, p.* FROM detalle_ventas dv
                INNER JOIN productos p ON p.id_producto = dv.id_producto
                WHERE dv.id_venta = ?
                """;
        List<DetalleVenta> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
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

                DetalleVenta d = new DetalleVenta();
                d.setIdDetalle(rs.getInt("id_detalle"));
                d.setIdVenta(rs.getInt("id_venta"));
                d.setProducto(p);
                d.setCantidad(rs.getInt("cantidad"));
                d.setPrecioUnitario(rs.getDouble("precio_unitario"));
                d.setSubtotal(rs.getDouble("subtotal"));
                lista.add(d);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar detalles: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<Venta> buscarPorFecha(LocalDate inicio, LocalDate fin) {
        String sql = """
                SELECT v.*, c.documento, c.nombres, c.telefono, c.direccion, c.activo
                FROM ventas v
                INNER JOIN clientes c ON c.id_cliente = v.id_cliente
                WHERE v.fecha BETWEEN ? AND ?
                ORDER BY v.fecha DESC
                """;
        List<Venta> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(inicio));
            ps.setDate(2, Date.valueOf(fin));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Venta v = mapearVenta(rs);
                v.setDetalles(listarDetalles(v.getIdVenta()));
                lista.add(v);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar ventas por fecha: " + e.getMessage(), e);
        }
        return lista;
    }

    private Venta mapearVenta(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setDocumento(rs.getString("documento"));
        c.setNombres(rs.getString("nombres"));
        c.setTelefono(rs.getString("telefono"));
        c.setDireccion(rs.getString("direccion"));
        c.setActivo(rs.getBoolean("activo"));

        Venta v = new Venta();
        v.setIdVenta(rs.getInt("id_venta"));
        v.setCliente(c);
        v.setFecha(rs.getDate("fecha").toLocalDate());
        v.setTotal(rs.getDouble("total"));
        return v;
    }
}
