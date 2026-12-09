package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;
import static pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario.Permiso.*;

/** Prueba de autorizacion con filas demo reales, sin insertar ni modificar datos.
 * Simula la sesion para aislar autorizacion de la autenticacion ya probada. */
public final class PruebaPermisosSQL {
    private static int total;
    @FunctionalInterface private interface Accion { void ejecutar() throws SQLException; }
    private static void comprobar(boolean ok, String nombre) {
        if (!ok) throw new AssertionError(nombre);
        total++;
        System.out.println("OK: " + nombre);
    }
    private static void rechazar(Accion accion, String nombre) throws SQLException {
        try { accion.ejecutar(); }
        catch (SecurityException e) { comprobar(true, nombre); return; }
        throw new AssertionError("No se rechazo: " + nombre);
    }
    private static Usuario cargar(Connection c, String nombre) throws SQLException {
        try (var ps = c.prepareStatement(
                "SELECT id_usuario, nombre_usuario, rol, activo FROM dbo.Usuario WHERE nombre_usuario = ?")) {
            ps.setString(1, nombre);
            try (var rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalStateException("Falta usuario demo: " + nombre);
                return new Usuario(rs.getInt(1), rs.getString(2), "", rs.getString(3), rs.getBoolean(4));
            }
        }
    }
    public static void main(String[] args) throws SQLException {
        try (Connection c = ConexionBD.conectar()) {
            Usuario admin = cargar(c, "admin_demo");
            Usuario encargado = cargar(c, "encargado_demo");
            Usuario inactivo = cargar(c, "inactivo_demo");
            comprobar(admin.isActivo() && "ADMINISTRADOR".equals(admin.getRol()), "Administrador real");
            comprobar(encargado.isActivo() && "ENCARGADO".equals(encargado.getRol()), "Encargado real");
            comprobar(!inactivo.isActivo(), "Usuario inactivo real");
            ServicioEstudiantes servicio = new ServicioEstudiantes();

            SesionUsuario.cerrar();
            rechazar(() -> PermisosUsuario.exigirUsuarioVigente(c, CONSULTAR_REPORTES), "SQL sin sesion");
            rechazar(() -> servicio.listarEstudiantes(), "M1 consulta sin sesion");
            rechazar(() -> servicio.registrarEstudiante(new Estudiante(0, "SINSESION", "Prueba", "Demo", true)), "M1 registro sin sesion");

            SesionUsuario.iniciar(admin);
            comprobar(PermisosUsuario.exigirUsuarioVigente(c, MODIFICAR_INVENTARIO).getId() == admin.getId(), "Administrador autorizado en SQL");
            comprobar(PermisosUsuario.exigirUsuarioVigente(c, REGISTRAR_ESTUDIANTE).getId() == admin.getId(), "Administrador puede registrar estudiante");
            comprobar(!servicio.listarEstudiantes().isEmpty(), "M1 consulta administrador");

            SesionUsuario.iniciar(encargado);
            rechazar(() -> PermisosUsuario.exigirUsuarioVigente(c, MODIFICAR_INVENTARIO), "Encargado no modifica inventario");
            comprobar(PermisosUsuario.exigirUsuarioVigente(c, REGISTRAR_PRESTAMO).getId() == encargado.getId(), "ID real para prestamo");
            comprobar(PermisosUsuario.exigirUsuarioVigente(c, REGISTRAR_DEVOLUCION).getId() == encargado.getId(), "ID real para devolucion");
            comprobar(PermisosUsuario.exigirUsuarioVigente(c, REGISTRAR_ESTUDIANTE).getId() == encargado.getId(), "Encargado puede registrar estudiante");
            comprobar(!servicio.listarEstudiantes().isEmpty(), "M1 consulta encargado");

            // Sesiones obsoletas simuladas, sin UPDATE ni cambios en las cuentas.
            SesionUsuario.iniciar(new Usuario(inactivo.getId(), inactivo.getNombreUsuario(), "", inactivo.getRol(), true));
            rechazar(() -> servicio.listarEstudiantes(), "M1 rechaza cuenta inactiva en SQL");
            SesionUsuario.iniciar(new Usuario(encargado.getId(), encargado.getNombreUsuario(), "", "ADMINISTRADOR", true));
            rechazar(() -> PermisosUsuario.exigirUsuarioVigente(c, MODIFICAR_INVENTARIO), "SQL rechaza rol discrepante");
            SesionUsuario.cerrar();
            rechazar(() -> servicio.buscarEstudiante("DEMO001"), "M1 rechaza consulta despues del cierre");
            System.out.println("TOTAL: " + total + " PRUEBAS SQL DE AUTORIZACION SUPERADAS");
        } finally { SesionUsuario.cerrar(); }
    }
}
