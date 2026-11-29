package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class ReporteService {

    public static final String CONSULTA_HISTORIAL = "Historial general de préstamos";
    public static final String CONSULTA_ABIERTOS = "Préstamos abiertos (Activos y Vencidos)";
    public static final String CONSULTA_VENCIDOS = "Préstamos vencidos";
    public static final String CONSULTA_DEVUELTOS = "Historial de devoluciones";

    private final List<RegistroReporte> datosFicticios;

    public ReporteService() {
        LocalDate hoy = LocalDate.now();
        // Lista inmutable de solo lectura (no permite modificar registros)
        this.datosFicticios = List.of(
                new RegistroReporte(101, "EST-001", "Ana Torres", "RT-001", "Router Cisco 2911",
                        hoy.minusDays(1), hoy.plusDays(3), null, null),
                new RegistroReporte(102, "EST-002", "Carlos Mendoza", "SW-004", "Switch Cisco 2960",
                        hoy.minusDays(10), hoy.minusDays(7), hoy.minusDays(7), "OPERATIVO"),
                new RegistroReporte(103, "EST-003", "Lucía Paredes", "AP-002", "Access Point Ubiquiti",
                        hoy.minusDays(8), hoy.minusDays(2), null, null),
                new RegistroReporte(104, "EST-004", "Diego Quispe", "RT-003", "Router MikroTik RB750",
                        hoy.minusDays(15), hoy.minusDays(12), hoy.minusDays(11), "DANADO"),
                new RegistroReporte(105, "EST-005", "Valeria Rojas", "SW-009", "Switch TP-Link 24P",
                        hoy, hoy.plusDays(5), null, null)
        );
    }

    public List<RegistroReporte> obtenerHistorialGeneral() {
        return datosFicticios;
    }

    public List<RegistroReporte> obtenerPrestamosActivos() {
        return datosFicticios.stream()
                .filter(r -> "ACTIVO".equals(r.calcularSituacion()))
                .toList();
    }

    public List<RegistroReporte> obtenerPrestamosDevueltos() {
        return datosFicticios.stream()
                .filter(r -> "DEVUELTO".equals(r.calcularSituacion()))
                .toList();
    }

    public List<RegistroReporte> obtenerPrestamosVencidos() {
        return datosFicticios.stream()
                .filter(r -> "VENCIDO".equals(r.calcularSituacion()))
                .toList();
    }

    public List<RegistroReporte> obtenerPrestamosAbiertos() {
        return datosFicticios.stream()
                .filter(r -> "ACTIVO".equals(r.calcularSituacion()) || "VENCIDO".equals(r.calcularSituacion()))
                .toList();
    }

    public List<RegistroReporte> consultarConFiltros(
            String tipoConsulta,
            String estadoSeleccionado,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String textoBusqueda) {

        if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException("La fecha 'Desde' no puede ser mayor que 'Hasta'.");
        }

        String tipo = tipoConsulta == null ? CONSULTA_HISTORIAL : tipoConsulta;
        String estado = estadoSeleccionado == null ? "TODOS" : estadoSeleccionado;
        String texto = textoBusqueda == null ? "" : textoBusqueda.trim().toLowerCase(Locale.ROOT);

        List<RegistroReporte> base = switch (tipo) {
            case CONSULTA_ABIERTOS -> obtenerPrestamosAbiertos();
            case CONSULTA_VENCIDOS -> obtenerPrestamosVencidos();
            case CONSULTA_DEVUELTOS -> obtenerPrestamosDevueltos();
            default -> obtenerHistorialGeneral();
        };

        return base.stream()
                .filter(r -> "TODOS".equals(estado) || r.calcularSituacion().equals(estado))
                .filter(r -> fechaDesde == null || !r.fechaPrestamo().isBefore(fechaDesde))
                .filter(r -> fechaHasta == null || !r.fechaPrestamo().isAfter(fechaHasta))
                .filter(r -> texto.isEmpty()
                        || r.codigoEstudiante().toLowerCase(Locale.ROOT).contains(texto)
                        || r.nombreEstudiante().toLowerCase(Locale.ROOT).contains(texto)
                        || r.codigoEquipo().toLowerCase(Locale.ROOT).contains(texto)
                        || r.descripcionEquipo().toLowerCase(Locale.ROOT).contains(texto))
                .toList();
    }

    public record RegistroReporte(
            int idPrestamo,
            String codigoEstudiante,
            String nombreEstudiante,
            String codigoEquipo,
            String descripcionEquipo,
            LocalDate fechaPrestamo,
            LocalDate fechaPrevista,
            LocalDate fechaDevolucion,
            String condicionRetorno
    ) {
        public String calcularSituacion() {
            if (fechaDevolucion != null) {
                return "DEVUELTO";
            }
            if (fechaPrevista.isBefore(LocalDate.now())) {
                return "VENCIDO";
            }
            return "ACTIVO";
        }
    }
}