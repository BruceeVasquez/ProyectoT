package pe.edu.taller.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Venta {
    private int idVenta;
    private Cliente cliente;
    private LocalDate fecha;
    private double total;
    private List<DetalleVenta> detalles;

    public Venta() {
        this.fecha = LocalDate.now();
        this.detalles = new ArrayList<>();
    }

    public Venta(LocalDate fecha) {
        this.fecha = fecha;
        this.detalles = new ArrayList<>();
    }

    public Venta(Cliente cliente, LocalDate fecha) {
        this.cliente = cliente;
        this.fecha = fecha;
        this.detalles = new ArrayList<>();
    }

    public void agregarDetalle(DetalleVenta detalle) {
        detalles.add(detalle);
        calcularTotal();
    }

    public double calcularTotal() {
        total = detalles.stream().mapToDouble(DetalleVenta::calcularSubtotal).sum();
        return total;
    }

    public int getIdVenta() { return idVenta; }
    public void setIdVenta(int idVenta) { this.idVenta = idVenta; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public List<DetalleVenta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) { this.detalles = detalles; }
}
