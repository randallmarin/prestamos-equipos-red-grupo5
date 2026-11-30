package pe.edu.uni.fiee.prestamosequiposredgrupo5.service;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

public class EquipoService {

    private final Connection conexion;

    // Constructor
    public EquipoService(Connection conexion) {
        this.conexion = Objects.requireNonNull(conexion);
    }

    // OP-02: Buscar equipo por código de inventario
    public Equipo buscarEquipo(String codigoInventario)
            throws SQLException {

        if (codigoInventario == null ||
                codigoInventario.isBlank()) {
            throw new IllegalArgumentException(
                "El código de inventario es obligatorio."
            );
        }

        String sql = """
            SELECT id_equipo, codigo_inventario,
                   tipo, marca, modelo, numero_serie,
                   ubicacion, estado_fisico,
                   observaciones, activo
            FROM dbo.Equipo
            WHERE codigo_inventario = ?
            """;

        try (PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setString(1, codigoInventario.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Equipo(
                        rs.getInt("id_equipo"),
                        rs.getString("codigo_inventario"),
                        rs.getString("tipo"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getString("numero_serie"),
                        rs.getString("ubicacion"),
                        rs.getString("estado_fisico"),
                        rs.getString("observaciones"),
                        rs.getBoolean("activo")
                    );
                }
            }
        }

        return null;
    }

    // OP-03: Verificar disponibilidad del equipo
    public boolean verificarDisponibilidad(int idEquipo)
            throws SQLException {

        return consultarMotivoDisponibilidad(idEquipo)
                .equals("DISPONIBLE");
    }

    // Consultar disponibilidad y motivo
    public String consultarMotivoDisponibilidad(int idEquipo)
            throws SQLException {

        String sql = """
            SELECT CASE
                WHEN e.activo = 0
                    THEN 'BAJA_LOGICA'
                WHEN e.estado_fisico = 'DANADO'
                    THEN 'EQUIPO_DANADO'
                WHEN e.estado_fisico = 'MANTENIMIENTO'
                    THEN 'EN_MANTENIMIENTO'
                WHEN EXISTS (
                    SELECT 1
                    FROM dbo.Prestamo p
                    WHERE p.id_equipo = e.id_equipo
                    AND p.fecha_devolucion IS NULL
                )
                    THEN 'PRESTAMO_ABIERTO'
                WHEN e.estado_fisico = 'OPERATIVO'
                    THEN 'DISPONIBLE'
                ELSE 'NO_DISPONIBLE'
            END AS motivo
            FROM dbo.Equipo e
            WHERE e.id_equipo = ?
            """;

        try (PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setInt(1, idEquipo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("motivo");
                }
            }
        }

        return "EQUIPO_NO_ENCONTRADO";
    }
}
