package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Prestamo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Estudiante;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Usuario;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Fuente única de datos ficticios para M3, M4 y las consultas M5.
 * Vive durante una ejecución de la aplicación; no usa SQL Server.
 */
public final class PrestamoDemoService {
    private static final PrestamoDemoService INSTANCIA = new PrestamoDemoService();
    public static PrestamoDemoService getInstance() { return INSTANCIA; }

    private final List<Estudiante> estudiantes = List.of(
            new Estudiante(1, "20231234A", "Carlos", "Pérez", true),
            new Estudiante(2, "20235678B", "María", "López", true));
    private final List<Equipo> equipos = List.of(
            equipo(1, "RT-001", "ROUTER", "Cisco", "OPERATIVO", true),
            equipo(2, "SW-001", "SWITCH", "Cisco", "OPERATIVO", true),
            equipo(3, "AP-001", "PUNTO_ACCESO", "", "DANADO", true),
            equipo(4, "RT-002", "ROUTER", "MikroTik", "OPERATIVO", true),
            equipo(5, "SW-002", "SWITCH", "", "OPERATIVO", false),
            equipo(6, "AP-002", "PUNTO_ACCESO", "", "MANTENIMIENTO", true));
    private final Usuario usuarioDemo = new Usuario(1, "admin-demo", "", "ADMIN", true);
    private final Map<Integer, Prestamo> historial = new LinkedHashMap<>();
    private int siguienteId = 1;

    private PrestamoDemoService() {
        LocalDateTime ahora = LocalDateTime.now();
        registrarPrestamo("20235678B", "RT-002", ahora.minusDays(2),
                ahora.minusDays(1), usuarioDemo);
    }

    private static Equipo equipo(int id, String codigo, String tipo, String marca,
                                 String estado, boolean activo) {
        return new Equipo(id, codigo, tipo, marca, "", "", "Laboratorio", estado, "", activo);
    }

    public synchronized Optional<Estudiante> buscarEstudiante(String codigo) {
        String filtro = codigo == null ? "" : codigo.trim();
        return estudiantes.stream().filter(e -> e.getCodigoUniversitario().equalsIgnoreCase(filtro)).findFirst();
    }

    public synchronized Optional<Equipo> buscarEquipo(String codigo) {
        String filtro = codigo == null ? "" : codigo.trim();
        return equipos.stream().filter(e -> e.getCodigoInventario().equalsIgnoreCase(filtro)).findFirst();
    }

    public synchronized String motivo(Equipo equipo) {
        if (equipo == null) return "Equipo inexistente";
        Equipo actual = equipos.stream().filter(e -> e.getIdEquipo() == equipo.getIdEquipo())
                .findFirst().orElse(null);
        if (actual == null) return "Equipo inexistente";
        if (!actual.isActivo()) return "Equipo dado de baja";
        if (!"OPERATIVO".equals(actual.getEstadoFisico()))
            return "Equipo no operativo: " + actual.getEstadoFisico();
        if (historial.values().stream().anyMatch(p -> p.isAbierto()
                && p.getEquipo().getIdEquipo() == actual.getIdEquipo()))
            return "Equipo con préstamo abierto";
        return "Disponible";
    }

    public synchronized Prestamo registrarPrestamo(String codigoEstudiante, String codigoEquipo,
            LocalDateTime fechaPrestamo, LocalDateTime fechaPrevista, Usuario usuario) {
        Estudiante estudiante = buscarEstudiante(codigoEstudiante)
                .orElseThrow(() -> new IllegalArgumentException("Estudiante inexistente"));
        Equipo equipo = buscarEquipo(codigoEquipo)
                .orElseThrow(() -> new IllegalArgumentException("Equipo inexistente"));
        if (!estudiante.isActivo()) throw new IllegalArgumentException("Estudiante inactivo");
        if (usuario == null || !usuario.isActivo())
            throw new IllegalArgumentException("Se requiere un usuario activo");
        if (fechaPrestamo == null || fechaPrevista == null || fechaPrevista.isBefore(fechaPrestamo))
            throw new IllegalArgumentException("Fechas inválidas");
        String disponibilidad = motivo(equipo);
        if (!"Disponible".equals(disponibilidad)) throw new IllegalArgumentException(disponibilidad);
        Prestamo prestamo = new Prestamo(siguienteId++, estudiante, equipo, usuario,
                fechaPrestamo, fechaPrevista);
        historial.put(prestamo.getIdPrestamo(), prestamo);
        return prestamo;
    }

    /** Compatibilidad de nombre y parámetros para el prototipo de Diego. */
    public synchronized Prestamo registrar(String codigoEstudiante, String codigoEquipo,
            LocalDateTime fechaPrestamo, LocalDateTime fechaPrevista) {
        return registrarPrestamo(codigoEstudiante, codigoEquipo, fechaPrestamo, fechaPrevista, usuarioDemo);
    }

    /** Incluye activos y vencidos, nunca devueltos. */
    public synchronized List<Prestamo> listarPrestamosAbiertos() {
        return historial.values().stream().filter(Prestamo::isAbierto).toList();
    }

    public synchronized List<Prestamo> listar() { return listarPrestamosAbiertos(); }

    public synchronized Optional<Prestamo> buscarPrestamo(int idPrestamo) {
        return Optional.ofNullable(historial.get(idPrestamo));
    }

    public synchronized List<Prestamo> listarHistorial() {
        return List.copyOf(historial.values());
    }

    public synchronized Prestamo registrarDevolucion(int idPrestamo, LocalDateTime fecha,
            String condicion, String observaciones, Usuario usuario) {
        Prestamo abierto = buscarPrestamo(idPrestamo)
                .orElseThrow(() -> new IllegalArgumentException("El préstamo no existe."));
        Prestamo cerrado = abierto.cerrar(fecha, condicion, observaciones, usuario);
        // Toda validación ocurre antes de modificar el historial o el equipo.
        abierto.getEquipo().setEstadoFisico(cerrado.getCondicionRetorno());
        historial.put(idPrestamo, cerrado);
        return cerrado;
    }
}
