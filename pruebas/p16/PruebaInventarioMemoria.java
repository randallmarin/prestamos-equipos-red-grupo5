import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;

public class PruebaInventarioMemoria {

    private static int aprobadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {

        InventarioMemoria inventario = new InventarioMemoria();

        System.out.println("==========================================");
        System.out.println(" P16 - PRUEBAS DE INVENTARIO EN MEMORIA");
        System.out.println(" UNI - FIEE - CIB02 - GRUPO 5");
        System.out.println(" Responsable: Jose Velarde");
        System.out.println("==========================================");

        Equipo router = new Equipo(
                0, "RT-001", "ROUTER",
                "Cisco", "ISR 1100", "DEMO-001",
                "Lab A", "OPERATIVO", "", true);

        Equipo switchRed = new Equipo(
                0, "SW-002", "SWITCH",
                "TP-Link", "TL-SG108", "DEMO-002",
                "Lab A", "OPERATIVO", "", true);

        Equipo puntoAcceso = new Equipo(
                0, "AP-003", "PUNTO_ACCESO",
                "Ubiquiti", "UniFi AP", "DEMO-003",
                "Lab B", "OPERATIVO", "", true);

        verificar("01 - Registrar router",
                inventario.registrarEquipo(router));

        verificar("02 - Registrar switch",
                inventario.registrarEquipo(switchRed));

        verificar("03 - Registrar punto de acceso",
                inventario.registrarEquipo(puntoAcceso));

        verificar("04 - Rechazar codigo duplicado",
                !inventario.registrarEquipo(router));

        Equipo encontrado = inventario.buscarEquipo("RT-001");

        verificar("05 - Buscar equipo existente",
                encontrado != null
                && "Cisco".equals(encontrado.getMarca()));

        verificar("06 - Buscar equipo inexistente",
                inventario.buscarEquipo("NO-EXISTE") == null);

        verificar("07 - Listar tres equipos registrados",
                inventario.listarEquipos().size() == 3);

        verificar("08 - Validar cantidad de equipos",
                inventario.cantidadEquipos() == 3);

        Equipo incompleto = new Equipo();
        incompleto.setCodigoInventario("RT-004");

        verificar("09 - Rechazar campos obligatorios vacios",
                !inventario.registrarEquipo(incompleto));

        Equipo tipoInvalido = new Equipo(
                0, "XX-005", "IMPRESORA",
                "HP", "LaserJet", "",
                "Lab A", "OPERATIVO", "", true);

        verificar("10 - Rechazar tipo invalido",
                !inventario.registrarEquipo(tipoInvalido));

        Equipo estadoInvalido = new Equipo(
                0, "RT-006", "ROUTER",
                "Cisco", "ISR 1100", "",
                "Lab A", "DESCONOCIDO", "", true);

        verificar("11 - Rechazar estado fisico invalido",
                !inventario.registrarEquipo(estadoInvalido));

        verificar("12 - Buscar sin distinguir mayusculas",
                inventario.buscarEquipo("rt-001") != null);

        System.out.println();
        System.out.println("EQUIPOS REGISTRADOS:");

        for (Equipo equipo : inventario.listarEquipos()) {

            System.out.printf(
                    "ID: %d | %s | %s | %s | %s%n",
                    equipo.getIdEquipo(),
                    equipo.getCodigoInventario(),
                    equipo.getTipo(),
                    equipo.getMarca(),
                    equipo.getEstadoFisico());
        }

        System.out.println();
        System.out.println("==========================================");
        System.out.println("Pruebas aprobadas: " + aprobadas);
        System.out.println("Pruebas fallidas: " + fallidas);
        System.out.println("Total de pruebas: "
                + (aprobadas + fallidas));
        System.out.println("==========================================");

        if (fallidas > 0) {
            throw new AssertionError("VALIDACION P16 FALLIDA");
        }

        System.out.println("VALIDACION P16 EXITOSA");
    }

    private static void verificar(String nombre,
                                  boolean resultado) {

        if (resultado) {
            aprobadas++;
            System.out.println("[APROBADO] " + nombre);
        } else {
            fallidas++;
            System.out.println("[FALLIDO] " + nombre);
        }
    }
}