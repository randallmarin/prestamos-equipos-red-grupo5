import java.sql.Connection;
import java.sql.DriverManager;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.EquipoService;

public class PruebaInventario {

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

            EquipoService servicio = new EquipoService(conexion);

            String[] codigos = {
                "RT-001", "SW-002", "AP-003",
                "SW-004", "RT-005", "RT-006", "SW-007"
            };

            System.out.println("PRUEBA DE INVENTARIO - GRUPO 5");
            System.out.println("----------------------------------------");

            for (String codigo : codigos) {

                Equipo equipo = servicio.buscarEquipo(codigo);

                if (equipo != null) {

                    String motivo = servicio.consultarMotivoDisponibilidad(
                        equipo.getIdEquipo()
                    );

                    boolean disponible = servicio.verificarDisponibilidad(
                        equipo.getIdEquipo()
                    );

                    System.out.println(
                        codigo + " | " + motivo
                        + " | Disponible: " + disponible
                    );

                } else {
                    System.out.println(codigo + " | NO ENCONTRADO");
                }
            }
        }
    }
}