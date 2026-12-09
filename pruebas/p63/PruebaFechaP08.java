import java.time.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.DevolucionJdbcService;
public class PruebaFechaP08 {
    static int total;
    static void ok(boolean b,String caso){if(!b)throw new AssertionError(caso);total++;System.out.println("OK: "+caso);}
    static void rechazo(Runnable r,String caso){try{r.run();throw new AssertionError("Aceptado: "+caso);}catch(IllegalArgumentException e){ok(true,caso);}}
    public static void main(String[] args){
        var inicio=LocalDateTime.of(2026,12,6,10,30);
        var ahora=LocalDateTime.of(2026,12,9,14,19,2,450000000);
        var hoy=ahora.toLocalDate();
        ok(DevolucionJdbcService.resolverFecha(hoy,inicio,ahora).equals(ahora.withNano(0)),"Hora efectiva del servidor DATETIME2(0)");
        ok(DevolucionJdbcService.resolverFecha(hoy,ahora.withNano(0),ahora).equals(ahora.withNano(0)),"Limite igual a fecha prestamo");
        rechazo(()->DevolucionJdbcService.resolverFecha(hoy.minusDays(1),inicio,ahora),"Dia historico intermedio rechazado");
        rechazo(()->DevolucionJdbcService.resolverFecha(inicio.toLocalDate(),inicio,ahora),"Dia historico del prestamo rechazado");
        rechazo(()->DevolucionJdbcService.resolverFecha(inicio.toLocalDate().minusDays(1),inicio,ahora),"Fecha anterior al prestamo rechazada");
        rechazo(()->DevolucionJdbcService.resolverFecha(hoy.plusDays(1),inicio,ahora),"Fecha futura rechazada");
        rechazo(()->DevolucionJdbcService.resolverFecha(null,inicio,ahora),"Fecha nula rechazada");
        rechazo(()->DevolucionJdbcService.resolverFecha(hoy,ahora.plusSeconds(1),ahora),"Reloj anterior al prestamo rechazado");
        System.out.println("P08: "+total+"/8 PRUEBAS DE FECHA OK");
    }
}
