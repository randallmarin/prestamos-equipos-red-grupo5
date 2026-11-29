package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import org.junit.jupiter.api.Test;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.ReporteService.RegistroReporte;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReporteServiceTest {

    private final ReporteService service = new ReporteService();

    @Test
    void debeDistinguirVencidoCalculadoDeEstadoAlmacenado() {
        List<RegistroReporte> vencidos = service.obtenerPrestamosVencidos();
        assertEquals(1, vencidos.size());

        RegistroReporte vencido = vencidos.getFirst();
        assertEquals("ABIERTO", vencido.estadoAlmacenado());
        assertEquals("VENCIDO", vencido.situacionCalculada());
    }

    @Test
    void debeClasificarPorSituacionYFechas() {
        List<RegistroReporte> porSituacion = service.consultarConFiltros(
                ReporteService.CONSULTA_HISTORIAL, "TODOS", null, null, "", ReporteService.ORDEN_SITUACION);

        assertEquals("VENCIDO", porSituacion.getFirst().situacionCalculada());
        assertEquals("DEVUELTO", porSituacion.getLast().situacionCalculada());

        List<RegistroReporte> porFechaAsc = service.consultarConFiltros(
                ReporteService.CONSULTA_HISTORIAL, "TODOS", null, null, "", ReporteService.ORDEN_FECHA_ASC);
        assertTrue(!porFechaAsc.getFirst().fechaPrestamo().isAfter(porFechaAsc.getLast().fechaPrestamo()));
    }

    @Test
    void debeProbarCombinacionesYSinCoincidencias() {
        LocalDate hoy = LocalDate.now();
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
        LocalDate hoy = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () ->
                service.consultarConFiltros(
                        ReporteService.CONSULTA_HISTORIAL, "TODOS", hoy, hoy.minusDays(5), "", ReporteService.ORDEN_FECHA_DESC));
    }
}