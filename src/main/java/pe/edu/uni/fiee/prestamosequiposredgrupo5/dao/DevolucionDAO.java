package pe.edu.uni.fiee.prestamosequiposredgrupo5.dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** M4: DAO sin estado. La transaccion pertenece al servicio. */
public final class DevolucionDAO {
    public record Abierto(int id, int idEquipo, int idEstudiante,
        String codigoEstudiante, String estudiante, String codigoEquipo,
        String equipo, LocalDateTime prestamo, LocalDateTime prevista, String situacion) {}
    public record Retorno(int id, LocalDateTime fecha, String condicion,
        String observaciones, int idUsuario) {}

    public List<Abierto> listar(Connection c) throws SQLException {
        String sql = """
            SELECT p.id_prestamo,p.id_equipo,p.id_estudiante,
                   s.codigo_universitario, CONCAT(s.nombres,N' ',s.apellidos) estudiante,
                   e.codigo_inventario, CONCAT(e.tipo,N' ',e.marca,N' ',e.modelo) equipo,
                   p.fecha_prestamo,p.fecha_prevista,p.situacion
            FROM dbo.vw_SituacionPrestamos p
            JOIN dbo.Estudiante s ON s.id_estudiante=p.id_estudiante
            JOIN dbo.Equipo e ON e.id_equipo=p.id_equipo
            WHERE p.fecha_devolucion IS NULL ORDER BY p.id_prestamo
            """;
        List<Abierto> out = new ArrayList<>();
        try (var ps=c.prepareStatement(sql); var rs=ps.executeQuery()) {
            while(rs.next()) out.add(new Abierto(rs.getInt(1),rs.getInt(2),rs.getInt(3),
                rs.getString(4),rs.getString(5),rs.getString(6),rs.getString(7),
                rs.getObject(8,LocalDateTime.class),rs.getObject(9,LocalDateTime.class),rs.getString(10)));
        }
        return List.copyOf(out);
    }

    public List<Retorno> historial(Connection c) throws SQLException {
        List<Retorno> out=new ArrayList<>();
        try(var ps=c.prepareStatement("""
            SELECT id_prestamo,fecha_devolucion,condicion_retorno,observaciones_retorno,id_usuario_devolucion
            FROM dbo.Prestamo WHERE fecha_devolucion IS NOT NULL ORDER BY id_prestamo
            """);var rs=ps.executeQuery()){
            while(rs.next()) out.add(new Retorno(rs.getInt(1),rs.getObject(2,LocalDateTime.class),
                rs.getString(3),rs.getString(4),rs.getInt(5)));
        }
        return List.copyOf(out);
    }

    public int equipoDePrestamo(Connection c,int id) throws SQLException {
        // Lectura inicial sin retener bloqueo de Prestamo; luego se bloquea Equipo primero.
        try(var ps=c.prepareStatement("SELECT id_equipo FROM dbo.Prestamo WHERE id_prestamo=?")){
            ps.setInt(1,id);
            try(var rs=ps.executeQuery()){
                if(!rs.next()) throw new IllegalArgumentException("Prestamo inexistente.");
                return rs.getInt(1);
            }
        }
    }
    public void bloquearEquipo(Connection c,int equipo) throws SQLException {
        try(var ps=c.prepareStatement("SELECT id_equipo FROM dbo.Equipo WITH (UPDLOCK,HOLDLOCK) WHERE id_equipo=?")){
            ps.setInt(1,equipo);
            try(var rs=ps.executeQuery()){
                if(!rs.next()) throw new IllegalArgumentException("Equipo inexistente.");
            }
        }
    }
    public LocalDateTime fechaAbierta(Connection c,int id,int equipo) throws SQLException {
        try(var ps=c.prepareStatement("""
            SELECT fecha_prestamo FROM dbo.Prestamo WITH (UPDLOCK,HOLDLOCK)
            WHERE id_prestamo=? AND id_equipo=? AND fecha_devolucion IS NULL
            """)){
            ps.setInt(1,id);ps.setInt(2,equipo);
            try(var rs=ps.executeQuery()){
                if(!rs.next()) throw new IllegalArgumentException("Prestamo cerrado o modificado.");
                return rs.getObject(1,LocalDateTime.class);
            }
        }
    }
    public LocalDateTime ahoraServidor(Connection c) throws SQLException {
        try(var ps=c.prepareStatement("SELECT SYSDATETIME()");var rs=ps.executeQuery()){
            if(!rs.next()) throw new SQLException("No se obtuvo la hora del servidor.");
            return rs.getObject(1,LocalDateTime.class).withNano(0);
        }
    }
    public void cerrar(Connection c,int id,int equipo,LocalDateTime fecha,String condicion,String obs,int usuario) throws SQLException {
        try(var ps=c.prepareStatement("""
            UPDATE dbo.Prestamo SET fecha_devolucion=?,condicion_retorno=?,
                observaciones_retorno=?,id_usuario_devolucion=?
            WHERE id_prestamo=? AND id_equipo=? AND fecha_devolucion IS NULL
            """)){
            ps.setObject(1,fecha);ps.setNString(2,condicion);ps.setNString(3,obs);
            ps.setInt(4,usuario);ps.setInt(5,id);ps.setInt(6,equipo);
            if(ps.executeUpdate()!=1) throw new IllegalArgumentException("El prestamo ya no esta abierto.");
        }
        try(var ps=c.prepareStatement("UPDATE dbo.Equipo SET estado_fisico=? WHERE id_equipo=?")){
            ps.setNString(1,condicion);ps.setInt(2,equipo);
            if(ps.executeUpdate()!=1) throw new SQLException("No se actualizo el equipo.");
        }
    }
}
