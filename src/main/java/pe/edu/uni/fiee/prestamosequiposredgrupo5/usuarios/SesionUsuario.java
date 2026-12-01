package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import java.util.Optional;

public final class SesionUsuario {

    private static Usuario usuarioActual;

    private SesionUsuario() {
    }

    public static void iniciar(Usuario usuario) {

        if (usuario == null || !usuario.isActivo()) {
            throw new IllegalArgumentException(
                    "Usuario no autorizado.");
        }

        usuarioActual = new Usuario(
                usuario.getId(),
                usuario.getNombreUsuario(),
                "",
                usuario.getRol(),
                usuario.isActivo()
        );
    }

    public static Optional<Usuario> obtenerUsuario() {

        if (usuarioActual == null) {
            return Optional.empty();
        }

        return Optional.of(new Usuario(
                usuarioActual.getId(),
                usuarioActual.getNombreUsuario(),
                "",
                usuarioActual.getRol(),
                usuarioActual.isActivo()
        ));
    }

    public static boolean haySesion() {
        return usuarioActual != null;
    }

    public static void cerrar() {
        usuarioActual = null;
    }
}