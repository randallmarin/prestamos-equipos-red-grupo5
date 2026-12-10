package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class ReporteService {

    public static final String CONSULTA_HISTORIAL = "Historial general de préstamos";
    public static final String CONSULTA_ABIERTOS = "Préstamos abiertos (Activos y Vencidos)";
    public static final String CONSULTA_VENCIDOS = "Préstamos vencidos";
    public static final String CONSULTA_DEVUELTOS = "Historial de devoluciones";

    public static final String ORDEN_FECHA_DESC = "Fecha préstamo (más reciente)";
    public static final String ORDEN_FECHA_ASC = "Fecha préstamo (más antigua)";
    public static final String ORDEN_PREVISTA_ASC = "Fecha prevista (próxima primero)";
    public static final String ORDEN_SITUACION = "Situación (Vencido → Activo → Devuelto)";

    private static final String SQL_BASE = """
            SELECT p.id_prestamo,
                   s.codigo_universitario AS codigo_estudiante,
                   CONCAT(s.nombres, N' ', s.apellidos) AS nombre_estudiante,
                   e.codigo_inventario AS codigo_equipo,
                   CONCAT(e.tipo, N' ', e.marca, N' ', e.modelo) AS descripcion_equipo,
                   p.fecha_prestamo,
                   p.fecha_prevista,
                   p.fecha_devolucion,
                   p.condicion_retorno,
                   p.situacion
            FROM dbo.vw_SituacionPrestamos AS p
            JOIN dbo.Estudiante AS s ON s.id_estudiante = p.id_estudiante
            JOIN dbo.Equipo AS e ON e.id_equipo = p.id_equipo
            WHERE 1 = 1
            """;

    /** Solo se usa cuando se inyecta una lista en pruebas unitarias (null en producción). */
    private final List<RegistroReporte> fuentePruebas;

    /** Constructor de producción: consulta siempre SQL Server. */
    public ReporteService() {
        this.fuentePruebas = null;
    }

    /** Constructor exclusivo para pruebas unitarias sin BD. */
    ReporteService(List<RegistroReporte> fuentePruebas) {
        this.fuentePruebas = List.copyOf(fuentePruebas);
    }

    public List<RegistroReporte> obtenerHistorialGeneral() throws SQLException {
        return consultarConFiltros(CONSULTA_HISTORIAL, "TODOS", null, null, "", ORDEN_FECHA_DESC);
    }

    public List<RegistroReporte> obtenerPrestamosActivos() throws SQLException {
        return consultarConFiltros(CONSULTA_HISTORIAL, "ACTIVO", null, null, "", ORDEN_FECHA_DESC);
    }

    public List<RegistroReporte> obtenerPrestamosDevueltos() throws SQLException {
        return consultarConFiltros(CONSULTA_DEVUELTOS, "TODOS", null, null, "", ORDEN_FECHA_DESC);
    }

    public List<RegistroReporte> obtenerPrestamosVencidos() throws SQLException {
        return consultarConFiltros(CONSULTA_VENCIDOS, "TODOS", null, null, "", ORDEN_FECHA_DESC);
    }

    public List<RegistroReporte> obtenerPrestamosAbiertos() throws SQLException {
        return consultarConFiltros(CONSULTA_ABIERTOS, "TODOS", null, null, "", ORDEN_FECHA_DESC);
    }

    public List<RegistroReporte> consultarConFiltros(
            String tipoConsulta,
            String estadoSeleccionado,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String textoBusqueda) throws SQLException {
        return consultarConFiltros(tipoConsulta, estadoSeleccionado, fechaDesde, fechaHasta, textoBusqueda, ORDEN_FECHA_DESC);
    }

    public List<RegistroReporte> consultarConFiltros(
            String tipoConsulta,
            String estadoSeleccionado,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String textoBusqueda,
            String criterioOrden) throws SQLException {

        if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException("La fecha 'Desde' no puede ser mayor que 'Hasta'.");
        }

        String tipo = tipoConsulta == null ? CONSULTA_HISTORIAL : tipoConsulta;
        String estado = estadoSeleccionado == null ? "TODOS" : estadoSeleccionado;
        String texto = textoBusqueda == null ? "" : textoBusqueda.trim();
        String orden = criterioOrden == null ? ORDEN_FECHA_DESC : criterioOrden;

        if (fuentePruebas != null) {
            return consultarEnMemoria(tipo, estado, fechaDesde, fechaHasta, texto, orden);
        }

        return consultarEnSqlServer(tipo, estado, fechaDesde, fechaHasta, texto, orden);
    }

    private List<RegistroReporte> consultarEnSqlServer(
            String tipo,
            String estado,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String texto,
            String orden) throws SQLException {

        StringBuilder sql = new StringBuilder(SQL_BASE);
        List<Object> parametros = new ArrayList<>();

        switch (tipo) {
            case CONSULTA_ABIERTOS -> sql.append(" AND p.fecha_devolucion IS NULL");
            case CONSULTA_VENCIDOS -> {
                sql.append(" AND p.situacion = ?");
                parametros.add("VENCIDO");
            }
            case CONSULTA_DEVUELTOS -> sql.append(" AND p.fecha_devolucion IS NOT NULL");
            default -> { /* Historial general: sin filtro adicional */ }
        }

        if (!"TODOS".equals(estado)) {
            sql.append(" AND p.situacion = ?");
            parametros.add(estado);
        }

        if (fechaDesde != null) {
            sql.append(" AND p.fecha_prestamo >= ?");
            parametros.add(fechaDesde.atStartOfDay());
        }

        if (fechaHasta != null) {
            sql.append(" AND p.fecha_prestamo < ?");
            parametros.add(fechaHasta.plusDays(1).atStartOfDay());
        }

        if (!texto.isEmpty()) {
            String patron = "%" + escaparLike(texto) + "%";
            sql.append("""
                     AND (
                        s.codigo_universitario LIKE ? ESCAPE '\\'
                        OR CONCAT(s.nombres, N' ', s.apellidos) LIKE ? ESCAPE '\\'
                        OR e.codigo_inventario LIKE ? ESCAPE '\\'
                        OR CONCAT(e.tipo, N' ', e.marca, N' ', e.modelo) LIKE ? ESCAPE '\\'
                    )
                    """);
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
        }

        sql.append(" ").append(obtenerOrderBySeguro(orden));

        List<RegistroReporte> resultados = new ArrayList<>();

        try (Connection c = ConexionBD.conectar()) {
            PermisosUsuario.exigirUsuarioVigente(c, PermisosUsuario.Permiso.CONSULTAR_REPORTES);

            try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
                for (int i = 0; i < parametros.size(); i++) {
                    Object valor = parametros.get(i);
                    if (valor instanceof String s) {
                        ps.setString(i + 1, s);
                    } else {
                        ps.setObject(i + 1, valor);
                    }
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        resultados.add(new RegistroReporte(
                                rs.getInt("id_prestamo"),
                                rs.getString("codigo_estudiante"),
                                rs.getString("nombre_estudiante"),
                                rs.getString("codigo_equipo"),
                                rs.getString("descripcion_equipo"),
                                rs.getObject("fecha_prestamo", LocalDateTime.class),
                                rs.getObject("fecha_prevista", LocalDateTime.class),
                                rs.getObject("fecha_devolucion", LocalDateTime.class),
                                rs.getString("condicion_retorno"),
                                rs.getString("situacion")
                        ));
                    }
                }
            }
        }

        return resultados;
    }

    private String obtenerOrderBySeguro(String criterioOrden) {
        return switch (criterioOrden) {
            case ORDEN_FECHA_ASC -> "ORDER BY p.fecha_prestamo ASC, p.id_prestamo ASC";
            case ORDEN_PREVISTA_ASC -> "ORDER BY p.fecha_prevista ASC, p.id_prestamo ASC";
            case ORDEN_SITUACION -> """
                    ORDER BY CASE p.situacion
                                 WHEN N'VENCIDO' THEN 1
                                 WHEN N'ACTIVO' THEN 2
                                 ELSE 3
                             END ASC,
                             p.fecha_prevista ASC,
                             p.id_prestamo ASC
                    """;
            default -> "ORDER BY p.fecha_prestamo DESC, p.id_prestamo DESC";
        };
    }

    private String escaparLike(String texto) {
        return texto
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_")
                .replace("[", "\\[");
    }

    private List<RegistroReporte> consultarEnMemoria(
            String tipo,
            String estado,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String texto,
            String orden) {

        String textoMin = texto.toLowerCase(Locale.ROOT);
        LocalDateTime inicioDesde = fechaDesde != null ? fechaDesde.atStartOfDay() : null;
        LocalDateTime limiteHasta = fechaHasta != null ? fechaHasta.plusDays(1).atStartOfDay() : null;

        return fuentePruebas.stream()
                .filter(r -> switch (tipo) {
                    case CONSULTA_ABIERTOS -> "ABIERTO".equals(r.estadoAlmacenado());
                    case CONSULTA_VENCIDOS -> "VENCIDO".equals(r.situacionCalculada());
                    case CONSULTA_DEVUELTOS -> "DEVUELTO".equals(r.estadoAlmacenado());
                    default -> true;
                })
                .filter(r -> "TODOS".equals(estado) || r.situacionCalculada().equals(estado))
                .filter(r -> inicioDesde == null || !r.fechaPrestamo().isBefore(inicioDesde))
                .filter(r -> limiteHasta == null || r.fechaPrestamo().isBefore(limiteHasta))
                .filter(r -> textoMin.isEmpty()
                        || r.codigoEstudiante().toLowerCase(Locale.ROOT).contains(textoMin)
                        || r.nombreEstudiante().toLowerCase(Locale.ROOT).contains(textoMin)
                        || r.codigoEquipo().toLowerCase(Locale.ROOT).contains(textoMin)
                        || r.descripcionEquipo().toLowerCase(Locale.ROOT).contains(textoMin))
                .sorted(obtenerComparador(orden))
                .toList();
    }

    private Comparator<RegistroReporte> obtenerComparador(String criterioOrden) {
        return switch (criterioOrden) {
            case ORDEN_FECHA_ASC -> Comparator.comparing(RegistroReporte::fechaPrestamo)
                    .thenComparingInt(RegistroReporte::idPrestamo);
            case ORDEN_PREVISTA_ASC -> Comparator.comparing(RegistroReporte::fechaPrevista)
                    .thenComparingInt(RegistroReporte::idPrestamo);
            case ORDEN_SITUACION -> Comparator.comparingInt(RegistroReporte::prioridadSituacion)
                    .thenComparing(RegistroReporte::fechaPrevista)
                    .thenComparingInt(RegistroReporte::idPrestamo);
            default -> Comparator.comparing(RegistroReporte::fechaPrestamo).reversed()
                    .thenComparing(Comparator.comparingInt(RegistroReporte::idPrestamo).reversed());
        };
    }

    public record RegistroReporte(
            int idPrestamo,
            String codigoEstudiante,
            String nombreEstudiante,
            String codigoEquipo,
            String descripcionEquipo,
            LocalDateTime fechaPrestamo,
            LocalDateTime fechaPrevista,
            LocalDateTime fechaDevolucion,
            String condicionRetorno,
            String situacion
    ) {
        public String estadoAlmacenado() {
            return fechaDevolucion == null ? "ABIERTO" : "DEVUELTO";
        }

        public String situacionCalculada() {
            return situacion != null ? situacion : (fechaDevolucion != null ? "DEVUELTO" : "ACTIVO");
        }

        public int prioridadSituacion() {
            return switch (situacionCalculada()) {
                case "VENCIDO" -> 1;
                case "ACTIVO" -> 2;
                default -> 3;
            };
        }
    }
}