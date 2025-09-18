package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionSQL {

    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "1433";
    private static final String DB_NAME = "ProyectoJavaFX";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "Kimlim04";


    private static final String CONNECTION_STRING = "jdbc:sqlserver://" + DB_HOST + ":" + DB_PORT +
            ";databaseName=" + DB_NAME +
            ";encrypt=true;" +
            "trustServerCertificate=true;" +
            "loginTimeout=30;";

    public static Connection conectar() {
        Connection conn = null;
        try {

            conn = DriverManager.getConnection(CONNECTION_STRING, DB_USER, DB_PASSWORD);
            System.out.println("Conexión exitosa a la base de datos: " + DB_NAME);
        } catch (SQLException e) {
            System.err.println("Error al conectar a la base de datos. Mensaje: " + e.getMessage());
            System.err.println("SQLState: " + e.getSQLState());
            System.err.println("ErrorCode: " + e.getErrorCode());
            e.printStackTrace();
        }
        return conn;
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("Conexión a la base de datos cerrada.");
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}