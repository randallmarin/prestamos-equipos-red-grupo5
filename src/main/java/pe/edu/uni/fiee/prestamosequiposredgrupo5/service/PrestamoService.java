package pe.edu.uni.fiee.prestamosequiposredgrupo5.service;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.dao.PrestamoDAO;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Prestamo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Estudiante;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.EstudianteDAO;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Usuario;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class PrestamoService {

    private final PrestamoDAO dao;
    private final EstudianteDAO estudiantes = new EstudianteDAO();

    public PrestamoService() {
        this(new PrestamoDAO());
    }

    // Permite comprobar el rollback con un DAO de prueba del mismo paquete.
    PrestamoService(PrestamoDAO dao) {
        this.dao = java.util.Objects.requireNonNull(dao);
    }

    public Optional<Estudiante> buscarEstudiante(String codigo)
            throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            PermisosUsuario.exigirUsuarioVigente(
                    conexion,
                    PermisosUsuario.Permiso.CONSULTAR_ESTUDIANTES
            );

            if (codigo == null || codigo.isBlank()) {
                return Optional.empty();
            }

            return estudiantes.buscarPorCodigo(conexion, codigo);
        }
    }

    public Optional<Equipo> buscarEquipo(String codigo)
            throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            PermisosUsuario.exigirUsuarioVigente(
                    conexion,
                    PermisosUsuario.Permiso.CONSULTAR_INVENTARIO
            );

            if (codigo == null || codigo.isBlank()) {
                return Optional.empty();
            }

            EquipoService inventario = new EquipoService(conexion);

            return Optional.ofNullable(
                    inventario.buscarEquipo(codigo.trim())
            );
        }
    }

    public String motivo(Equipo equipo) throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            PermisosUsuario.exigirUsuarioVigente(
                    conexion,
                    PermisosUsuario.Permiso.CONSULTAR_INVENTARIO
            );

            if (equipo == null) {
                return "Equipo inexistente";
            }

            EquipoService inventario = new EquipoService(conexion);

            String resultado = inventario.consultarMotivoDisponibilidad(
                    equipo.getIdEquipo()
            );

            return switch (resultado) {

                case "DISPONIBLE" -> "Disponible";

                case "PRESTAMO_ABIERTO" ->
                        "Equipo con préstamo abierto";

                case "EQUIPO_DANADO" ->
                        "Equipo dañado";

                case "EN_MANTENIMIENTO" ->
                        "Equipo en mantenimiento";

                case "BAJA_LOGICA" ->
                        "Equipo dado de baja";

                case "EQUIPO_NO_ENCONTRADO" ->
                        "Equipo inexistente";

                default -> "Equipo no disponible";
            };
        }
    }

    public List<Prestamo> listar() throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            PermisosUsuario.exigirUsuarioVigente(
                    conexion,
                    PermisosUsuario.Permiso.CONSULTAR_PRESTAMOS
            );

            return dao.listarPrestamosAbiertos(conexion);
        }
    }

    public Prestamo registrar(
            String codigoEstudiante,
            String codigoEquipo,
            LocalDateTime fechaPrestamo,
            LocalDateTime fechaPrevista) throws SQLException {

        if (codigoEstudiante == null || codigoEstudiante.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el código universitario");
        }

        if (codigoEquipo == null || codigoEquipo.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el código de inventario");
        }

        if (fechaPrestamo == null || fechaPrevista == null
                || fechaPrevista.isBefore(fechaPrestamo)) {

            throw new IllegalArgumentException(
                    "Fechas inválidas");
        }

        fechaPrestamo = fechaPrestamo.withNano(0);
        fechaPrevista = fechaPrevista.withNano(0);

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                EquipoService inventario =
                        new EquipoService(conexion);

                Equipo equipo =
                        inventario.buscarEquipo(codigoEquipo.trim());

                if (equipo == null) {

                    throw new IllegalArgumentException(
                            "Equipo inexistente");
                }

                dao.bloquearEquipo(
                        conexion,
                        equipo.getIdEquipo()
                );

                Usuario usuario =
                        PermisosUsuario.exigirUsuarioVigente(
                                conexion,
                                PermisosUsuario.Permiso.REGISTRAR_PRESTAMO
                        );

                Estudiante estudiante =
                        estudiantes.buscarPorCodigo(conexion, codigoEstudiante)
                                .orElseThrow(() ->
                                        new IllegalArgumentException(
                                                "Estudiante inexistente"));

                if (!estudiante.isActivo()) {

                    throw new IllegalArgumentException(
                            "Estudiante inactivo");
                }

                String disponibilidad =
                        inventario.consultarMotivoDisponibilidad(
                                equipo.getIdEquipo()
                        );

                if (!"DISPONIBLE".equals(disponibilidad)) {

                    throw new IllegalArgumentException(
                            "Equipo no disponible: " + disponibilidad);
                }

                equipo = inventario.buscarEquipo(codigoEquipo.trim());

                int idPrestamo = dao.insertarPrestamo(
                        conexion,
                        estudiante.getId(),
                        equipo.getIdEquipo(),
                        usuario.getId(),
                        fechaPrestamo,
                        fechaPrevista
                );

                Prestamo prestamo = new Prestamo(
                        idPrestamo,
                        estudiante,
                        equipo,
                        usuario,
                        fechaPrestamo,
                        fechaPrevista
                );

                conexion.commit();

                return prestamo;

            } catch (SQLException | RuntimeException e) {

                try {

                    conexion.rollback();

                } catch (SQLException errorRollback) {

                    e.addSuppressed(errorRollback);
                }

                throw e;
            }
        }
    }
}