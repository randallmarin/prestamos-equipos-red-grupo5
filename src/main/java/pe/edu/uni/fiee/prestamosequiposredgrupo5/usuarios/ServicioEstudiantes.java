package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ServicioEstudiantes {

    private final EstudianteDAO estudianteDAO;

    public ServicioEstudiantes() {
        this(new EstudianteDAO());
    }

    public ServicioEstudiantes(EstudianteDAO estudianteDAO) {
        this.estudianteDAO = estudianteDAO;
    }

    public boolean registrarEstudiante(
            Estudiante estudiante) throws SQLException {
        PermisosUsuario.exigir(PermisosUsuario.Permiso.REGISTRAR_ESTUDIANTE);

        if (estudiante == null) {
            throw new IllegalArgumentException(
                    "Estudiante invalido.");
        }

        String codigo = limpiar(
                estudiante.getCodigoUniversitario())
                .toUpperCase(Locale.ROOT);

        String nombres = limpiar(estudiante.getNombres());
        String apellidos = limpiar(estudiante.getApellidos());

        if (codigo.isEmpty() || nombres.isEmpty()
                || apellidos.isEmpty()) {

            throw new IllegalArgumentException(
                    "Debe completar todos los campos.");
        }

        if (codigo.length() > 20) {
            throw new IllegalArgumentException(
                    "El codigo no puede superar 20 caracteres.");
        }

        if (nombres.length() > 100 || apellidos.length() > 100) {
            throw new IllegalArgumentException(
                    "Los nombres y apellidos no pueden superar 100 caracteres.");
        }

        estudiante.setCodigoUniversitario(codigo);
        estudiante.setNombres(nombres);
        estudiante.setApellidos(apellidos);

        if (estudianteDAO.buscarPorCodigo(codigo).isPresent()) {
            return false;
        }

        return estudianteDAO.registrar(estudiante);
    }

    public Optional<Estudiante> buscarEstudiante(String codigo)
            throws SQLException {

        PermisosUsuario.exigir(PermisosUsuario.Permiso.CONSULTAR_ESTUDIANTES);
        codigo = limpiar(codigo).toUpperCase(Locale.ROOT);

        if (codigo.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingrese el codigo universitario.");
        }

        return estudianteDAO.buscarPorCodigo(codigo);
    }

    public List<Estudiante> listarEstudiantes()
            throws SQLException {

        PermisosUsuario.exigir(PermisosUsuario.Permiso.CONSULTAR_ESTUDIANTES);
        return estudianteDAO.listar();
    }

    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}