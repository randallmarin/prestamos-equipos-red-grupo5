package pe.edu.uni.fiee.prestamosequiposredgrupo5.service;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario;
import java.sql.*;
import java.util.*;

public class EquipoService {
    private final Connection conexion;

    public EquipoService(Connection conexion) {
        this.conexion = Objects.requireNonNull(conexion);
    }

    // La disponibilidad se calcula en SQL, no se almacena en Equipo.
    public record FilaInventario(Equipo equipo, boolean disponible) {}

    private Equipo leerEquipo(ResultSet rs) throws SQLException {
        return new Equipo(rs.getInt("id_equipo"),
            rs.getString("codigo_inventario"), rs.getString("tipo"),
            rs.getString("marca"), rs.getString("modelo"),
            rs.getString("numero_serie"), rs.getString("ubicacion"),
            rs.getString("estado_fisico"), rs.getString("observaciones"),
            rs.getBoolean("activo"));
    }

    public List<FilaInventario> listarInventario() throws SQLException {
        PermisosUsuario.exigirUsuarioVigente(conexion, PermisosUsuario.Permiso.CONSULTAR_INVENTARIO);
        List<FilaInventario> filas = new ArrayList<>();
        String sql = """
            SELECT * FROM dbo.vw_DisponibilidadEquipos
            ORDER BY codigo_inventario
            """;
        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new FilaInventario(leerEquipo(rs),
                    rs.getBoolean("disponible")));
            }
        }
        return filas;
    }

    // OP-02: conservar la firma del contrato P08.
    public Equipo buscarEquipo(String codigoInventario) throws SQLException {
        PermisosUsuario.exigirUsuarioVigente(conexion, PermisosUsuario.Permiso.CONSULTAR_INVENTARIO);
        String codigo = obligatorio(codigoInventario, 30, "Código");
        String sql = "SELECT * FROM dbo.Equipo WHERE codigo_inventario = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerEquipo(rs) : null;
            }
        }
    }

    // OP-03: conservar ambas firmas de disponibilidad.
    public boolean verificarDisponibilidad(int idEquipo) throws SQLException {
        return "DISPONIBLE".equals(consultarMotivoDisponibilidad(idEquipo));
    }

    public String consultarMotivoDisponibilidad(int idEquipo) throws SQLException {
        PermisosUsuario.exigirUsuarioVigente(conexion, PermisosUsuario.Permiso.CONSULTAR_INVENTARIO);
        String sql = """
            SELECT CASE
                WHEN e.activo = 0 THEN 'BAJA_LOGICA'
                WHEN e.estado_fisico = 'DANADO' THEN 'EQUIPO_DANADO'
                WHEN e.estado_fisico = 'MANTENIMIENTO' THEN 'EN_MANTENIMIENTO'
                WHEN EXISTS (SELECT 1 FROM dbo.Prestamo p
                    WHERE p.id_equipo = e.id_equipo
                    AND p.fecha_devolucion IS NULL) THEN 'PRESTAMO_ABIERTO'
                WHEN e.estado_fisico = 'OPERATIVO' THEN 'DISPONIBLE'
                ELSE 'NO_DISPONIBLE'
            END AS motivo
            FROM dbo.Equipo e WHERE e.id_equipo = ?
            """;
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idEquipo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("motivo") : "EQUIPO_NO_ENCONTRADO";
            }
        }
    }

    public void registrarEquipo(Equipo equipo) throws SQLException {
        PermisosUsuario.exigir(PermisosUsuario.Permiso.MODIFICAR_INVENTARIO);
        validar(equipo);
        PermisosUsuario.exigirUsuarioVigente(conexion, PermisosUsuario.Permiso.MODIFICAR_INVENTARIO);
        String sql = """
            INSERT INTO dbo.Equipo (codigo_inventario, tipo, marca,
                modelo, numero_serie, ubicacion, estado_fisico,
                observaciones, activo)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1)
            """;
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            asignarCampos(ps, equipo);
            exigirUnaFila(ps.executeUpdate());
        }
    }

    public void actualizarEquipo(Equipo equipo) throws SQLException {
        PermisosUsuario.exigir(PermisosUsuario.Permiso.MODIFICAR_INVENTARIO);
        validar(equipo);
        PermisosUsuario.exigirUsuarioVigente(conexion, PermisosUsuario.Permiso.MODIFICAR_INVENTARIO);
        enTransaccion(() -> {
            Equipo actual = bloquearEquipo(equipo.getIdEquipo());
            if (!actual.isActivo()) {
                throw new IllegalArgumentException("El equipo está dado de baja.");
            }
            if (!actual.getEstadoFisico().equals(equipo.getEstadoFisico())
                    && tienePrestamoAbierto(equipo.getIdEquipo())) {
                throw new IllegalArgumentException(
                    "No se puede cambiar la condición con un préstamo abierto.");
            }
            String sql = """
                UPDATE dbo.Equipo SET codigo_inventario=?, tipo=?, marca=?,
                    modelo=?, numero_serie=?, ubicacion=?, estado_fisico=?,
                    observaciones=? WHERE id_equipo=? AND activo=1
                """;
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                asignarCampos(ps, equipo);
                ps.setInt(9, equipo.getIdEquipo());
                exigirUnaFila(ps.executeUpdate());
            }
        });
    }

    public void darBajaEquipo(int idEquipo) throws SQLException {
        PermisosUsuario.exigirUsuarioVigente(conexion, PermisosUsuario.Permiso.MODIFICAR_INVENTARIO);
        enTransaccion(() -> {
            Equipo actual = bloquearEquipo(idEquipo);
            if (!actual.isActivo()) {
                throw new IllegalArgumentException("El equipo ya está dado de baja.");
            }
            if (tienePrestamoAbierto(idEquipo)) {
                throw new IllegalArgumentException(
                    "No se puede dar de baja un equipo con préstamo abierto.");
            }
            String sql = "UPDATE dbo.Equipo SET activo=0 WHERE id_equipo=? AND activo=1";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, idEquipo);
                exigirUnaFila(ps.executeUpdate());
            }
        });
    }

    private Equipo bloquearEquipo(int idEquipo) throws SQLException {
        String sql = """
            SELECT * FROM dbo.Equipo WITH (UPDLOCK, HOLDLOCK)
            WHERE id_equipo = ?
            """;
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idEquipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("Equipo inexistente.");
                return leerEquipo(rs);
            }
        }
    }

    private boolean tienePrestamoAbierto(int idEquipo) throws SQLException {
        String sql = """
            SELECT 1 FROM dbo.Prestamo
            WHERE id_equipo=? AND fecha_devolucion IS NULL
            """;
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idEquipo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @FunctionalInterface
    private interface OperacionSQL { void ejecutar() throws SQLException; }

    // Las escrituras reciben una conexión propia en autoCommit=true.
    private void enTransaccion(OperacionSQL operacion) throws SQLException {
        if (!conexion.getAutoCommit()) {
            throw new SQLException("Se requiere una conexión sin transacción previa.");
        }
        conexion.setAutoCommit(false);
        boolean finalizada = false;
        try {
            operacion.ejecutar();
            conexion.commit();
            finalizada = true;
        } catch (SQLException | RuntimeException e) {
            try {
                conexion.rollback();
                finalizada = true;
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            throw e;
        } finally {
            if (finalizada) conexion.setAutoCommit(true);
        }
    }

    private static void exigirUnaFila(int filas) throws SQLException {
        if (filas != 1) throw new SQLException("Se esperaba modificar una fila.");
    }

    private static void validar(Equipo e) {
        Objects.requireNonNull(e, "Equipo obligatorio");
        obligatorio(e.getCodigoInventario(), 30, "Código");
        obligatorio(e.getMarca(), 50, "Marca");
        obligatorio(e.getModelo(), 80, "Modelo");
        if (!Set.of("ROUTER", "SWITCH", "PUNTO_ACCESO")
                .contains(Objects.toString(e.getTipo(), ""))) {
            throw new IllegalArgumentException("Tipo de equipo no permitido.");
        }
        if (!Set.of("OPERATIVO", "DANADO", "MANTENIMIENTO")
                .contains(Objects.toString(e.getEstadoFisico(), ""))) {
            throw new IllegalArgumentException("Condición física no permitida.");
        }
        opcional(e.getNumeroSerie(), 80, "Número de serie");
        opcional(e.getUbicacion(), 100, "Ubicación");
        opcional(e.getObservaciones(), 500, "Observaciones");
    }

    private static String obligatorio(String s, int max, String campo) {
        String valor = opcional(s, max, campo);
        if (valor == null) throw new IllegalArgumentException(campo + " obligatorio.");
        return valor;
    }

    private static String opcional(String s, int max, String campo) {
        if (s == null || s.isBlank()) return null;
        String valor = s.trim();
        if (valor.length() > max) {
            throw new IllegalArgumentException(campo + ": máximo " + max + " caracteres.");
        }
        return valor;
    }

    private static void asignarCampos(PreparedStatement ps, Equipo e)
            throws SQLException {
        ps.setString(1, obligatorio(e.getCodigoInventario(), 30, "Código")
            .toUpperCase(Locale.ROOT));
        ps.setString(2, e.getTipo());
        ps.setString(3, obligatorio(e.getMarca(), 50, "Marca"));
        ps.setString(4, obligatorio(e.getModelo(), 80, "Modelo"));
        ps.setString(5, opcional(e.getNumeroSerie(), 80, "Número de serie"));
        ps.setString(6, opcional(e.getUbicacion(), 100, "Ubicación"));
        ps.setString(7, e.getEstadoFisico());
        ps.setString(8, opcional(e.getObservaciones(), 500, "Observaciones"));
    }
}
