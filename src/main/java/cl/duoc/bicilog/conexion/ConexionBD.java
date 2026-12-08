package cl.duoc.bicilog.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//aca estan los datos de conexion a mysql, si cambian se cambian por aca
public class ConexionBD {
    //formato mysql -> jdbc:mysql://servidor:puerto/base_de_datos
    private static final String URL = "jdbc:mysql://localhost:3306/bicilog_db";
    private static final String USUARIO = "bicilog_user";
    private static final String CLAVE = "Bicilog2026!";

    private ConexionBD() {
    }

    //abre la conexion quien la use la tiene que cerrar
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    //cierra la conexion (el enunciado pide los metodos de apertura y cierre) :)
    public static void cerrar(Connection conexion) {
        try {
            if (conexion != null) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar la conexion " + e.getMessage());
        }
    }
}