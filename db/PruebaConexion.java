
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;

public class PruebaConexion {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("P33 - PRUEBA DE CONEXION JDBC COMPARTIDA");
        System.out.println("========================================");

        try (Connection conexion = ConexionBD.conectar();
             Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT DB_NAME() AS BaseDatos, "
                 + "COUNT(*) AS TotalEquipos FROM dbo.Equipo")) {

            if (!rs.next()) {
                throw new SQLException("Consulta sin resultado.");
            }

            System.out.println("CONEXION JDBC EXITOSA");
            System.out.println("Base de datos: "
                    + rs.getString("BaseDatos"));
            System.out.println("Total de equipos: "
                    + rs.getInt("TotalEquipos"));
            System.out.println("Configuracion JDBC compartida: OK");
            System.out.println("VALIDACION P33 EXITOSA");

        } catch (SQLException e) {

            System.err.println("ERROR DE CONEXION O CONSULTA");
            System.err.println("Verificar configuracion y permisos JDBC.");
            System.err.println("SQLState: " + e.getSQLState());
            System.err.println("Codigo SQL: " + e.getErrorCode());

            System.exit(1);
        }
    }
}
