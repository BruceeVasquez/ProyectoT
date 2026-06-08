package pe.edu.taller.model;

public class Cliente {
    private int idCliente;
    private String documento;
    private String nombres;
    private String telefono;
    private String direccion;
    private boolean activo;

    public Cliente() {
        this.activo = true;
    }

    public Cliente(String documento, String nombres, String telefono, String direccion) {
        this.documento = documento;
        this.nombres = nombres;
        this.telefono = telefono;
        this.direccion = direccion;
        this.activo = true;
    }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return documento + " - " + nombres;
    }
}
