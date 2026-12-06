package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PruebaServicioEstudiantes {

    public static void main(String[] args) throws SQLException {

        List<Estudiante> datos = new ArrayList<>();

        // DAO simulado exclusivamente para pruebas.
        EstudianteDAO daoSimulado = new EstudianteDAO() {

            @Override
            public boolean registrar(Estudiante estudiante) {
                estudiante.setId(datos.size() + 1);
                datos.add(estudiante);
                return true;
            }

            @Override
            public Optional<Estudiante> buscarPorCodigo(String codigo)
                    throws SQLException {

                if (codigo.equals("ERROR_BD")) {
                    throw new SQLException("Fallo simulado");
                }

                return datos.stream()
                        .filter(e -> e.getCodigoUniversitario()
                                .equalsIgnoreCase(codigo))
                        .findFirst();
            }

            @Override
            public List<Estudiante> listar() {
                return new ArrayList<>(datos);
            }
        };

        ServicioEstudiantes servicio =
                new ServicioEstudiantes(daoSimulado);

        SesionUsuario.cerrar();
        try {
            servicio.listarEstudiantes();
            throw new AssertionError("Consulta sin sesion aceptada");
        } catch (SecurityException e) {
            probar("Consulta sin sesion rechazada", true);
        }
        try {
            servicio.registrarEstudiante(new Estudiante(0, "SINSESION", "Ana", "Ejemplo", true));
            throw new AssertionError("Registro sin sesion aceptado");
        } catch (SecurityException e) {
            probar("Registro sin sesion rechazado", true);
        }

        SesionUsuario.iniciar(new Usuario(1, "prueba", "", "ADMINISTRADOR", true));
        try {

        Estudiante estudiante = new Estudiante(
                0, " demo001 ", "Ana", "Ejemplo", true);

        probar("Registro correcto",
                servicio.registrarEstudiante(estudiante));

        probar("Codigo normalizado",
                estudiante.getCodigoUniversitario().equals("DEMO001"));

        probar("ID generado simulado",
                estudiante.getId() == 1);

        probar("Busqueda correcta",
                servicio.buscarEstudiante("demo001").isPresent());

        probar("Estudiante inexistente",
                servicio.buscarEstudiante("NOEXISTE").isEmpty());

        probar("Codigo duplicado",
                !servicio.registrarEstudiante(
                        new Estudiante(0, "DEMO001",
                                "Luis", "Ejemplo", true)));

        probar("Listado correcto",
                servicio.listarEstudiantes().size() == 1);

        probarValidacion("Campos vacios", () ->
                servicio.registrarEstudiante(
                        new Estudiante(0, "", "", "", true)));

        probarValidacion("Codigo demasiado largo", () ->
                servicio.registrarEstudiante(
                        new Estudiante(0, "A".repeat(21),
                                "Ana", "Ejemplo", true)));

        probarValidacion("Nombre demasiado largo", () ->
                servicio.registrarEstudiante(
                        new Estudiante(0, "DEMO002",
                                "A".repeat(101), "Ejemplo", true)));

        probarValidacion("Busqueda vacia", () ->
                servicio.buscarEstudiante(""));

        boolean falloDetectado = false;

        try {
            servicio.buscarEstudiante("ERROR_BD");
        } catch (SQLException e) {
            falloDetectado = true;
        }

        probar("Fallo de conexion simulado", falloDetectado);

        System.out.println("TODAS LAS PRUEBAS SUPERADAS");
        } finally {
            SesionUsuario.cerrar();
        }
    }

    private static void probar(String nombre, boolean resultado) {
        if (!resultado) {
            throw new AssertionError("ERROR: " + nombre);
        }

        System.out.println("OK: " + nombre);
    }

    private static void probarValidacion(
            String nombre, Accion accion) throws SQLException {

        boolean rechazo = false;

        try {
            accion.ejecutar();
        } catch (IllegalArgumentException e) {
            rechazo = true;
        }

        probar(nombre, rechazo);
    }

    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws SQLException;
    }
}