package pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConexionBD {

    private ConexionBD() {
    }

    public static Connection conectar() throws SQLException {

        Properties propiedades = new Properties();

        try (var archivo = Files.newBufferedReader(
                Path.of("db/conexion.properties"))) {

            propiedades.load(archivo);

        } catch (IOException e) {
            throw new SQLException(
                    "No se pudo cargar la configuración de la base de datos.", e);
        }

        String url = propiedades.getProperty("db.url");
        String usuario = propiedades.getProperty("db.user");
        String password = propiedades.getProperty("db.password");

        if (url == null || usuario == null || password == null) {
            throw new SQLException("Configuración JDBC incompleta.");
        }

        return DriverManager.getConnection(url, usuario, password);
    }
}
