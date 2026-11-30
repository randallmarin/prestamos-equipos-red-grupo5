package pe.edu.uni.fiee.prestamosequiposredgrupo5.model;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Estudiante;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Usuario;
import java.time.LocalDateTime;
import java.util.Objects;

/** Modelo común ING-16. Un préstamo cerrado conserva todos sus datos. */
public final class Prestamo {
    private final int idPrestamo;
    private final Estudiante estudiante;
    private final Equipo equipo;
    private final Usuario usuarioPrestamo;
    private final LocalDateTime fechaPrestamo;
    private final LocalDateTime fechaPrevista;
    private final LocalDateTime fechaDevolucion;
    private final String condicionRetorno;
    private final String observacionesRetorno;
    private final Usuario usuarioDevolucion;

    public Prestamo(int idPrestamo, Estudiante estudiante, Equipo equipo,
                    Usuario usuarioPrestamo, LocalDateTime fechaPrestamo,
                    LocalDateTime fechaPrevista) {
        this(idPrestamo, estudiante, equipo, usuarioPrestamo, fechaPrestamo,
                fechaPrevista, null, null, null, null);
    }

    private Prestamo(int idPrestamo, Estudiante estudiante, Equipo equipo,
                     Usuario usuarioPrestamo, LocalDateTime fechaPrestamo,
                     LocalDateTime fechaPrevista, LocalDateTime fechaDevolucion,
                     String condicionRetorno, String observacionesRetorno,
                     Usuario usuarioDevolucion) {
        this.idPrestamo = idPrestamo;
        this.estudiante = Objects.requireNonNull(estudiante);
        this.equipo = Objects.requireNonNull(equipo);
        this.usuarioPrestamo = Objects.requireNonNull(usuarioPrestamo);
        this.fechaPrestamo = Objects.requireNonNull(fechaPrestamo);
        this.fechaPrevista = Objects.requireNonNull(fechaPrevista);
        if (fechaPrevista.isBefore(fechaPrestamo))
            throw new IllegalArgumentException("Fecha prevista anterior al préstamo.");
        this.fechaDevolucion = fechaDevolucion;
        this.condicionRetorno = condicionRetorno;
        this.observacionesRetorno = observacionesRetorno;
        this.usuarioDevolucion = usuarioDevolucion;
    }

    public int getIdPrestamo() { return idPrestamo; }
    public Estudiante getEstudiante() { return estudiante; }
    public Equipo getEquipo() { return equipo; }
    public Usuario getUsuarioPrestamo() { return usuarioPrestamo; }
    public LocalDateTime getFechaPrestamo() { return fechaPrestamo; }
    public LocalDateTime getFechaPrevista() { return fechaPrevista; }
    public LocalDateTime getFechaDevolucion() { return fechaDevolucion; }
    public String getCondicionRetorno() { return condicionRetorno; }
    public String getObservacionesRetorno() { return observacionesRetorno; }
    public Usuario getUsuarioDevolucion() { return usuarioDevolucion; }
    public boolean isAbierto() { return fechaDevolucion == null; }

    public String getEstado() {
        if (!isAbierto()) return "DEVUELTO";
        return estadoAbierto(fechaPrevista);
    }

    public static String estadoAbierto(LocalDateTime fechaPrevista) {
        return fechaPrevista.isBefore(LocalDateTime.now()) ? "VENCIDO" : "ACTIVO";
    }

    /** Crea la versión cerrada del mismo préstamo; el servicio la guarda. */
    public Prestamo cerrar(LocalDateTime fecha, String condicion, String observaciones,
                           Usuario usuario) {
        if (!isAbierto()) throw new IllegalArgumentException("El préstamo ya fue devuelto.");
        if (fecha == null || fecha.isBefore(fechaPrestamo) || fecha.isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("Fecha de devolución inválida.");
        if (condicion == null || !java.util.Set.of("OPERATIVO", "DANADO", "MANTENIMIENTO").contains(condicion))
            throw new IllegalArgumentException("Condición de retorno inválida.");
        if (usuario == null || !usuario.isActivo())
            throw new IllegalArgumentException("Se requiere un usuario activo.");
        if (observaciones != null && observaciones.length() > 500)
            throw new IllegalArgumentException("Las observaciones no pueden superar 500 caracteres.");
        return new Prestamo(idPrestamo, estudiante, equipo, usuarioPrestamo,
                fechaPrestamo, fechaPrevista, fecha, condicion,
                observaciones == null ? "" : observaciones.trim(), usuario);
    }
}
