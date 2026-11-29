package pe.edu.uni.fiee.prestamosequiposredgrupo5.model;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Estudiante;

import java.time.LocalDateTime;

/**
 * Vista temporal de un préstamo activo para el módulo de devoluciones.
 * Se reemplazará/adaptará al contrato Prestamo.java cuando se integre
 * la clase definitiva del módulo de préstamos.
 */
public class PrestamoActivoDTO {
    private final int idPrestamo;
    private final Estudiante estudiante;
    private final Equipo equipo;
    private final LocalDateTime fechaPrestamo;
    private final LocalDateTime fechaPrevista;
    private final int idUsuarioPrestamo;

    public PrestamoActivoDTO(int idPrestamo, Estudiante estudiante, Equipo equipo,
                             LocalDateTime fechaPrestamo, LocalDateTime fechaPrevista,
                             int idUsuarioPrestamo) {
        this.idPrestamo = idPrestamo;
        this.estudiante = estudiante;
        this.equipo = equipo;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaPrevista = fechaPrevista;
        this.idUsuarioPrestamo = idUsuarioPrestamo;
    }

    public int getIdPrestamo() { return idPrestamo; }
    public String getCodigoPrestamo() { return String.format("PRE-%03d", idPrestamo); }
    public Estudiante getEstudiante() { return estudiante; }
    public String getNombreEstudiante() { return estudiante.getNombreCompleto(); }
    public Equipo getEquipo() { return equipo; }
    public String getDescripcionEquipo() { return equipo.toString(); }
    public LocalDateTime getFechaPrestamo() { return fechaPrestamo; }
    public LocalDateTime getFechaPrevista() { return fechaPrevista; }
    public int getIdUsuarioPrestamo() { return idUsuarioPrestamo; }

    public String getEstado() {
        return fechaPrevista.toLocalDate().isBefore(java.time.LocalDate.now())
                ? "VENCIDO" : "ACTIVO";
    }
}
