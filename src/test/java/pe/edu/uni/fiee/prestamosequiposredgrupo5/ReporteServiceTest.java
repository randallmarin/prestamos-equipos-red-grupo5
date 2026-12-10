package pe.edu.uni.fiee.prestamosequiposredgrupo5;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class ReporteServiceTest {
    @Test void rangoInvalidoNoConsulta(){
        var s=new ReporteService(f->{throw new AssertionError("No consultar");});
        assertThrows(IllegalArgumentException.class,()->s.consultarConFiltros(null,null,LocalDate.of(2026,12,9),LocalDate.of(2026,12,8),""));
    }
    @Test void parametrosYLimites(){
        var d=LocalDate.of(2026,12,9);
        var f=new ReporteService.Filtro(ReporteService.CONSULTA_ABIERTOS,"ACTIVO",d,d,"RT-001%'_",ReporteService.ORDEN_FECHA_ASC);
        var q=ReporteService.preparar(f);
        assertTrue(q.sql().contains("fecha_devolucion IS NULL"));
        assertTrue(q.sql().contains("p.situacion=?"));
        assertFalse(q.sql().contains(f.texto()));
        assertEquals(List.of("ACTIVO",d.atStartOfDay(),d.plusDays(1).atStartOfDay(),f.texto(),f.texto(),f.texto(),f.texto(),f.texto()),q.parametros());
    }
    @Test void consultasYOrden(){
        for(String tipo:List.of(ReporteService.CONSULTA_HISTORIAL,ReporteService.CONSULTA_ABIERTOS,ReporteService.CONSULTA_VENCIDOS,ReporteService.CONSULTA_DEVUELTOS)){
            var q=ReporteService.preparar(new ReporteService.Filtro(tipo,"TODOS",null,null,"",ReporteService.ORDEN_SITUACION));
            assertTrue(q.sql().contains("vw_SituacionPrestamos"));
            assertTrue(q.sql().contains("ORDER BY CASE p.situacion"));
            assertTrue(q.parametros().isEmpty());
        }
    }
    @Test void situacionVieneDeSql(){
        var fecha=LocalDateTime.of(2026,12,9,12,0);
        var r=new ReporteService.RegistroReporte(1,"DEMO001","Demo","RT-001","Router",fecha,fecha,null,null,"VENCIDO");
        assertEquals("ABIERTO",r.estadoAlmacenado());assertEquals("VENCIDO",r.situacionCalculada());
    }
    @Test void ceroFilasYFiltro(){
        var s=new ReporteService(f->{assertEquals("DEVUELTO",f.estado());return List.of();});
        assertTrue(assertDoesNotThrow(()->s.consultarConFiltros(ReporteService.CONSULTA_DEVUELTOS,"DEVUELTO",null,null,"1007")).isEmpty());
    }
    @Test void criterioInvalido(){
        var s=new ReporteService(f->{throw new AssertionError("No consultar");});
        assertThrows(IllegalArgumentException.class,()->s.consultarConFiltros(null,null,null,null,"","DROP TABLE"));
    }
}
