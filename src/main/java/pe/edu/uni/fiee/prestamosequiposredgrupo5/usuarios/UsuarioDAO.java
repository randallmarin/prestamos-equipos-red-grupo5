package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioDAO {

    public Optional<Usuario> buscarPorNombre(String nombre)
            throws SQLException {

        String sql = """
                SELECT id_usuario, nombre_usuario,
                       password_hash, rol, activo
                FROM dbo.Usuario
                WHERE nombre_usuario = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, nombre);

            try (ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {

                    Usuario usuario = new Usuario(
                            resultado.getInt("id_usuario"),
                            resultado.getString("nombre_usuario"),
                            resultado.getString("password_hash"),
                            resultado.getString("rol"),
                            resultado.getBoolean("activo")
                    );

                    return Optional.of(usuario);
                }

                return Optional.empty();
            }
        }
    }
}