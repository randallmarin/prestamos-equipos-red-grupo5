package pe.edu.uni.fiee.prestamosequiposredgrupo5.service;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.dao.PrestamoDAO;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.ServicioAutenticacion;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.SesionUsuario;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class PruebaRollbackPrestamo {
    private static final String FALLO = "FALLO_CONTROLADO_P41";
    private static void comprobar(boolean ok, String mensaje) {
        if (!ok) throw new AssertionError(mensaje);
        System.out.println("APROBADO: " + mensaje);
    }
    private static List<List<String>> historial(Connection c) throws SQLException {
        List<List<String>> filas = new ArrayList<>();
        try (Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM dbo.Prestamo ORDER BY id_prestamo")) {
            while (r.next()) {
                List<String> fila = new ArrayList<>();
                for (int i = 1; i <= r.getMetaData().getColumnCount(); i++) fila.add(r.getString(i));
                filas.add(fila);
            }
        }
        return filas;
    }
    private static int contar(Connection c, int id) throws SQLException {
        try (PreparedStatement s = c.prepareStatement("SELECT COUNT(*) FROM dbo.Prestamo WHERE id_prestamo = ?")) {
            s.setInt(1, id);
            try (ResultSet r = s.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }
    private static boolean disponible(Connection c, String codigo) throws SQLException {
        try (PreparedStatement s = c.prepareStatement("SELECT disponible FROM dbo.vw_DisponibilidadEquipos WHERE codigo_inventario = ?")) {
            s.setString(1, codigo);
            try (ResultSet r = s.executeQuery()) { return r.next() && r.getBoolean(1); }
        }
    }
    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Indique un equipo disponible de BD de prueba");
        String codigo = args[0];
        int[] id = {-1};
        List<List<String>> antes;
        try (Connection c = ConexionBD.conectar()) {
            antes = historial(c);
            comprobar(disponible(c, codigo), "Equipo disponible antes: " + codigo);
        }
        System.out.println("Historial antes: " + antes.size());
        SesionUsuario.iniciar(new ServicioAutenticacion().autenticar("admin_demo", "DemoAdmin2026!").orElseThrow());
        try {
            PrestamoDAO dao = new PrestamoDAO() {
                @Override public int insertarPrestamo(Connection c, int estudiante, int equipo, int usuario,
                        LocalDateTime inicio, LocalDateTime fin) throws SQLException {
                    id[0] = super.insertarPrestamo(c, estudiante, equipo, usuario, inicio, fin);
                    if (c.getAutoCommit() || contar(c, id[0]) != 1) throw new SQLException("INSERT no comprobado");
                    System.out.println("INSERT ejecutado; ID provisional: " + id[0]);
                    throw new SQLException(FALLO);
                }
            };
            try {
                new PrestamoService(dao).registrar("DEMO001", codigo, LocalDate.now().atStartOfDay(),
                        LocalDate.now().plusDays(1).atTime(23, 59, 59));
                throw new AssertionError("Se esperaba el fallo controlado");
            } catch (SQLException e) {
                comprobar(FALLO.equals(e.getMessage()) && id[0] > 0 && e.getSuppressed().length == 0,
                        "Fallo controlado despues del INSERT y antes del COMMIT");
            }
            try (Connection c = ConexionBD.conectar()) {
                List<List<String>> despues = historial(c);
                System.out.println("Historial despues: " + despues.size());
                comprobar(contar(c, id[0]) == 0, "El ID provisional no persiste en SQL Server");
                comprobar(antes.equals(despues), "Historial completo sin cambios");
                comprobar(disponible(c, codigo), "Equipo sigue disponible despues del rollback");
            }
            System.out.println("P41 ROLLBACK: 5/5 APROBADAS");
        } finally { SesionUsuario.cerrar(); }
    }
}
