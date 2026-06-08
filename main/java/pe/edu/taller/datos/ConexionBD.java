package pe.edu.taller.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String SERVER = "localhost";
    private static final String PORT = "1433";
    private static final String DATABASE = "TallerPreciosDB";

    // Cambia estos datos según tu SQL Server
    private static final String USER = "JavaLogin";
    private static final String PASSWORD = "administrador";

    private static final String URL =
            "jdbc:sqlserver://" + SERVER + ":" + PORT + ";" +
            "databaseName=" + DATABASE + ";" +
            "encrypt=true;" +
            "trustServerCertificate=true;" +
            "loginTimeout=10;";

    private ConexionBD() {}

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void probarConexion() throws SQLException {
        try (Connection ignored = conectar()) {
            // Si abre y cierra conexión sin error, la conexión es correcta.
        }
    }
}
