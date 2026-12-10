import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.*;
import java.util.UUID;

public class PruebaCierreM1 {
    private static int total;
    @FunctionalInterface interface Accion { void ejecutar() throws Exception; }
    static void ok(boolean condicion, String caso) {
        if (!condicion) throw new AssertionError(caso);
        System.out.println("OK " + (++total) + ": " + caso);
    }
    static void invalido(Accion a, String caso) throws Exception {
        try { a.ejecutar(); }
        catch (IllegalArgumentException e) { ok(true, caso); return; }
        throw new AssertionError("No se rechazo: " + caso);
    }
    static void registrarYConsultar(Usuario usuario, String codigo, String rol) throws Exception {
        SesionUsuario.iniciar(usuario);
        ServicioEstudiantes servicio = new ServicioEstudiantes();
        Estudiante e = new Estudiante(0, codigo, "Prueba P53", rol, true);
        ok(servicio.registrarEstudiante(e) && e.getId() > 0, rol + " registra " + codigo);
        var encontrado = new ServicioEstudiantes().buscarEstudiante(codigo);
        ok(encontrado.isPresent() && encontrado.get().getId() == e.getId()
                && "Prueba P53".equals(encontrado.get().getNombres())
                && rol.equals(encontrado.get().getApellidos()),
                rol + " consulta persistente " + codigo);
        ok(!servicio.registrarEstudiante(new Estudiante(0, codigo, "Prueba P53", rol, true)),
                rol + " rechaza duplicado");
    }
    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !"--demo".equals(args[0]))
            throw new IllegalArgumentException("Solo base local con datos ficticios: usar --demo");
        try (var c = ConexionBD.conectar(); var st = c.createStatement();
             var rs = st.executeQuery("SELECT DB_NAME()")) {
            if (!rs.next() || !"PrestamosEquiposRed".equalsIgnoreCase(rs.getString(1)))
                throw new IllegalStateException("Base demo esperada: PrestamosEquiposRed");
        }
        ServicioAutenticacion auth = new ServicioAutenticacion();
        try {
            SesionUsuario.cerrar();
            // Claves publicadas exclusivamente para cuentas ficticias de db/datos-prueba.sql.
            Usuario admin = auth.autenticar("admin_demo", "DemoAdmin2026!").orElseThrow();
            Usuario encargado = auth.autenticar("encargado_demo", "DemoEncargado2026!").orElseThrow();
            ok(admin.isActivo() && "ADMINISTRADOR".equals(admin.getRol()), "login SQL administrador");
            ok(encargado.isActivo() && "ENCARGADO".equals(encargado.getRol()), "login SQL encargado");
            ok(auth.autenticar("admin_demo", "P53-incorrecta").isEmpty(), "rechaza contrasena incorrecta");
            ok(auth.autenticar("inactivo_demo", "DemoEncargado2026!").isEmpty(), "rechaza cuenta inactiva");
            ok(auth.autenticar("", "P53").isEmpty(), "rechaza usuario vacio");
            ok(auth.autenticar("admin_demo", "").isEmpty(), "rechaza contrasena vacia");
            String sufijo = UUID.randomUUID().toString().substring(0,8).toUpperCase(java.util.Locale.ROOT);
            registrarYConsultar(admin, "P53A-" + sufijo, "ADMINISTRADOR");
            registrarYConsultar(encargado, "P53E-" + sufijo, "ENCARGADO");
            ServicioEstudiantes servicio = new ServicioEstudiantes();
            invalido(() -> servicio.registrarEstudiante(new Estudiante(0, "", "", "", true)),
                    "rechaza registro con campos vacios");
            ok(servicio.buscarEstudiante("P53X-" + sufijo).isEmpty(), "busqueda de estudiante inexistente");
            invalido(() -> servicio.buscarEstudiante(" "), "rechaza busqueda vacia");
            System.out.println("TOTAL: " + total + "/15 PRUEBAS DE CIERRE P53 SUPERADAS");
            if (total != 15) throw new AssertionError("Conteo inesperado");
            System.out.println("Se conservan dos estudiantes ficticios P53A/P53E como evidencia; no se borran datos.");
        } finally { SesionUsuario.cerrar(); }
    }
}
