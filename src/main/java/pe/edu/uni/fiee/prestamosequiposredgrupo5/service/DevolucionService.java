package pe.edu.uni.fiee.prestamosequiposredgrupo5.service;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.PrestamoDemoService;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Devolucion;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Prestamo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.PrestamoActivoDTO;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Usuario;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/** Adaptador M4: utiliza el registro único de préstamos, sin listas duplicadas. */
public class DevolucionService {
    private final PrestamoDemoService prestamos = PrestamoDemoService.getInstance();

    public List<PrestamoActivoDTO> listarPrestamosActivos() {
        return prestamos.listarPrestamosAbiertos().stream()
                .map(p -> new PrestamoActivoDTO(p.getIdPrestamo(), p.getEstudiante(), p.getEquipo(),
                        p.getFechaPrestamo(), p.getFechaPrevista(), p.getUsuarioPrestamo().getId()))
                .toList();
    }

    public List<PrestamoActivoDTO> buscarPrestamosActivos(String texto) {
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

    public Devolucion registrarDevolucion(int idPrestamo, LocalDate fechaDevolucion,
            String condicionIngresada, String observaciones, Usuario usuario) {
        Prestamo p = prestamos.buscarPrestamo(idPrestamo)
                .orElseThrow(() -> new IllegalArgumentException("El préstamo no existe."));
        if (!p.isAbierto()) throw new IllegalArgumentException("El préstamo ya fue devuelto.");
        if (fechaDevolucion == null)
            throw new IllegalArgumentException("Seleccione la fecha de devolución.");
        LocalDateTime ahora = LocalDateTime.now();
        if (fechaDevolucion.isAfter(ahora.toLocalDate()))
            throw new IllegalArgumentException("La fecha de devolución no puede ser futura.");
        if (fechaDevolucion.isBefore(p.getFechaPrestamo().toLocalDate()))
            throw new IllegalArgumentException("La devolución no puede ser anterior al préstamo.");

        // DatePicker solo captura día: hoy usa hora actual; un día anterior usa
        // 00:00, salvo que coincida con el día del préstamo (hora del préstamo).
        LocalDateTime fecha = fechaDevolucion.equals(ahora.toLocalDate())
                ? ahora : fechaDevolucion.atStartOfDay();
        if (fecha.isBefore(p.getFechaPrestamo()) &&
                fechaDevolucion.equals(p.getFechaPrestamo().toLocalDate()) &&
                !fechaDevolucion.equals(ahora.toLocalDate()))
            fecha = p.getFechaPrestamo();
        Prestamo cerrado = prestamos.registrarDevolucion(idPrestamo, fecha,
                normalizarCondicion(condicionIngresada), observaciones, usuario);
        return convertir(cerrado);
    }

    private String normalizarCondicion(String condicion) {
        if (condicion == null || condicion.isBlank())
            throw new IllegalArgumentException("Seleccione la condición del equipo.");
        return switch (condicion.trim().toLowerCase(Locale.ROOT)) {
            case "operativo" -> "OPERATIVO";
            case "dañado", "danado" -> "DANADO";
            case "en mantenimiento", "mantenimiento" -> "MANTENIMIENTO";
            default -> throw new IllegalArgumentException("La condición seleccionada no es válida.");
        };
    }

    private Devolucion convertir(Prestamo p) {
        // Una sola devolución por préstamo. El DTO conserva la firma anterior.
        return new Devolucion(p.getIdPrestamo(), p.getIdPrestamo(),
                p.getFechaDevolucion().toLocalDate(), p.getCondicionRetorno(),
                p.getObservacionesRetorno(), p.getUsuarioDevolucion());
    }

    public List<Devolucion> listarDevolucionesRegistradas() {
        return prestamos.listarHistorial().stream().filter(p -> !p.isAbierto())
                .map(this::convertir).toList();
    }
}
