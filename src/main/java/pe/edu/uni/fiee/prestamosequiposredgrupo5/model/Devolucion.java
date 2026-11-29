package pe.edu.uni.fiee.prestamosequiposredgrupo5.model;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Usuario;

import java.time.LocalDate;

/**
 * Vista de devolución derivada del préstamo cerrado. En el prototipo,
 * idDevolucion coincide con idPrestamo; no existe otra lista de registros.
 */
public class Devolucion {
    private final int idDevolucion;
    private final int idPrestamo;
    private final LocalDate fechaDevolucion;
    private final String condicionRetorno;
    private final String observacionesRetorno;
    private final Usuario usuarioDevolucion;

    public Devolucion(int idDevolucion, int idPrestamo, LocalDate fechaDevolucion,
                      String condicionRetorno, String observacionesRetorno,
                      Usuario usuarioDevolucion) {
        this.idDevolucion = idDevolucion;
        this.idPrestamo = idPrestamo;
        this.fechaDevolucion = fechaDevolucion;
        this.condicionRetorno = condicionRetorno;
        this.observacionesRetorno = observacionesRetorno;
        this.usuarioDevolucion = usuarioDevolucion;
    }

    public int getIdDevolucion() { return idDevolucion; }
    public int getIdPrestamo() { return idPrestamo; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public String getCondicionRetorno() { return condicionRetorno; }
    public String getObservacionesRetorno() { return observacionesRetorno; }
    public Usuario getUsuarioDevolucion() { return usuarioDevolucion; }
}
