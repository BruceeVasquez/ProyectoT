package pe.edu.taller.model;

import java.time.LocalDateTime;

public class RecomendacionPrecio {
    private int idRecomendacion;
    private Producto producto;
    private double precioActual;
    private double precioRecomendado;
    private String motivo;
    private LocalDateTime fechaRecomendacion;

    public RecomendacionPrecio() {
        this.fechaRecomendacion = LocalDateTime.now();
    }

    public RecomendacionPrecio(Producto producto, double precioActual, double precioRecomendado, String motivo) {
        this.producto = producto;
        this.precioActual = precioActual;
        this.precioRecomendado = precioRecomendado;
        this.motivo = motivo;
        this.fechaRecomendacion = LocalDateTime.now();
    }

    public int getIdRecomendacion() { return idRecomendacion; }
    public void setIdRecomendacion(int idRecomendacion) { this.idRecomendacion = idRecomendacion; }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }

    public double getPrecioActual() { return precioActual; }
    public void setPrecioActual(double precioActual) { this.precioActual = precioActual; }

    public double getPrecioRecomendado() { return precioRecomendado; }
    public void setPrecioRecomendado(double precioRecomendado) { this.precioRecomendado = precioRecomendado; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public LocalDateTime getFechaRecomendacion() { return fechaRecomendacion; }
    public void setFechaRecomendacion(LocalDateTime fechaRecomendacion) { this.fechaRecomendacion = fechaRecomendacion; }
}
