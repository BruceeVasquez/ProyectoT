package pe.edu.taller.service;

import pe.edu.taller.model.*;

public class RecomendadorPrecio {
    private final AnalizadorVentas analizadorVentas;

    public RecomendadorPrecio() {
        this.analizadorVentas = new AnalizadorVentas();
    }

    public RecomendacionPrecio recomendarPrecio(Producto producto) {
        int cantidadVendida = analizadorVentas.calcularCantidadVendida(producto);
        int frecuencia = analizadorVentas.calcularFrecuenciaVenta(producto);

        double precioBase = calcularPorMargen(producto);
        double precioAjustado = precioBase;

        precioAjustado = ajustarPorCantidadVendida(precioAjustado, cantidadVendida);
        precioAjustado = ajustarPorFrecuencia(precioAjustado, frecuencia);
        precioAjustado = ajustarPorTipoInstalacion(precioAjustado, producto.getTipoInstalacion());

        if (frecuencia <= 1 || cantidadVendida <= 2) {
            precioAjustado = precioBase;
        }

        precioAjustado = redondear(precioAjustado);

        String motivo = generarMotivo(producto, cantidadVendida, frecuencia, precioBase, precioAjustado);
        return new RecomendacionPrecio(producto, producto.getPrecioVenta(), precioAjustado, motivo);
    }

    public double calcularPorMargen(Producto producto) {
        double margenDecimal = producto.getMargenGananciaEsperado() / 100.0;
        return producto.getPrecioCompra() * (1.0 + margenDecimal);
    }

    public double ajustarPorCantidadVendida(double precio, int cantidad) {
        if (cantidad >= 30) return precio * 1.06;
        if (cantidad >= 15) return precio * 1.04;
        if (cantidad >= 5) return precio * 1.02;
        if (cantidad <= 1) return precio * 0.98;
        return precio;
    }

    public double ajustarPorFrecuencia(double precio, int frecuencia) {
        if (frecuencia >= 10) return precio * 1.05;
        if (frecuencia >= 5) return precio * 1.03;
        if (frecuencia <= 1) return precio * 0.99;
        return precio;
    }

    public double ajustarPorTipoInstalacion(double precio, TipoInstalacion tipoInstalacion) {
        if (tipoInstalacion == TipoInstalacion.COMPLEJA) {
            return precio * 1.04;
        }
        return precio;
    }

    private String generarMotivo(Producto producto, int cantidadVendida, int frecuencia,
                                 double precioBase, double precioFinal) {
        StringBuilder sb = new StringBuilder();
        sb.append("Precio base por margen esperado: S/ ").append(String.format("%.2f", precioBase)).append(". ");
        sb.append("Cantidad vendida: ").append(cantidadVendida).append(". ");
        sb.append("Frecuencia de venta: ").append(frecuencia).append(". ");
        sb.append("Tipo de instalación: ").append(producto.getTipoInstalacion()).append(". ");

        if (frecuencia <= 1 || cantidadVendida <= 2) {
            sb.append("Como existen pocas ventas registradas para este producto, se priorizó el precio de compra y el margen esperado.");
        } else if (cantidadVendida >= 15 || frecuencia >= 5) {
            sb.append("El producto presenta buena demanda, por lo que se aplicó un ajuste moderado al precio.");
        } else {
            sb.append("El producto tiene una demanda intermedia, por lo que se aplicaron ajustes básicos.");
        }

        sb.append(" Precio recomendado final: S/ ").append(String.format("%.2f", precioFinal)).append(".");
        return sb.toString();
    }

    private double redondear(double valor) {
        return Math.round(valor * 10.0) / 10.0;
    }
}
