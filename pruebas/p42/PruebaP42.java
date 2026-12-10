import java.sql.*;
import java.time.*;
import java.lang.reflect.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario.Permiso;

public class PruebaP42 {
    static void ok(boolean b,String s){if(!b)throw new AssertionError(s);System.out.println("OK: "+s);}
    static Object invoke(Object o,Method m,Object[] a)throws Throwable{
        try{return m.invoke(o,a);}catch(InvocationTargetException e){throw e.getCause();}
    }
    static Connection fallo(AtomicBoolean alcanzado)throws SQLException{
        Connection c=ConexionBD.conectar();
        return (Connection)Proxy.newProxyInstance(PruebaP42.class.getClassLoader(),new Class[]{Connection.class},(o,m,a)->{
            if(m.getName().equals("prepareStatement") && a[0] instanceof String sql && sql.startsWith("UPDATE dbo.Equipo SET estado_fisico")){
                alcanzado.set(true);
                throw new SQLException("P42_FALLO_INYECTADO");
            }
            return invoke(c,m,a);
        });
    }
    static int autorizar(Connection c,boolean escritura)throws SQLException{
        return PermisosUsuario.exigirUsuarioVigente(c,escritura?Permiso.REGISTRAR_DEVOLUCION:Permiso.CONSULTAR_DEVOLUCIONES).getId();
    }
    static String estado(int id)throws SQLException{
        try(var c=ConexionBD.conectar();var p=c.prepareStatement("""
            SELECT p.situacion,p.condicion_retorno,e.estado_fisico,e.disponible,p.id_usuario_devolucion,
                   p.fecha_devolucion,p.observaciones_retorno
            FROM dbo.vw_SituacionPrestamos p JOIN dbo.vw_DisponibilidadEquipos e ON e.id_equipo=p.id_equipo WHERE p.id_prestamo=?
            """)){
            p.setInt(1,id);try(var r=p.executeQuery()){
                if(!r.next())throw new SQLException("ID inexistente");
                return r.getString(1)+"|"+r.getString(2)+"|"+r.getString(3)+"|"+r.getInt(4)+"|"+r.getString(5)+"|"+r.getString(6)+"|"+r.getString(7);
            }
        }
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1||!args[0].equals("--demo-local"))throw new IllegalArgumentException("Use --demo-local");
        LocalDate hoy;
        try(var c=ConexionBD.conectar();var s=c.createStatement();var r=s.executeQuery("SELECT DB_NAME(),CONVERT(date,SYSDATETIME())")){
            if(!r.next()||!"PrestamosEquiposRed".equalsIgnoreCase(r.getString(1))||!c.getMetaData().getURL().startsWith("jdbc:sqlserver://127.0.0.1:1433"))throw new IllegalStateException("Solo base demo local");
            hoy=r.getObject(2,LocalDate.class);
        }
        var consola=System.console();
        if(consola==null)throw new IllegalStateException("Ejecutar desde PowerShell interactivo");
        char[] clave=consola.readPassword("Clave del usuario encargado_demo (aplicacion): ");
        try{SesionUsuario.iniciar(new ServicioAutenticacion().autenticar("encargado_demo",new String(clave)).orElseThrow());}
        finally{java.util.Arrays.fill(clave,'\0');}
        var servicio=new DevolucionJdbcService(ConexionBD::conectar,PruebaP42::autorizar);
        try{
            int id=new PrestamoService().registrar("DEMO001","RT-001",hoy.atStartOfDay(),hoy.plusDays(1).atTime(23,59,59)).getIdPrestamo();
            System.out.println("Prestamo demo nuevo: "+id);
            String antes=estado(id);
            ok(antes.startsWith("ACTIVO|null|OPERATIVO|0|null|null|null"),"Precondicion SQL: activo y no disponible");
            var alcanzado=new AtomicBoolean();
            var defectuoso=new DevolucionJdbcService(()->fallo(alcanzado),PruebaP42::autorizar);
            try{defectuoso.registrarDevolucion(id,hoy,"DANADO","Fallo controlado P42");throw new AssertionError("No fallo");}
            catch(SQLException e){ok(alcanzado.get()&&"P42_FALLO_INYECTADO".equals(e.getMessage())&&e.getSuppressed().length==0,"Fallo provocado despues de actualizar Prestamo");}
            ok(antes.equals(estado(id)),"ROLLBACK: prestamo y equipo conservan estado original");
            var pool=Executors.newFixedThreadPool(2);
            var preparados=new CountDownLatch(2);var inicio=new CountDownLatch(1);
            Callable<String> intento=()->{
                preparados.countDown();inicio.await();
                try{servicio.registrarDevolucion(id,hoy,"OPERATIVO","Concurrencia P42");return "EXITO";}
                catch(IllegalArgumentException e){if(!e.getMessage().contains("cerrado")&&!e.getMessage().contains("abierto"))throw e;return "RECHAZADO";}
            };
            try{
                var a=pool.submit(intento);var b=pool.submit(intento);
                if(!preparados.await(10,TimeUnit.SECONDS))throw new AssertionError("No preparados");
                inicio.countDown();
                String x=a.get(60,TimeUnit.SECONDS),y=b.get(60,TimeUnit.SECONDS);
                System.out.println("Intento A: "+x+" | Intento B: "+y);
                ok(!x.equals(y)&&java.util.Set.of(x,y).equals(java.util.Set.of("EXITO","RECHAZADO")),"CONCURRENCIA: un cierre y un rechazo");
            }finally{inicio.countDown();pool.shutdownNow();}
            String despues=estado(id);
            System.out.println("SQL final: "+despues);
            ok(despues.startsWith("DEVUELTO|OPERATIVO|OPERATIVO|1|2|"),"SQL: cerrado y equipo disponible");
            ok(servicio.listarPrestamosActivos().stream().noneMatch(a->a.id()==id),"No figura en abiertos");
            ok(servicio.listarDevolucionesRegistradas().stream().filter(a->a.id()==id).count()==1,"Historial conserva un cierre");
            System.out.println("P42: TODAS LAS COMPROBACIONES OK");
        }finally{SesionUsuario.cerrar();}
    }
}
