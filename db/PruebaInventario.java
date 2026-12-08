import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.*;
import java.sql.Connection;
import java.sql.SQLException;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.EquipoService;

public class PruebaInventario {

    private static int aprobadas = 0;
    private static int fallidas = 0;

    private static void comprobar(
            EquipoService servicio,
            String caso,
            int id,
            String motivoEsperado,
            boolean disponibleEsperado) throws SQLException {

        String motivo = servicio.consultarMotivoDisponibilidad(id);
        boolean disponible = servicio.verificarDisponibilidad(id);

        boolean correcto = motivoEsperado.equals(motivo)
                && disponible == disponibleEsperado;

        if (correcto) {
            aprobadas++;
        } else {
            fallidas++;
        }

        System.out.println(
            (correcto ? "APROBADO" : "FALLIDO")
            + " | " + caso
            + " | " + motivo
            + " | Disponible: " + disponible
        );

        if (!correcto) {
            System.out.println("  Esperado: " + motivoEsperado
                + " | Disponible: " + disponibleEsperado);
        }
    }

    private static void probarEquipo(
            EquipoService servicio,
            String codigo,
            String motivoEsperado,
            boolean disponibleEsperado) throws SQLException {

        Equipo equipo = servicio.buscarEquipo(codigo);

        if (equipo == null) {
            fallidas++;
            System.out.println("FALLIDO | " + codigo
                + " | Equipo de prueba no encontrado");
            return;
        }

        comprobar(servicio, codigo, equipo.getIdEquipo(),
                motivoEsperado, disponibleEsperado);
    }

    public static void main(String[] args) throws Exception {

        System.out.println("========================================");
        System.out.println("P40 - DISPONIBILIDAD REAL - GRUPO 5");
        System.out.println("========================================");

        try (Connection conexion = ConexionBD.conectar()) {

            var auth = new ServicioAutenticacion();
            SesionUsuario.iniciar(
                auth.autenticar("admin_demo", "DemoAdmin2026!")
                    .orElseThrow()
            );

            EquipoService servicio = new EquipoService(conexion);

            probarEquipo(servicio, "RT-001",
                    "DISPONIBLE", true);

            probarEquipo(servicio, "SW-002",
                    "PRESTAMO_ABIERTO", false);

            probarEquipo(servicio, "AP-003",
                    "DISPONIBLE", true);

            probarEquipo(servicio, "SW-004",
                    "EN_MANTENIMIENTO", false);

            probarEquipo(servicio, "RT-005",
                    "PRESTAMO_ABIERTO", false);

            probarEquipo(servicio, "RT-006",
                    "EQUIPO_DANADO", false);

            probarEquipo(servicio, "SW-007",
                    "BAJA_LOGICA", false);

            comprobar(servicio, "ID INEXISTENTE", -1,
                    "EQUIPO_NO_ENCONTRADO", false);

            System.out.println("========================================");
            System.out.println("PRUEBAS APROBADAS: " + aprobadas + "/8");
            System.out.println("PRUEBAS FALLIDAS: " + fallidas);
            System.out.println("========================================");

            if (fallidas > 0) {
                throw new AssertionError("Existen pruebas fallidas.");
            }

            System.out.println("VALIDACION P40 EXITOSA");
        }
    }
}