package pe.edu.taller.model;

public enum TipoInstalacion {
    SIMPLE,
    COMPLEJA;

    public static TipoInstalacion desdeTexto(String texto) {
        if (texto == null) return SIMPLE;
        String valor = texto.trim().toUpperCase();
        if (valor.contains("COMPLE")) return COMPLEJA;
        return SIMPLE;
    }
}
