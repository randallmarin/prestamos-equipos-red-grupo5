import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.EquipoService;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.SesionUsuario;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Usuario;

import java.sql.Connection;
import java.lang.reflect.Proxy;
import java.util.function.Consumer;

public class PruebaValidacionesInventario {

    private static int aprobadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {
        SesionUsuario.iniciar(new Usuario(1, "p21_demo", "", "ADMINISTRADOR", true));
        try {
            ejecutarPruebas();
        } finally {
            SesionUsuario.cerrar();
        }
    }

    private static void ejecutarPruebas() {

        // Conexion simulada: impide cualquier operacion SQL.
        Connection conexion = (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, metodo, argumentos) -> {
                    throw new AssertionError(
                            "La entrada invalida llego a JDBC: "
                            + metodo.getName());
                });

        EquipoService servicio = new EquipoService(conexion);

        System.out.println("==========================================");
        System.out.println(" P21 - VALIDACIONES DE INVENTARIO");
        System.out.println(" UNI - FIEE - CIB02 - GRUPO 5");
        System.out.println(" Responsable: Jose Velarde");
        System.out.println("==========================================");

        probar(servicio, "01 - Codigo vacio",
                e -> e.setCodigoInventario(""));

        probar(servicio, "02 - Codigo mayor a 30 caracteres",
                e -> e.setCodigoInventario("A".repeat(31)));

        probar(servicio, "03 - Marca vacia",
                e -> e.setMarca(""));

        probar(servicio, "04 - Marca mayor a 50 caracteres",
                e -> e.setMarca("A".repeat(51)));

        probar(servicio, "05 - Modelo vacio",
                e -> e.setModelo(""));

        probar(servicio, "06 - Modelo mayor a 80 caracteres",
                e -> e.setModelo("A".repeat(81)));

        probar(servicio, "07 - Numero de serie mayor a 80",
                e -> e.setNumeroSerie("A".repeat(81)));

        probar(servicio, "08 - Ubicacion mayor a 100",
                e -> e.setUbicacion("A".repeat(101)));

        probar(servicio, "09 - Observaciones mayores a 500",
                e -> e.setObservaciones("A".repeat(501)));

        probar(servicio, "10 - Tipo no permitido",
                e -> e.setTipo("IMPRESORA"));

        probar(servicio, "11 - Tipo nulo",
                e -> e.setTipo(null));

        probar(servicio, "12 - Estado fisico no permitido",
                e -> e.setEstadoFisico("DESCONOCIDO"));

        probar(servicio, "13 - Estado fisico nulo",
                e -> e.setEstadoFisico(null));

        probar(servicio, "14 - Codigo con espacios vacios",
                e -> e.setCodigoInventario("   "));

        probar(servicio, "15 - Marca nula",
                e -> e.setMarca(null));

        probar(servicio, "16 - Modelo nulo",
                e -> e.setModelo(null));

        System.out.println();
        System.out.println("==========================================");
        System.out.println("Pruebas aprobadas: " + aprobadas);
        System.out.println("Pruebas fallidas: " + fallidas);
        System.out.println("Total de pruebas: "
                + (aprobadas + fallidas));
        System.out.println("==========================================");

        if (fallidas > 0) {
            throw new AssertionError("VALIDACION P21 FALLIDA");
        }

        System.out.println("VALIDACION P21 EXITOSA");
    }

    private static Equipo equipoValido() {

        return new Equipo(
                1, "P21-DEMO-01", "ROUTER",
                "Cisco", "ISR 1100",
                "DEMO-SERIE", "Lab A",
                "OPERATIVO", "", true);
    }

    private static void probar(
            EquipoService servicio,
            String nombre,
            Consumer<Equipo> modificar) {

        Equipo equipo = equipoValido();
        modificar.accept(equipo);

        verificar(nombre + " [REGISTRO]",
                () -> servicio.registrarEquipo(equipo));

        verificar(nombre + " [ACTUALIZACION]",
                () -> servicio.actualizarEquipo(equipo));
    }

    @FunctionalInterface
    private interface Operacion {
        void ejecutar() throws Exception;
    }

    private static void verificar(
            String nombre, Operacion operacion) {

        try {

            operacion.ejecutar();

            fallidas++;
            System.out.println("[FALLIDO] " + nombre
                    + " - Entrada invalida aceptada");

        } catch (IllegalArgumentException e) {

            aprobadas++;
            System.out.println("[APROBADO] " + nombre);

        } catch (Exception | AssertionError e) {

            fallidas++;
            System.out.println("[FALLIDO] " + nombre
                    + " - " + e.getMessage());
        }
    }
}