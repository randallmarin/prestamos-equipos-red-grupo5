import java.sql.*;
import java.nio.file.*;
import java.util.*;
import java.time.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.DevolucionJdbcService;

public class PruebaJdbcM4 {
    static Properties cfg=new Properties();
    static Connection abrir() throws SQLException {
        return DriverManager.getConnection(cfg.getProperty("db.url"),cfg.getProperty("db.user"),cfg.getProperty("db.password"));
    }
    static void ok(boolean b,String caso){if(!b)throw new AssertionError(caso);System.out.println("OK: "+caso);}
    static void verificar(int id,String estado,boolean disponible) throws SQLException {
        try(var c=abrir();var ps=c.prepareStatement("""
            SELECT p.situacion,p.condicion_retorno,e.estado_fisico,e.disponible,p.id_usuario_devolucion
            FROM dbo.vw_SituacionPrestamos p JOIN dbo.vw_DisponibilidadEquipos e ON e.id_equipo=p.id_equipo
            WHERE p.id_prestamo=?
            """)){
            ps.setInt(1,id);
            try(var r=ps.executeQuery()){
                ok(r.next()&&"DEVUELTO".equals(r.getString(1))&&estado.equals(r.getString(2))
                    &&estado.equals(r.getString(3))&&r.getBoolean(4)==disponible&&r.getInt(5)==2,
                    "SQL confirma cierre "+id+", "+estado+", disponible="+disponible);
            }
        }
    }
    public static void main(String[] args) throws Exception {
        if(args.length!=1||!Set.of("--lectura","--demo").contains(args[0]))throw new IllegalArgumentException("Use --lectura o --demo");
        try(var in=Files.newBufferedReader(Path.of("db/conexion.properties"))){cfg.load(in);}
        String url=cfg.getProperty("db.url","");
        if(!url.startsWith("jdbc:sqlserver://127.0.0.1:1433;"))throw new IllegalArgumentException("Solo laboratorio local.");
        LocalDate hoy;
        try(var c=abrir();var s=c.createStatement();var r=s.executeQuery("SELECT DB_NAME(),CONVERT(date,SYSDATETIME())")){
            if(!r.next()||!"PrestamosEquiposRed".equalsIgnoreCase(r.getString(1)))throw new IllegalStateException("Base incorrecta");
            hoy=r.getObject(2,LocalDate.class);
        }
        System.out.println("CONEXION JDBC EXITOSA");
        // Adaptador exclusivo de prueba: cuenta de aplicacion ficticia, no login real.
        var servicio=new DevolucionJdbcService(PruebaJdbcM4::abrir,(c,escritura)->{
            try(var ps=c.prepareStatement("SELECT id_usuario FROM dbo.Usuario WHERE id_usuario=2 AND nombre_usuario='encargado_demo' AND activo=1 AND rol='ENCARGADO'");var r=ps.executeQuery()){
                if(!r.next())throw new SecurityException("Cuenta demo esperada no existe");
                return r.getInt(1);
            }
        });
        var abiertos=servicio.listarPrestamosActivos();
        abiertos.forEach(a->System.out.println("ABIERTO: "+a.id()+" "+a.codigoEquipo()+" "+a.situacion()));
        System.out.println("Abiertos: "+abiertos.size()+" | Historial devuelto: "+servicio.listarDevolucionesRegistradas().size());
        if(args[0].equals("--lectura"))return;
        ok(abiertos.stream().anyMatch(a->a.id()==1&&a.codigoEquipo().equals("SW-002"))&&abiertos.stream().anyMatch(a->a.id()==2&&a.codigoEquipo().equals("RT-005")),"Precondiciones datos demo");
        servicio.registrarDevolucion(1,hoy,"OPERATIVO","Prueba M4 local");
        verificar(1,"OPERATIVO",true);
        servicio.registrarDevolucion(2,hoy,"DANADO","Prueba M4 dano ficticio");
        verificar(2,"DANADO",false);
        try{servicio.registrarDevolucion(1,hoy,"OPERATIVO","Duplicado");throw new AssertionError("Acepto duplicado");}
        catch(IllegalArgumentException e){System.out.println("OK: rechazo duplicado");}
        ok(servicio.listarPrestamosActivos().stream().noneMatch(a->a.id()==1||a.id()==2),"Prestamos cerrados fuera de lista abierta");
        ok(servicio.listarDevolucionesRegistradas().stream().filter(a->a.id()==1||a.id()==2).count()==2,"Historial conserva ambos prestamos");
        System.out.println("FIN PRUEBAS JDBC M4; datos demo modificados; no repetir sin preparar otros prestamos.");
    }
}
