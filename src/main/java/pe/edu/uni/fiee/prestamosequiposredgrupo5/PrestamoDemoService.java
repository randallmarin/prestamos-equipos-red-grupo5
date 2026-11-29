package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import java.time.*;
import java.util.*;

/**
 * Servicio compartido de demostración del módulo de préstamos.
 * Mantiene en memoria los préstamos abiertos y el estado actual de los equipos.
 * La persistencia SQL Server se incorporará posteriormente.
 */
public final class PrestamoDemoService {
    private static final PrestamoDemoService INSTANCIA = new PrestamoDemoService();
    public static PrestamoDemoService getInstance() { return INSTANCIA; }
    public record Alumno(int id, String codigo, String nombre) {}
    public record Equipo(int id, String codigo, String nombre, String estado, boolean activo) {}
    public record PrestamoDemo(int id, Alumno alumno, Equipo equipo,
                               LocalDateTime entrega, LocalDateTime prevista, int usuario) {}

    private final List<Alumno> alumnos = List.of(
            new Alumno(1, "20231234A", "Carlos Pérez"),
            new Alumno(2, "20235678B", "María López"));
    private final List<Equipo> equipos = List.of(
            new Equipo(1, "RT-001", "Router Cisco", "OPERATIVO", true),
            new Equipo(2, "SW-001", "Switch Cisco", "OPERATIVO", true),
            new Equipo(3, "AP-001", "Punto de acceso", "DANADO", true),
            new Equipo(4, "RT-002", "Router MikroTik", "OPERATIVO", true),
            new Equipo(5, "SW-002", "Switch inactivo", "OPERATIVO", false),
            new Equipo(6, "AP-002", "Punto de acceso", "MANTENIMIENTO", true));

    private final List<PrestamoDemo> abiertos = new ArrayList<>();
    private final Map<Integer, String> estadosActuales = new HashMap<>();

    public PrestamoDemoService() {
        equipos.forEach(e -> estadosActuales.put(e.id(), e.estado()));
        LocalDateTime ahora = LocalDateTime.now();
        abiertos.add(new PrestamoDemo(1, alumnos.get(1), equipos.get(3),
                ahora.minusDays(2), ahora.minusDays(1), 1));
    }

    public Optional<Alumno> buscarEstudiante(String codigo) {
        String filtro = codigo == null ? "" : codigo.trim();
        return alumnos.stream().filter(a -> a.codigo().equalsIgnoreCase(filtro)).findFirst();
    }

    public Optional<Equipo> buscarEquipo(String codigo) {
        String filtro = codigo == null ? "" : codigo.trim();
        return equipos.stream().filter(e -> e.codigo().equalsIgnoreCase(filtro)).findFirst();
    }

    public synchronized String motivo(Equipo equipo) {
        String estado = estadosActuales.getOrDefault(equipo.id(), equipo.estado());
        if (!equipo.activo()) return "Equipo dado de baja";
        if (!estado.equals("OPERATIVO")) return "Equipo no operativo: " + estado;
        if (abiertos.stream().anyMatch(p -> p.equipo().id() == equipo.id()))
            return "Equipo con préstamo abierto";
        return "Disponible";
    }

    public synchronized PrestamoDemo registrar(String codigoAlumno, String codigoEquipo,
                                                LocalDateTime entrega, LocalDateTime prevista) {
        Alumno alumno = buscarEstudiante(codigoAlumno)
                .orElseThrow(() -> new IllegalArgumentException("Estudiante inexistente"));
        Equipo equipo = buscarEquipo(codigoEquipo)
                .orElseThrow(() -> new IllegalArgumentException("Equipo inexistente"));
        if (entrega == null || prevista == null || prevista.isBefore(entrega))
            throw new IllegalArgumentException("Fechas inválidas");
        String disponibilidad = motivo(equipo);
        if (!disponibilidad.equals("Disponible"))
            throw new IllegalArgumentException(disponibilidad);

        int id = abiertos.stream().mapToInt(PrestamoDemo::id).max().orElse(0) + 1;
        PrestamoDemo prestamo = new PrestamoDemo(id, alumno, equipo, entrega, prevista, 1);
        abiertos.add(prestamo);
        return prestamo;
    }

    public synchronized List<PrestamoDemo> listar() {
        return List.copyOf(abiertos);
    }

    /** Cierra el préstamo abierto y actualiza la condición física del equipo. */
    public synchronized void registrarDevolucion(int idPrestamo, String condicion) {
        PrestamoDemo prestamo = abiertos.stream()
                .filter(p -> p.id() == idPrestamo)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "El préstamo no existe o ya fue devuelto."));
        abiertos.remove(prestamo);
        estadosActuales.put(prestamo.equipo().id(), condicion);
    }
}
