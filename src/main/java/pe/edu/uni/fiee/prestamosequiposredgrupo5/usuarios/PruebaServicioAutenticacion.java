package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import java.sql.SQLException;
import java.util.Optional;

public class PruebaServicioAutenticacion {

    public static void main(String[] args) throws SQLException {

        String hash =
                "pbkdf2_sha256$600000$eA4C8twIP3goiyHW1tKCGA==$XkfU267l2DTUj9lHeObH5hx1vor+E58ipGRDn6sTack=";

        // DAO simulado exclusivamente para pruebas.
        UsuarioDAO daoSimulado = new UsuarioDAO() {

            @Override
            public Optional<Usuario> buscarPorNombre(String nombre)
                    throws SQLException {

                return switch (nombre) {

                    case "admin_demo" -> Optional.of(
                            new Usuario(1, nombre, hash,
                                    "ADMINISTRADOR", true));

                    case "encargado_demo" -> Optional.of(
                            new Usuario(2, nombre, hash,
                                    "ENCARGADO", true));

                    case "inactivo_demo" -> Optional.of(
                            new Usuario(3, nombre, hash,
                                    "ENCARGADO", false));

                    case "rol_invalido" -> Optional.of(
                            new Usuario(4, nombre, hash,
                                    "INVITADO", true));

                    case "error_bd" -> throw new SQLException(
                            "Error de conexion simulado");

                    default -> Optional.empty();
                };
            }
        };

        ServicioAutenticacion servicio =
                new ServicioAutenticacion(daoSimulado);

        probar("Administrador autorizado",
                servicio.autenticar(
                        "admin_demo", "DemoAdmin2026!").isPresent());

        probar("Encargado autorizado",
                servicio.autenticar(
                        "encargado_demo", "DemoAdmin2026!").isPresent());

        probar("Contrasena incorrecta",
                servicio.autenticar(
                        "admin_demo", "Incorrecta").isEmpty());

        probar("Usuario inexistente",
                servicio.autenticar(
                        "desconocido", "DemoAdmin2026!").isEmpty());

        probar("Usuario inactivo",
                servicio.autenticar(
                        "inactivo_demo", "DemoAdmin2026!").isEmpty());

        probar("Rol no permitido",
                servicio.autenticar(
                        "rol_invalido", "DemoAdmin2026!").isEmpty());

        probar("Campos vacios",
                servicio.autenticar("", "").isEmpty());

        probar("Usuario autenticado sin hash",
                servicio.autenticar("admin_demo", "DemoAdmin2026!")
                        .orElseThrow().getHashContrasena().isEmpty());

        boolean errorDetectado = false;

        try {
            servicio.autenticar("error_bd", "DemoAdmin2026!");
        } catch (SQLException e) {
            errorDetectado = true;
        }

        probar("Fallo de conexion detectado", errorDetectado);

        System.out.println("TODAS LAS PRUEBAS SUPERADAS");
    }

    private static void probar(String nombre, boolean resultado) {

        if (!resultado) {
            throw new AssertionError("ERROR: " + nombre);
        }

        System.out.println("OK: " + nombre);
    }
}