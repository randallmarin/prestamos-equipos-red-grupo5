package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import java.sql.SQLException;
import java.util.Optional;

public class ServicioAutenticacion {

    private final UsuarioDAO usuarioDAO;

    public ServicioAutenticacion() {
        this(new UsuarioDAO());
    }

    public ServicioAutenticacion(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Optional<Usuario> autenticar(
            String nombre, String contrasena) throws SQLException {

        if (nombre == null || nombre.isBlank()
                || contrasena == null || contrasena.isEmpty()) {
            return Optional.empty();
        }

        Optional<Usuario> resultado =
                usuarioDAO.buscarPorNombre(nombre.trim());

        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        Usuario usuario = resultado.get();

        if (!usuario.isActivo()) {
            return Optional.empty();
        }

        if (!"ADMINISTRADOR".equals(usuario.getRol())
                && !"ENCARGADO".equals(usuario.getRol())) {
            return Optional.empty();
        }

        if (!SeguridadContrasena.verificar(
                contrasena, usuario.getHashContrasena())) {
            return Optional.empty();
        }

        // Devuelve el usuario autenticado sin conservar el hash.
        return Optional.of(new Usuario(
                usuario.getId(),
                usuario.getNombreUsuario(),
                "",
                usuario.getRol(),
                usuario.isActivo()
        ));
    }
}