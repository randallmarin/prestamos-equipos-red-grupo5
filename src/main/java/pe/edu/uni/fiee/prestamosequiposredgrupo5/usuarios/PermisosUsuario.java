package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import java.sql.Connection;
import java.sql.SQLException;

/** Autorizacion comun para los cinco modulos. No sustituye los permisos SQL. */
public final class PermisosUsuario {
    public enum Permiso {
        CONSULTAR_ESTUDIANTES, REGISTRAR_ESTUDIANTE,
        CONSULTAR_INVENTARIO, MODIFICAR_INVENTARIO,
        CONSULTAR_PRESTAMOS, REGISTRAR_PRESTAMO,
        CONSULTAR_DEVOLUCIONES, REGISTRAR_DEVOLUCION,
        CONSULTAR_REPORTES
    }

    private PermisosUsuario() {}

    public static boolean puede(Permiso permiso) {
        return SesionUsuario.obtenerUsuario()
                .map(u -> autorizado(u, permiso)).orElse(false);
    }

    private static boolean autorizado(Usuario u, Permiso permiso) {
        if (permiso == null || u == null || !u.isActivo() || u.getId() <= 0)
            return false;
        if ("ADMINISTRADOR".equals(u.getRol())) return true;
        return "ENCARGADO".equals(u.getRol())
                && permiso != Permiso.MODIFICAR_INVENTARIO;
    }

    public static Usuario exigir(Permiso permiso) {
        Usuario usuario = SesionUsuario.obtenerUsuario().orElseThrow(
                () -> new SecurityException("No existe una sesion activa."));
        if (!autorizado(usuario, permiso))
            throw new SecurityException("No tiene permiso para esta operacion.");
        return usuario;
    }

    /** Revalida el usuario de la sesion en la conexion de la operacion real. */
    public static Usuario exigirUsuarioVigente(Connection conexion, Permiso permiso)
            throws SQLException {
        Usuario usuario = exigir(permiso);
        String sql = "SELECT rol, activo FROM dbo.Usuario WHERE id_usuario = ?";
        try (var ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, usuario.getId());
            try (var rs = ps.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("activo")
                        || !usuario.getRol().equals(rs.getString("rol")))
                    throw new SecurityException("Usuario inactivo, inexistente o rol modificado. Inicie sesion nuevamente.");
            }
        }
        return usuario;
    }

    public static boolean puedeConsultarEstudiantes() { return puede(Permiso.CONSULTAR_ESTUDIANTES); }
    public static boolean puedeRegistrarEstudiante() { return puede(Permiso.REGISTRAR_ESTUDIANTE); }
    public static boolean puedeConsultarInventario() { return puede(Permiso.CONSULTAR_INVENTARIO); }
    public static boolean puedeModificarInventario() { return puede(Permiso.MODIFICAR_INVENTARIO); }
    public static boolean puedeConsultarPrestamos() { return puede(Permiso.CONSULTAR_PRESTAMOS); }
    public static boolean puedeRegistrarPrestamo() { return puede(Permiso.REGISTRAR_PRESTAMO); }
    public static boolean puedeConsultarDevoluciones() { return puede(Permiso.CONSULTAR_DEVOLUCIONES); }
    public static boolean puedeRegistrarDevolucion() { return puede(Permiso.REGISTRAR_DEVOLUCION); }
    public static boolean puedeConsultarReportes() { return puede(Permiso.CONSULTAR_REPORTES); }
}
