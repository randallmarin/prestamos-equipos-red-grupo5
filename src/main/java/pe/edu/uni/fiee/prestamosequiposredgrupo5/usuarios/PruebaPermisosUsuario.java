package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import static pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario.Permiso.*;

public final class PruebaPermisosUsuario {
    private static int total;
    private static void comprobar(boolean ok, String nombre) {
        if (!ok) throw new AssertionError(nombre);
        total++;
        System.out.println("OK: " + nombre);
    }
    private static void rechazar(Runnable accion, String nombre) {
        try { accion.run(); } catch (SecurityException e) { comprobar(true, nombre); return; }
        throw new AssertionError("No se rechazo: " + nombre);
    }
    public static void main(String[] args) {
        try {
            SesionUsuario.cerrar();
            comprobar(!PermisosUsuario.puedeConsultarReportes(), "Sin sesion");
            rechazar(() -> PermisosUsuario.exigir(REGISTRAR_PRESTAMO), "Rechazo sin sesion");
            SesionUsuario.iniciar(new Usuario(1, "admin_demo", "", "ADMINISTRADOR", true));
            for (var p : PermisosUsuario.Permiso.values()) comprobar(PermisosUsuario.puede(p), "Administrador " + p);
            comprobar(PermisosUsuario.exigir(MODIFICAR_INVENTARIO).getId() == 1, "ID administrador");
            comprobar(!PermisosUsuario.puede(null), "Permiso desconocido");
            SesionUsuario.iniciar(new Usuario(2, "encargado_demo", "", "ENCARGADO", true));
            for (var p : PermisosUsuario.Permiso.values()) comprobar(PermisosUsuario.puede(p) == (p != MODIFICAR_INVENTARIO), "Encargado " + p);
            rechazar(() -> PermisosUsuario.exigir(MODIFICAR_INVENTARIO), "Encargado no modifica inventario");
            comprobar(PermisosUsuario.exigir(REGISTRAR_DEVOLUCION).getId() == 2, "ID devolucion");
            SesionUsuario.obtenerUsuario().orElseThrow().setRol("ADMINISTRADOR");
            comprobar(!PermisosUsuario.puedeModificarInventario(), "Copia de sesion no eleva privilegios");
            SesionUsuario.iniciar(new Usuario(3, "otro", "", "INVITADO", true));
            comprobar(!PermisosUsuario.puedeConsultarReportes(), "Rol desconocido rechazado");
            SesionUsuario.cerrar();
            try {
                SesionUsuario.iniciar(new Usuario(4, "inactivo", "", "ENCARGADO", false));
                throw new AssertionError("Usuario inactivo aceptado");
            } catch (IllegalArgumentException e) { comprobar(true, "Usuario inactivo rechazado"); }
            SesionUsuario.iniciar(new Usuario(0, "sinid", "", "ADMINISTRADOR", true));
            comprobar(!PermisosUsuario.puedeModificarInventario(), "ID invalido rechazado");
            SesionUsuario.cerrar();
            comprobar(!PermisosUsuario.puedeRegistrarDevolucion(), "Cierre de sesion");
            System.out.println("TOTAL: " + total + " PRUEBAS SUPERADAS");
        } finally { SesionUsuario.cerrar(); }
    }
}
