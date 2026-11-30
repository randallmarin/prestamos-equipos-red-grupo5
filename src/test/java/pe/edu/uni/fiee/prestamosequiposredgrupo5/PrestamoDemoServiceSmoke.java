package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Prestamo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.DevolucionService;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Usuario;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Prueba reproducible sin JavaFX ni SQL. Ejecutar en una JVM nueva. */
public final class PrestamoDemoServiceSmoke {
    private static int verificaciones;
    private static void comprobar(boolean resultado, String mensaje) {
        if (!resultado) throw new AssertionError(mensaje);
        verificaciones++;
    }
    private static void rechazar(Runnable operacion) {
        try { operacion.run(); } catch (IllegalArgumentException e) { verificaciones++; return; }
        throw new AssertionError("Se esperaba rechazo de la operación");
    }

    public static void main(String[] args) {
        var s = PrestamoDemoService.getInstance();
        var d = new DevolucionService();
        var u = new Usuario(1, "admin-demo", "", "ADMIN", true);
        var hoy = LocalDate.now();
        var inicio = hoy.atStartOfDay();
        var fin = inicio.plusDays(1);
        comprobar(s == PrestamoDemoService.getInstance(), "Instancia única");
        comprobar(s.buscarPrestamo(1).orElseThrow().getEstado().equals("VENCIDO"), "Vencido inicial");
        for (String codigo : new String[]{"AP-001", "SW-002", "AP-002", "RT-002"})
            rechazar(() -> s.registrarPrestamo("20231234A", codigo, inicio, fin, u));
        rechazar(() -> s.registrarPrestamo("inexistente", "RT-001", inicio, fin, u));
        rechazar(() -> s.registrarPrestamo("20231234A", "RT-001", inicio, inicio.minusDays(1), u));
        Prestamo p = s.registrarPrestamo("20231234A", "RT-001", inicio, fin, u);
        int id = p.getIdPrestamo();
        comprobar(d.buscarPrestamosActivos("RT-001").stream().anyMatch(a -> a.getIdPrestamo() == id), "M4 ve préstamo M3");
        rechazar(() -> s.registrar("20231234A", "RT-001", inicio, fin));
        rechazar(() -> d.registrarDevolucion(id, hoy.minusDays(1), "Operativo", "", u));
        rechazar(() -> d.registrarDevolucion(id, hoy.plusDays(1), "Operativo", "", u));
        rechazar(() -> d.registrarDevolucion(id, hoy, null, "", u));
        rechazar(() -> d.registrarDevolucion(id, hoy, "Operativo", "x".repeat(501), u));
        rechazar(() -> d.registrarDevolucion(id, hoy, "Operativo", "", new Usuario(2,"inactivo","","ADMIN",false)));
        comprobar(s.buscarPrestamo(id).orElseThrow().isAbierto(), "Rechazos no cierran préstamo");
        d.registrarDevolucion(id, hoy, "Operativo", "Sin daño", u);
        var cerrado = s.buscarPrestamo(id).orElseThrow();
        comprobar("DEVUELTO".equals(cerrado.getEstado()), "Historial conserva préstamo");
        comprobar(cerrado.getFechaDevolucion() != null && cerrado.getUsuarioDevolucion().getId() == 1
                && "Sin daño".equals(cerrado.getObservacionesRetorno()), "Datos de cierre");
        comprobar(s.listarPrestamosAbiertos().stream().noneMatch(a -> a.getIdPrestamo() == id), "No figura abierto");
        comprobar("Disponible".equals(s.motivo(p.getEquipo())), "Retorno operativo libera equipo");
        rechazar(() -> d.registrarDevolucion(id, hoy, "Operativo", "", u));
        comprobar(new DevolucionService().listarDevolucionesRegistradas().size() == 1, "Historial compartido entre controladores");
        var nuevo = s.registrar("20231234A", "RT-001", inicio, fin);
        comprobar(nuevo.getIdPrestamo() > id, "ID no reutilizado");
        d.registrarDevolucion(nuevo.getIdPrestamo(), hoy, "Dañado", "Daño de prueba", u);
        comprobar("DANADO".equals(s.buscarEquipo("RT-001").orElseThrow().getEstadoFisico()), "Condición actualizada");
        rechazar(() -> s.registrar("20231234A", "RT-001", inicio, fin));
        comprobar(s.listarHistorial().size() == 3, "Historial completo");
        System.out.println("OK: " + verificaciones + " verificaciones");
    }
}
