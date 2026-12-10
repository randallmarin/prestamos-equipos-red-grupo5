package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import org.junit.jupiter.api.Test;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.ReporteService.RegistroReporte;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReporteServiceTest {

    private final LocalDateTime ahora = LocalDateTime.now().withNano(0);

    private final ReporteService service = new ReporteService(List.of(
            new RegistroReporte(101, "EST-001", "Ana Torres", "RT-001", "Router Cisco 2911",
                    ahora.minusDays(1), ahora.plusDays(3), null, null, "ACTIVO"),
            new RegistroReporte(102, "EST-002", "Carlos Mendoza", "SW-004", "Switch Cisco 2960",
                    ahora.minusDays(10), ahora.minusDays(7), ahora.minusDays(7), "OPERATIVO", "DEVUELTO"),
            new RegistroReporte(103, "EST-003", "Lucía Paredes", "AP-002", "Access Point Ubiquiti",
                    ahora.minusDays(8), ahora.minusDays(2), null, null, "VENCIDO"),
            new RegistroReporte(104, "EST-004", "Diego Quispe", "RT-003", "Router MikroTik RB750",
                    ahora.minusDays(15), ahora.minusDays(12), ahora.minusDays(11), "DANADO", "DEVUELTO"),
            new RegistroReporte(105, "EST-005", "Valeria Rojas", "SW-009", "Switch TP-Link 24P",
                    ahora, ahora.plusDays(5), null, null, "ACTIVO")
    ));

    @Test
    void debeDistinguirVencidoCalculadoDeEstadoAlmacenado() throws SQLException {
        List<RegistroReporte> vencidos = service.obtenerPrestamosVencidos();
        assertEquals(1, vencidos.size());

        RegistroReporte vencido = vencidos.getFirst();
        assertEquals("ABIERTO", vencido.estadoAlmacenado());
        assertEquals("VENCIDO", vencido.situacionCalculada());
    }

    @Test
    void debeClasificarPorSituacionYFechas() throws SQLException {
        List<RegistroReporte> porSituacion = service.consultarConFiltros(
                ReporteService.CONSULTA_HISTORIAL, "TODOS", null, null, "", ReporteService.ORDEN_SITUACION);

        assertEquals("VENCIDO", porSituacion.getFirst().situacionCalculada());
        assertEquals("DEVUELTO", porSituacion.getLast().situacionCalculada());

        List<RegistroReporte> porFechaAsc = service.consultarConFiltros(
                ReporteService.CONSULTA_HISTORIAL, "TODOS", null, null, "", ReporteService.ORDEN_FECHA_ASC);
        assertFalse(porFechaAsc.getFirst().fechaPrestamo().isAfter(porFechaAsc.getLast().fechaPrestamo()));
    }

    @Test
    void debeProbarCombinacionesYSinCoincidencias() throws SQLException {
        LocalDate hoy = ahora.toLocalDate();
        List<RegistroReporte> combinado = service.consultarConFiltros(
                ReporteService.CONSULTA_ABIERTOS, "ACTIVO", hoy.minusDays(2), hoy, "RT-001", ReporteService.ORDEN_FECHA_DESC);
        assertEquals(1, combinado.size());
        assertEquals(101, combinado.getFirst().idPrestamo());

        List<RegistroReporte> sinCoincidencias = service.consultarConFiltros(
                ReporteService.CONSULTA_DEVUELTOS, "VENCIDO", null, null, "", ReporteService.ORDEN_FECHA_DESC);
        assertTrue(sinCoincidencias.isEmpty());
    }

    @Test
    void debeRechazarRangoDeFechasInvalido() {
        LocalDate hoy = ahora.toLocalDate();
        assertThrows(IllegalArgumentException.class, () ->
                service.consultarConFiltros(
                        ReporteService.CONSULTA_HISTORIAL, "TODOS", hoy, hoy.minusDays(5), "", ReporteService.ORDEN_FECHA_DESC));
    }
}