package pe.edu.taller.model;

public class Producto {
    private int idProducto;
    private String codigo;
    private String nombre;
    private String categoria;
    private double precioCompra;
    private double precioVenta;
    private double margenGananciaEsperado;
    private TipoInstalacion tipoInstalacion;
    private boolean activo;

    public Producto() {
        this.activo = true;
        this.tipoInstalacion = TipoInstalacion.SIMPLE;
    }

    public Producto(String codigo, String nombre, String categoria, double precioCompra,
                    double precioVenta, double margenGananciaEsperado, TipoInstalacion tipoInstalacion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.margenGananciaEsperado = margenGananciaEsperado;
        this.tipoInstalacion = tipoInstalacion;
        this.activo = true;
    }

    public double calcularGananciaUnitaria() {
        return precioVenta - precioCompra;
    }

    public double calcularMargenPorcentaje() {
        if (precioCompra <= 0) return 0;
        return ((precioVenta - precioCompra) / precioCompra) * 100.0;
    }

    public void actualizarPrecio(double nuevoPrecio) {
        if (nuevoPrecio <= 0) {
            throw new IllegalArgumentException("El nuevo precio debe ser mayor que cero.");
        }
        this.precioVenta = nuevoPrecio;
    }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public double getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(double precioCompra) { this.precioCompra = precioCompra; }

    public double getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(double precioVenta) { this.precioVenta = precioVenta; }

    public double getMargenGananciaEsperado() { return margenGananciaEsperado; }
    public void setMargenGananciaEsperado(double margenGananciaEsperado) { this.margenGananciaEsperado = margenGananciaEsperado; }

    public TipoInstalacion getTipoInstalacion() { return tipoInstalacion; }
    public void setTipoInstalacion(TipoInstalacion tipoInstalacion) { this.tipoInstalacion = tipoInstalacion; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
