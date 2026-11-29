package pe.edu.uni.fiee.prestamosequiposredgrupo5.service;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Devolucion;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.PrestamoActivoDTO;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Estudiante;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Servicio de demostración para la semana 13.
 * Trabaja en memoria; la conexión SQL Server se incorporará en la semana 14.
 */
public class DevolucionService {
    private final List<PrestamoActivoDTO> prestamosActivos = new ArrayList<>();
    private final List<Devolucion> devolucionesRegistradas = new ArrayList<>();
    private int siguienteIdDevolucion = 1;

    public DevolucionService() {
        cargarDatosFicticios();
    }

    private void cargarDatosFicticios() {
        LocalDateTime ahora = LocalDateTime.now();

        Estudiante estudiante1 = new Estudiante(
                2, "20235678B", "María", "López", true);
        Equipo equipo1 = new Equipo(
                4, "RT-002", "Router", "MikroTik", "hAP ac2",
                "SN-RT002", "Laboratorio", "OPERATIVO", "", true);

        Estudiante estudiante2 = new Estudiante(
                1, "20231234A", "Carlos", "Pérez", true);
        Equipo equipo2 = new Equipo(
                2, "SW-001", "Switch", "Cisco", "Catalyst",
                "SN-SW001", "Laboratorio", "OPERATIVO", "", true);

        prestamosActivos.add(new PrestamoActivoDTO(
                1, estudiante1, equipo1, ahora.minusDays(2), ahora.minusDays(1), 1));
        prestamosActivos.add(new PrestamoActivoDTO(
                2, estudiante2, equipo2, ahora.minusDays(1), ahora.plusDays(2), 1));
    }

    public synchronized List<PrestamoActivoDTO> listarPrestamosActivos() {
        return List.copyOf(prestamosActivos);
    }

    public synchronized List<PrestamoActivoDTO> buscarPrestamosActivos(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarPrestamosActivos();
        }

        String filtro = texto.trim().toLowerCase(Locale.ROOT);
        return prestamosActivos.stream()
                .filter(p ->
                        p.getCodigoPrestamo().toLowerCase(Locale.ROOT).contains(filtro)
                        || p.getEstudiante().getCodigoUniversitario().toLowerCase(Locale.ROOT).contains(filtro)
                        || p.getNombreEstudiante().toLowerCase(Locale.ROOT).contains(filtro)
                        || p.getEquipo().getCodigoInventario().toLowerCase(Locale.ROOT).contains(filtro)
                        || p.getDescripcionEquipo().toLowerCase(Locale.ROOT).contains(filtro))
                .toList();
    }

    public synchronized Devolucion registrarDevolucion(
            int idPrestamo, LocalDate fechaDevolucion, String condicionIngresada,
            String observaciones, Usuario usuario) {

        PrestamoActivoDTO prestamo = prestamosActivos.stream()
                .filter(p -> p.getIdPrestamo() == idPrestamo)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "El préstamo no existe o ya fue devuelto."));

        if (fechaDevolucion == null) {
            throw new IllegalArgumentException("Seleccione la fecha de devolución.");
        }
        if (fechaDevolucion.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de devolución no puede ser futura.");
        }
        if (condicionIngresada == null || condicionIngresada.isBlank()) {
            throw new IllegalArgumentException("Seleccione la condición del equipo.");
        }
        if (observaciones != null && observaciones.length() > 500) {
            throw new IllegalArgumentException("Las observaciones no pueden superar 500 caracteres.");
        }
        if (usuario == null || !usuario.isActivo()) {
            throw new IllegalArgumentException("No hay un usuario activo para registrar la devolución.");
        }

        String condicion = normalizarCondicion(condicionIngresada);
        String detalle = observaciones == null ? "" : observaciones.trim();

        Devolucion devolucion = new Devolucion(
                siguienteIdDevolucion++, idPrestamo, fechaDevolucion,
                condicion, detalle, usuario);

        // En la demostración, la condición de retorno actualiza el objeto Equipo.
        prestamo.getEquipo().setEstadoFisico(condicion);
        prestamosActivos.remove(prestamo);
        devolucionesRegistradas.add(devolucion);

        return devolucion;
    }

    private String normalizarCondicion(String condicion) {
        return switch (condicion.trim().toLowerCase(Locale.ROOT)) {
            case "operativo" -> "OPERATIVO";
            case "dañado", "danado" -> "DANADO";
            case "en mantenimiento", "mantenimiento" -> "MANTENIMIENTO";
            default -> throw new IllegalArgumentException("La condición seleccionada no es válida.");
        };
    }

    public synchronized List<Devolucion> listarDevolucionesRegistradas() {
        return List.copyOf(devolucionesRegistradas);
    }
}
