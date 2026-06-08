package pe.edu.taller.model;

public class ResumenProducto {
    private Producto producto;
    private int cantidadVendida;
    private int numeroVentas;
    private double ingresos;
    private double gananciaEstimada;

    public ResumenProducto(Producto producto, int cantidadVendida, int numeroVentas,
                           double ingresos, double gananciaEstimada) {
        this.producto = producto;
        this.cantidadVendida = cantidadVendida;
        this.numeroVentas = numeroVentas;
        this.ingresos = ingresos;
        this.gananciaEstimada = gananciaEstimada;
    }

    public Producto getProducto() { return producto; }
    public int getCantidadVendida() { return cantidadVendida; }
    public int getNumeroVentas() { return numeroVentas; }
    public double getIngresos() { return ingresos; }
    public double getGananciaEstimada() { return gananciaEstimada; }
}
