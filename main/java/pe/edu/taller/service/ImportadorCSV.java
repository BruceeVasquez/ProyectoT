package pe.edu.taller.service;

import pe.edu.taller.datos.Cliente;
import pe.edu.taller.datos.ProductoDAO;
import pe.edu.taller.datos.VentaDAO;
import pe.edu.taller.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

public class ImportadorCSV {
    private final Cliente cliente = new Cliente();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();

    public ResultadoImportacion importarVentas(File archivo) {
        ResultadoImportacion resultado = new ResultadoImportacion();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(archivo), StandardCharsets.UTF_8))) {

            String linea;
            int numeroLinea = 0;

            while ((linea = br.readLine()) != null) {
                numeroLinea++;

                if (numeroLinea == 1 && linea.toLowerCase().contains("documento_cliente")) {
                    continue;
                }

                if (linea.isBlank()) continue;

                try {
                    String[] c = separarCSV(linea);
                    if (c.length < 12) {
                        throw new IllegalArgumentException("La línea no tiene las 12 columnas requeridas.");
                    }

                    String documentoCliente = limpiar(c[0]);
                    String nombreCliente = limpiar(c[1]);
                    String telefonoCliente = limpiar(c[2]);
                    String direccionCliente = limpiar(c[3]);

                    String codigoProducto = limpiar(c[4]);
                    String nombreProducto = limpiar(c[5]);
                    String categoria = limpiar(c[6]);
                    double precioCompra = Double.parseDouble(limpiar(c[7]));
                    double precioVenta = Double.parseDouble(limpiar(c[8]));
                    TipoInstalacion tipo = TipoInstalacion.desdeTexto(limpiar(c[9]));
                    LocalDate fecha = LocalDate.parse(limpiar(c[10]));
                    int cantidad = Integer.parseInt(limpiar(c[11]));

                    if (cantidad <= 0) throw new IllegalArgumentException("Cantidad inválida.");

                    pe.edu.taller.model.Cliente cliente = this.cliente.buscarPorDocumento(documentoCliente);
                    if (cliente == null) {
                        cliente = new pe.edu.taller.model.Cliente(documentoCliente, nombreCliente, telefonoCliente, direccionCliente);
                        this.cliente.registrar(cliente);
                        cliente = this.cliente.buscarPorDocumento(documentoCliente);
                    }

                    Producto producto = productoDAO.buscarPorCodigo(codigoProducto);
                    if (producto == null) {
                        double margen = precioCompra > 0 ? ((precioVenta - precioCompra) / precioCompra) * 100.0 : 0.0;
                        producto = new Producto(codigoProducto, nombreProducto, categoria, precioCompra, precioVenta, margen, tipo);
                        productoDAO.registrar(producto);
                        producto = productoDAO.buscarPorCodigo(codigoProducto);
                    }

                    Venta venta = new Venta(cliente, fecha);
                    venta.agregarDetalle(new DetalleVenta(producto, cantidad, precioVenta));
                    ventaDAO.registrar(venta);

                    resultado.incrementarImportadas();

                } catch (Exception e) {
                    resultado.agregarError("Línea " + numeroLinea + ": " + e.getMessage());
                }
            }

        } catch (IOException e) {
            resultado.agregarError("No se pudo leer el archivo: " + e.getMessage());
        }

        return resultado;
    }

    private String[] separarCSV(String linea) {
        return linea.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
    }

    private String limpiar(String texto) {
        if (texto == null) return "";
        return texto.trim().replaceAll("^\"|\"$", "");
    }

    public static class ResultadoImportacion {
        private int importadas;
        private final StringBuilder errores = new StringBuilder();

        public void incrementarImportadas() { importadas++; }

        public void agregarError(String error) {
            errores.append(error).append(System.lineSeparator());
        }

        public int getImportadas() { return importadas; }

        public boolean tieneErrores() { return errores.length() > 0; }

        public String getErrores() { return errores.toString(); }
    }
}
