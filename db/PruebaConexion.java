import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;

public class PruebaConexion {

    public static void main(String[] args) throws Exception {

        String url = "jdbc:sqlserver://127.0.0.1:1433;"
                + "databaseName=PrestamosEquiposRed;"
                + "encrypt=true;"
                + "trustServerCertificate=true;";

        String usuario = "prestamos_jdbc";

        String clave = new String(
                System.console().readPassword("Contrasena SQL: ")
        );

        try (Connection conexion =
                     DriverManager.getConnection(url, usuario, clave)) {

            System.out.println("CONEXION JDBC EXITOSA");

            try (Statement st = conexion.createStatement();
                 ResultSet rs = st.executeQuery(
                    "SELECT DB_NAME() AS BaseDatos, "
                    + "COUNT(*) AS TotalEquipos FROM dbo.Equipo")) {

                if (rs.next()) {
                    System.out.println("Base de datos: "
                            + rs.getString("BaseDatos"));

                    System.out.println("Total de equipos: "
                            + rs.getInt("TotalEquipos"));
                }
            }
        }
    }
}