package pe.edu.uni.fiee.prestamosequiposredgrupo5.dao;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Prestamo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Estudiante;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Usuario;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PrestamoDAO {

    public Optional<Estudiante> buscarEstudiante(
            Connection conexion, String codigo) throws SQLException {

        String sql = """
                SELECT id_estudiante, codigo_universitario,
                       nombres, apellidos
                FROM dbo.Estudiante
                WHERE codigo_universitario = ?
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Estudiante(
                            rs.getInt("id_estudiante"),
                            rs.getString("codigo_universitario"),
                            rs.getString("nombres"),
                            rs.getString("apellidos"),
                            true
                    ));
                }
                return Optional.empty();
            }
        }
    }

    public List<Prestamo> listarPrestamosAbiertos(
            Connection conexion) throws SQLException {

        List<Prestamo> prestamos = new ArrayList<>();

        String sql = """
                SELECT p.id_prestamo,
                       p.fecha_prestamo,
                       p.fecha_prevista,
                       e.id_estudiante,
                       e.codigo_universitario,
                       e.nombres,
                       e.apellidos,
                       q.id_equipo,
                       q.codigo_inventario,
                       q.tipo,
                       q.marca,
                       q.modelo,
                       q.numero_serie,
                       q.ubicacion,
                       q.estado_fisico,
                       q.observaciones,
                       q.activo AS equipo_activo,
                       u.id_usuario,
                       u.nombre_usuario,
                       u.rol,
                       u.activo AS usuario_activo
                FROM dbo.Prestamo p
                INNER JOIN dbo.Estudiante e
                    ON p.id_estudiante = e.id_estudiante
                INNER JOIN dbo.Equipo q
                    ON p.id_equipo = q.id_equipo
                INNER JOIN dbo.Usuario u
                    ON p.id_usuario_prestamo = u.id_usuario
                WHERE p.fecha_devolucion IS NULL
                ORDER BY p.id_prestamo
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Estudiante estudiante = new Estudiante(
                        rs.getInt("id_estudiante"),
                        rs.getString("codigo_universitario"),
                        rs.getString("nombres"),
                        rs.getString("apellidos"),
                        true
                );

                Equipo equipo = new Equipo(
                        rs.getInt("id_equipo"),
                        rs.getString("codigo_inventario"),
                        rs.getString("tipo"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getString("numero_serie"),
                        rs.getString("ubicacion"),
                        rs.getString("estado_fisico"),
                        rs.getString("observaciones"),
                        rs.getBoolean("equipo_activo")
                );

                Usuario usuario = new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre_usuario"),
                        "",
                        rs.getString("rol"),
                        rs.getBoolean("usuario_activo")
                );

                prestamos.add(new Prestamo(
                        rs.getInt("id_prestamo"),
                        estudiante,
                        equipo,
                        usuario,
                        rs.getTimestamp("fecha_prestamo").toLocalDateTime(),
                        rs.getTimestamp("fecha_prevista").toLocalDateTime()
                ));
            }
        }

        return List.copyOf(prestamos);
    }

    public void bloquearEquipo(Connection conexion, int idEquipo)
            throws SQLException {

        String sql = """
                SELECT id_equipo
                FROM dbo.Equipo WITH (UPDLOCK, HOLDLOCK)
                WHERE id_equipo = ?
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idEquipo);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "Equipo inexistente");
                }
            }
        }
    }

    public int insertarPrestamo(
            Connection conexion,
            int idEstudiante,
            int idEquipo,
            int idUsuario,
            LocalDateTime fechaPrestamo,
            LocalDateTime fechaPrevista) throws SQLException {

        String sql = """
                INSERT INTO dbo.Prestamo (
                    id_estudiante,
                    id_equipo,
                    id_usuario_prestamo,
                    fecha_prestamo,
                    fecha_prevista
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conexion.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, idEstudiante);
            ps.setInt(2, idEquipo);
            ps.setInt(3, idUsuario);
            ps.setTimestamp(4, Timestamp.valueOf(fechaPrestamo));
            ps.setTimestamp(5, Timestamp.valueOf(fechaPrevista));

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo registrar el préstamo");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

            throw new SQLException(
                    "No se pudo recuperar el ID del préstamo");
        }
    }
}