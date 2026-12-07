import java.sql.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.EquipoService;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;

public class PruebaPermisosInventario {

    static int total = 0;

    interface Accion {
        void ejecutar() throws Exception;
    }

    static void comprobar(boolean ok, String nombre) {
        if (!ok) throw new AssertionError(nombre);
        total++;
        System.out.println("OK: " + nombre);
    }

    static void rechazar(Accion a, String nombre)
            throws Exception {
        try {
            a.ejecutar();
        } catch (SecurityException e) {
            comprobar(true, nombre);
            return;
        }
        throw new AssertionError("No se rechazo: " + nombre);
    }

    public static void main(String[] args) throws Exception {

        ServicioAutenticacion auth = new ServicioAutenticacion();

        Usuario admin = auth.autenticar(
            "admin_demo", "DemoAdmin2026!"
        ).orElseThrow();

        Usuario encargado = auth.autenticar(
            "encargado_demo", "DemoEncargado2026!"
        ).orElseThrow();

        try (Connection c = ConexionBD.conectar()) {

            EquipoService s = new EquipoService(c);

            SesionUsuario.iniciar(admin);

            Equipo equipo = s.buscarEquipo("P44-DEMO-01");

            comprobar(s.listarInventario().size() >= 8,
                "Admin consulta inventario");

            comprobar(equipo != null && !equipo.isActivo(),
                "Admin consulta equipo dado de baja");

            comprobar(!s.verificarDisponibilidad(equipo.getIdEquipo()),
                "Admin verifica disponibilidad");

            comprobar("BAJA_LOGICA".equals(
                s.consultarMotivoDisponibilidad(equipo.getIdEquipo())),
                "Admin consulta motivo de disponibilidad");

            SesionUsuario.iniciar(encargado);

            comprobar(!s.listarInventario().isEmpty(),
                "Encargado consulta inventario");

            comprobar(s.buscarEquipo("RT-001") != null,
                "Encargado busca equipo");

            comprobar(!s.verificarDisponibilidad(equipo.getIdEquipo()),
                "Encargado verifica disponibilidad");

            comprobar("BAJA_LOGICA".equals(
                s.consultarMotivoDisponibilidad(equipo.getIdEquipo())),
                "Encargado consulta motivo");

            rechazar(() -> s.registrarEquipo(equipo),
                "Encargado no registra");

            rechazar(() -> s.actualizarEquipo(equipo),
                "Encargado no actualiza");

            rechazar(() -> s.darBajaEquipo(equipo.getIdEquipo()),
                "Encargado no da de baja");

            SesionUsuario.cerrar();

            rechazar(() -> s.listarInventario(),
                "Sin sesion no consulta inventario");

            rechazar(() -> s.buscarEquipo("RT-001"),
                "Sin sesion no busca equipos");

            rechazar(() -> s.verificarDisponibilidad(equipo.getIdEquipo()),
                "Sin sesion no verifica disponibilidad");

            rechazar(() -> s.registrarEquipo(equipo),
                "Sin sesion no registra");

            rechazar(() -> s.actualizarEquipo(equipo),
                "Sin sesion no actualiza");

            rechazar(() -> s.darBajaEquipo(equipo.getIdEquipo()),
                "Sin sesion no da de baja");

            rechazar(() -> s.consultarMotivoDisponibilidad(equipo.getIdEquipo()),
                "Sin sesion no consulta motivo");

            System.out.println("==============================");
            System.out.println("TOTAL: " + total + "/18 PRUEBAS SUPERADAS");
            System.out.println("==============================");

        } finally {
            SesionUsuario.cerrar();
        }
    }
}
