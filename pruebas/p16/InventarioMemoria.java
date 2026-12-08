import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;

import java.util.ArrayList;
import java.util.List;

public class InventarioMemoria {

    private final List<Equipo> equipos = new ArrayList<>();
    private int siguienteId = 1;

    // Registrar equipo
    public boolean registrarEquipo(Equipo equipo) {

        if (equipo == null
                || textoVacio(equipo.getCodigoInventario())
                || textoVacio(equipo.getMarca())
                || textoVacio(equipo.getModelo())) {
            return false;
        }

        if (!List.of("ROUTER", "SWITCH", "PUNTO_ACCESO")
                .contains(equipo.getTipo() == null
                        ? "" : equipo.getTipo())) {
            return false;
        }

        if (!List.of("OPERATIVO", "DANADO", "MANTENIMIENTO")
                .contains(equipo.getEstadoFisico() == null
                        ? "" : equipo.getEstadoFisico())) {
            return false;
        }

        if (buscarEquipo(equipo.getCodigoInventario()) != null) {
            return false;
        }

        Equipo registro = copiarEquipo(equipo);
        registro.setIdEquipo(siguienteId++);
        registro.setCodigoInventario(
                registro.getCodigoInventario().trim());

        equipos.add(registro);
        return true;
    }

    // Buscar equipo por codigo de inventario
    public Equipo buscarEquipo(String codigoInventario) {

        if (textoVacio(codigoInventario)) {
            return null;
        }

        for (Equipo equipo : equipos) {
            if (equipo.getCodigoInventario()
                    .equalsIgnoreCase(codigoInventario.trim())) {
                return copiarEquipo(equipo);
            }
        }

        return null;
    }

    // Listar todos los equipos
    public List<Equipo> listarEquipos() {

        List<Equipo> resultado = new ArrayList<>();

        for (Equipo equipo : equipos) {
            resultado.add(copiarEquipo(equipo));
        }

        return resultado;
    }

    // Cantidad de equipos registrados
    public int cantidadEquipos() {
        return equipos.size();
    }

    // Validar campos vacios
    private boolean textoVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    // Reutilizar el modelo compartido Equipo.java
    private Equipo copiarEquipo(Equipo equipo) {

        return new Equipo(
                equipo.getIdEquipo(),
                equipo.getCodigoInventario(),
                equipo.getTipo(),
                equipo.getMarca(),
                equipo.getModelo(),
                equipo.getNumeroSerie(),
                equipo.getUbicacion(),
                equipo.getEstadoFisico(),
                equipo.getObservaciones(),
                equipo.isActivo()
        );
    }
}