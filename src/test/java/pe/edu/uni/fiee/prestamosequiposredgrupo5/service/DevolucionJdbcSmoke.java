package pe.edu.uni.fiee.prestamosequiposredgrupo5.service;
import java.time.LocalDateTime;
public final class DevolucionJdbcSmoke {
    private static int total;
    private static void ok(boolean b){if(!b)throw new AssertionError("Caso "+(total+1));total++;}
    private static void rechazo(Runnable r){try{r.run();throw new AssertionError("No rechazo");}catch(IllegalArgumentException e){total++;}}
    public static void main(String[] args){
        var inicio=LocalDateTime.of(2026,12,6,10,30);
        var ahora=LocalDateTime.of(2026,12,8,19,30);
        ok(DevolucionJdbcService.resolverFecha(ahora.toLocalDate(),inicio,ahora).equals(ahora));
        ok(DevolucionJdbcService.resolverFecha(inicio.toLocalDate(),inicio,ahora).equals(inicio));
        ok(DevolucionJdbcService.resolverFecha(inicio.toLocalDate().plusDays(1),inicio,ahora).getHour()==0);
        rechazo(()->DevolucionJdbcService.resolverFecha(inicio.toLocalDate().minusDays(1),inicio,ahora));
        rechazo(()->DevolucionJdbcService.resolverFecha(ahora.toLocalDate().plusDays(1),inicio,ahora));
        ok("DANADO".equals(DevolucionJdbcService.condicion("Dañado")));
        ok("MANTENIMIENTO".equals(DevolucionJdbcService.condicion("En mantenimiento")));
        ok("OPERATIVO".equals(DevolucionJdbcService.condicion("Operativo")));
        rechazo(()->DevolucionJdbcService.condicion("otro"));
        System.out.println("OK: "+total+" verificaciones puras M4; no son pruebas SQL");
    }
}
