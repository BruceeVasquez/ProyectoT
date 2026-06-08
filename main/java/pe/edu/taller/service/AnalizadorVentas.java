package pe.edu.taller.service;

import pe.edu.taller.datos.ProductoDAO;
import pe.edu.taller.datos.VentaDAO;
import pe.edu.taller.model.*;

import java.util.*;
import java.util.stream.Collectors;

public class AnalizadorVentas {
    private final VentaDAO ventaDAO;
    private final ProductoDAO productoDAO;

    public AnalizadorVentas() {
        this.ventaDAO = new VentaDAO();
        this.productoDAO = new ProductoDAO();
    }

    public int calcularCantidadVendida(Producto producto) {
        return obtenerDetallesPorProducto(producto).stream()
                .mapToInt(DetalleVenta::getCantidad)
                .sum();
    }

    public int calcularFrecuenciaVenta(Producto producto) {
        return obtenerDetallesPorProducto(producto).size();
    }

    public List<ResumenProducto> generarResumenPorProducto() {
        List<Producto> productos = productoDAO.listar();
        List<Venta> ventas = ventaDAO.listar();

        List<ResumenProducto> resumen = new ArrayList<>();
        for (Producto p : productos) {
            int cantidad = 0;
            int numeroVentas = 0;
            double ingresos = 0;
            double ganancia = 0;

            for (Venta v : ventas) {
                for (DetalleVenta d : v.getDetalles()) {
                    if (d.getProducto().getIdProducto() == p.getIdProducto()) {
                        cantidad += d.getCantidad();
                        numeroVentas++;
                        ingresos += d.getSubtotal();
                        ganancia += (d.getPrecioUnitario() - p.getPrecioCompra()) * d.getCantidad();
                    }
                }
            }
            resumen.add(new ResumenProducto(p, cantidad, numeroVentas, ingresos, ganancia));
        }

        resumen.sort(Comparator.comparingInt(ResumenProducto::getCantidadVendida).reversed());
        return resumen;
    }

    public List<Producto> identificarProductosMasVendidos() {
        return generarResumenPorProducto().stream()
                .filter(r -> r.getCantidadVendida() > 0)
                .sorted(Comparator.comparingInt(ResumenProducto::getCantidadVendida).reversed())
                .limit(10)
                .map(ResumenProducto::getProducto)
                .collect(Collectors.toList());
    }

    public List<Producto> identificarProductosBajaRotacion() {
        return generarResumenPorProducto().stream()
                .sorted(Comparator.comparingInt(ResumenProducto::getCantidadVendida))
                .limit(10)
                .map(ResumenProducto::getProducto)
                .collect(Collectors.toList());
    }

    public List<DetalleVenta> obtenerDetallesPorProducto(Producto producto) {
        return ventaDAO.listar().stream()
                .flatMap(v -> v.getDetalles().stream())
                .filter(d -> d.getProducto().getIdProducto() == producto.getIdProducto())
                .collect(Collectors.toList());
    }

    public int contarTotalVentasRegistradas() {
        return ventaDAO.listar().size();
    }
}
