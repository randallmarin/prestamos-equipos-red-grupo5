package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import org.junit.jupiter.api.Test;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.ReporteService.RegistroReporte;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReporteServiceTest {

    private final ReporteService service = new ReporteService();

    @Test
    void debeRetornarHistorialGeneralYSoloLectura() {
        List<RegistroReporte> historial = service.obtenerHistorialGeneral();
        assertEquals(5, historial.size());
        assertThrows(UnsupportedOperationException.class, historial::clear);
    }

    @Test
    void debeFiltrarPrestamosActivosDevueltosYVencidos() {
        List<RegistroReporte> activos = service.obtenerPrestamosActivos();
        List<RegistroReporte> devueltos = service.obtenerPrestamosDevueltos();
        List<RegistroReporte> vencidos = service.obtenerPrestamosVencidos();

        assertEquals(2, activos.size());
        assertTrue(activos.stream().allMatch(r -> "ACTIVO".equals(r.calcularSituacion())));

        assertEquals(2, devueltos.size());
        assertTrue(devueltos.stream().allMatch(r -> "DEVUELTO".equals(r.calcularSituacion())));

        assertEquals(1, vencidos.size());
        assertTrue(vencidos.stream().allMatch(r -> "VENCIDO".equals(r.calcularSituacion())));
    }

    @Test
    void debeAplicarFiltrosCombinadosYSinResultados() {
        List<RegistroReporte> porCodigo = service.consultarConFiltros(
                ReporteService.CONSULTA_HISTORIAL, "TODOS", null, null, "RT-001");
        assertEquals(1, porCodigo.size());

        List<RegistroReporte> sinResultados = service.consultarConFiltros(
                ReporteService.CONSULTA_HISTORIAL, "TODOS", null, null, "ZZZ-999");
        assertTrue(sinResultados.isEmpty());
    }

    @Test
    void debeRechazarRangoDeFechasInvalido() {
        LocalDate hoy = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () ->
                service.consultarConFiltros(
                        ReporteService.CONSULTA_HISTORIAL, "TODOS", hoy, hoy.minusDays(5), ""));
    }
}