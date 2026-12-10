package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EstudianteDAO {

    public boolean registrar(Estudiante estudiante)
            throws SQLException {

        String sql = """
                INSERT INTO dbo.Estudiante
                (codigo_universitario, nombres, apellidos)
                VALUES (?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            PermisosUsuario.exigirUsuarioVigente(conexion,
                    PermisosUsuario.Permiso.REGISTRAR_ESTUDIANTE);
            consulta.setString(1, estudiante.getCodigoUniversitario());
            consulta.setString(2, estudiante.getNombres());
            consulta.setString(3, estudiante.getApellidos());

            int filas = consulta.executeUpdate();

            if (filas == 1) {

                try (ResultSet claves = consulta.getGeneratedKeys()) {

                    if (claves.next()) {
                        estudiante.setId(claves.getInt(1));
                    }
                }

                return true;
            }

            return false;

        } catch (SQLException e) {

            // Codigos de duplicidad de SQL Server.
            if (e.getErrorCode() == 2601 ||
                    e.getErrorCode() == 2627) {
                return false;
            }

            throw e;
        }
    }

    public Optional<Estudiante> buscarPorCodigo(String codigo)
            throws SQLException {
        try (Connection conexion = ConexionBD.conectar()) {
            return buscarPorCodigo(conexion, codigo);
        }
    }

    // La conexion pertenece al llamador; no cerrar ni confirmar aqui.
    public Optional<Estudiante> buscarPorCodigo(Connection conexion, String codigo)
            throws SQLException {

        String sql = """
                SELECT id_estudiante, codigo_universitario,
                       nombres, apellidos
                FROM dbo.Estudiante
                WHERE codigo_universitario = ?
                """;

        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

            PermisosUsuario.exigirUsuarioVigente(conexion,
                    PermisosUsuario.Permiso.CONSULTAR_ESTUDIANTES);
            consulta.setString(1, codigo.trim());

            try (ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapear(resultado));
                }

                return Optional.empty();
            }
        }
    }

    public List<Estudiante> listar() throws SQLException {

        String sql = """
                SELECT id_estudiante, codigo_universitario,
                       nombres, apellidos
                FROM dbo.Estudiante
                ORDER BY codigo_universitario
                """;

        List<Estudiante> estudiantes = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            PermisosUsuario.exigirUsuarioVigente(conexion,
                    PermisosUsuario.Permiso.CONSULTAR_ESTUDIANTES);
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    estudiantes.add(mapear(resultado));
                }
            }
        }

        return estudiantes;
    }

    public static Estudiante mapear(ResultSet resultado)
            throws SQLException {

        return new Estudiante(
                resultado.getInt("id_estudiante"),
                resultado.getString("codigo_universitario"),
                resultado.getString("nombres"),
                resultado.getString("apellidos"),
                true
        );
    }
}