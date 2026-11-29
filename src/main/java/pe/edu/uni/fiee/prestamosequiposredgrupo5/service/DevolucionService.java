package pe.edu.uni.fiee.prestamosequiposredgrupo5.service;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.PrestamoDemoService;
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
 * Servicio de devoluciones integrado con el servicio compartido de préstamos.
 * Los datos siguen siendo ficticios y viven en memoria durante la ejecución.
 */
public class DevolucionService {
    private final PrestamoDemoService prestamos = PrestamoDemoService.getInstance();
    private final List<Devolucion> devolucionesRegistradas = new ArrayList<>();
    private int siguienteIdDevolucion = 1;

    public synchronized List<PrestamoActivoDTO> listarPrestamosActivos() {
        return prestamos.listar().stream().map(this::convertir).toList();
    }

    public synchronized List<PrestamoActivoDTO> buscarPrestamosActivos(String texto) {
        if (texto == null || texto.isBlank()) return listarPrestamosActivos();
        String filtro = texto.trim().toLowerCase(Locale.ROOT);
        return listarPrestamosActivos().stream()
                .filter(p -> p.getCodigoPrestamo().toLowerCase(Locale.ROOT).contains(filtro)
                        || p.getEstudiante().getCodigoUniversitario().toLowerCase(Locale.ROOT).contains(filtro)
                        || p.getNombreEstudiante().toLowerCase(Locale.ROOT).contains(filtro)
                        || p.getEquipo().getCodigoInventario().toLowerCase(Locale.ROOT).contains(filtro)
                        || p.getDescripcionEquipo().toLowerCase(Locale.ROOT).contains(filtro))
                .toList();
    }

    private PrestamoActivoDTO convertir(PrestamoDemoService.PrestamoDemo p) {
        String[] nombre = p.alumno().nombre().trim().split("\\s+", 2);
        String nombres = nombre.length > 0 ? nombre[0] : "";
        String apellidos = nombre.length > 1 ? nombre[1] : "";
        Estudiante estudiante = new Estudiante(
                p.alumno().id(), p.alumno().codigo(), nombres, apellidos, true);

        PrestamoDemoService.Equipo origen = p.equipo();
        Equipo equipo = new Equipo(origen.id(), origen.codigo(), "Equipo",
                origen.nombre(), "", "", "Laboratorio", origen.estado(), "", origen.activo());

        return new PrestamoActivoDTO(p.id(), estudiante, equipo,
                p.entrega(), p.prevista(), p.usuario());
    }

    public synchronized Devolucion registrarDevolucion(
            int idPrestamo, LocalDate fechaDevolucion, String condicionIngresada,
            String observaciones, Usuario usuario) {

        PrestamoDemoService.PrestamoDemo prestamo = prestamos.listar().stream()
                .filter(p -> p.id() == idPrestamo)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "El préstamo no existe o ya fue devuelto."));

        if (fechaDevolucion == null)
            throw new IllegalArgumentException("Seleccione la fecha de devolución.");
        if (fechaDevolucion.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("La fecha de devolución no puede ser futura.");
        if (condicionIngresada == null || condicionIngresada.isBlank())
            throw new IllegalArgumentException("Seleccione la condición del equipo.");
        if (observaciones != null && observaciones.length() > 500)
            throw new IllegalArgumentException("Las observaciones no pueden superar 500 caracteres.");
        if (usuario == null || !usuario.isActivo())
            throw new IllegalArgumentException("No hay un usuario activo para registrar la devolución.");

        String condicion = normalizarCondicion(condicionIngresada);
        String detalle = observaciones == null ? "" : observaciones.trim();

        Devolucion devolucion = new Devolucion(siguienteIdDevolucion++, idPrestamo,
                fechaDevolucion, condicion, detalle, usuario);

        // Cierra el mismo préstamo que registró el módulo de préstamos.
        prestamos.registrarDevolucion(idPrestamo, condicion);
        devolucionesRegistradas.add(devolucion);
        return devolucion;
    }

    private String normalizarCondicion(String condicion) {
        return switch (condicion.trim().toLowerCase(Locale.ROOT)) {
            case "operativo" -> "OPERATIVO";
            case "dañado", "danado" -> "DANADO";
            case "en mantenimiento", "mantenimiento" -> "MANTENIMIENTO";
            default -> throw new IllegalArgumentException(
                    "La condición seleccionada no es válida.");
        };
    }

    public synchronized List<Devolucion> listarDevolucionesRegistradas() {
        return List.copyOf(devolucionesRegistradas);
    }
}
