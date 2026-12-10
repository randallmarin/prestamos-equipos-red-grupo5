import java.sql.*;
import java.time.*;
import java.util.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.ReporteService;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.ReporteService.RegistroReporte;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario.Permiso;

public class PruebaP58 {
    static int aprobadas=0;
    static void ok(boolean b,String mensaje){
        if(!b)throw new AssertionError(mensaje);
        aprobadas++;System.out.println("OK "+aprobadas+": "+mensaje);
    }
    static List<Integer> idsSql(String condicion,Object... args)throws SQLException{
        try(var c=ConexionBD.conectar();var p=c.prepareStatement("SELECT id_prestamo FROM dbo.vw_SituacionPrestamos WHERE "+condicion+" ORDER BY id_prestamo")){
            for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);
            try(var r=p.executeQuery()){var ids=new ArrayList<Integer>();while(r.next())ids.add(r.getInt(1));return ids;}
        }
    }
    static List<Integer> ids(List<RegistroReporte> filas){return filas.stream().map(RegistroReporte::idPrestamo).sorted().toList();}
    static int disponible()throws SQLException{
        try(var c=ConexionBD.conectar();var p=c.prepareStatement("SELECT disponible FROM dbo.vw_DisponibilidadEquipos WHERE codigo_inventario=?")){
            p.setNString(1,"RT-001");try(var r=p.executeQuery()){if(!r.next())throw new IllegalStateException("Falta RT-001");return r.getInt(1);}
        }
    }
    static RegistroReporte uno(ReporteService m5,int id,String estado)throws SQLException{
        return m5.consultarConFiltros(ReporteService.CONSULTA_HISTORIAL,estado,null,null,"PRE-"+id)
            .stream().filter(r->r.idPrestamo()==id).findFirst().orElseThrow(()->new AssertionError("M5 no encuentra ID "+id+" "+estado));
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1||!"--demo-local".equals(args[0]))throw new IllegalArgumentException("Use --demo-local");
        LocalDate hoy;
        try(var c=ConexionBD.conectar();var s=c.createStatement();var r=s.executeQuery("SELECT DB_NAME(),CONVERT(date,SYSDATETIME())")){
            if(!r.next()||!"PrestamosEquiposRed".equalsIgnoreCase(r.getString(1))||!c.getMetaData().getURL().startsWith("jdbc:sqlserver://127.0.0.1:1433"))
                throw new IllegalStateException("Solo base demo local");
            hoy=r.getObject(2,LocalDate.class);
        }
        var consola=System.console();if(consola==null)throw new IllegalStateException("Ejecutar en PowerShell interactivo");
        char[] clave=consola.readPassword("Clave de encargado_demo: ");
        try{SesionUsuario.iniciar(new ServicioAutenticacion().autenticar("encargado_demo",new String(clave)).orElseThrow());}
        finally{Arrays.fill(clave,'\0');}
        Integer id=null;
        try{
            var m3=new PrestamoService();
            var m4=new DevolucionJdbcService(ConexionBD::conectar,(c,w)->PermisosUsuario.exigirUsuarioVigente(c,w?Permiso.REGISTRAR_DEVOLUCION:Permiso.CONSULTAR_DEVOLUCIONES).getId());
            var m5=new ReporteService();
            ok(m3.buscarEstudiante("DEMO001").isPresent(),"M1 estudiante DEMO001");
            ok(disponible()==1,"M2 RT-001 disponible inicialmente");
            // Consultas independientes; no se modifican datos para probar filtros.
            ok(ids(m5.obtenerHistorialGeneral()).equals(idsSql("1=1")),"M5 historial coincide con SQL");
            ok(ids(m5.obtenerPrestamosActivos()).equals(idsSql("situacion=N'ACTIVO'")),"M5 activos coinciden con SQL");
            ok(ids(m5.obtenerPrestamosVencidos()).equals(idsSql("situacion=N'VENCIDO'")),"M5 vencidos coinciden con SQL");
            ok(ids(m5.obtenerPrestamosDevueltos()).equals(idsSql("fecha_devolucion IS NOT NULL")),"M5 devueltos coinciden con SQL");
            ok(ids(m5.obtenerPrestamosAbiertos()).equals(idsSql("fecha_devolucion IS NULL")),"M5 abiertos coinciden con SQL");
            try{m5.consultarConFiltros(null,null,hoy,hoy.minusDays(1),"");throw new AssertionError("Rango invalido aceptado");}
            catch(IllegalArgumentException e){ok(true,"M5 rango invalido rechazado");}
            ok(m5.consultarConFiltros(null,null,null,null,"ZZ_P58_SIN_COINCIDENCIAS_9E84").isEmpty(),"M5 sin coincidencias");
            id=m3.registrar("DEMO001","RT-001",hoy.atStartOfDay(),hoy.plusDays(1).atTime(23,59,59)).getIdPrestamo();
            final int nuevo=id;System.out.println("ID NUEVO DEL FLUJO: "+id);
            ok(disponible()==0,"M3 prestamo registrado; M2 no disponible");
            ok("ACTIVO".equals(uno(m5,id,"ACTIVO").situacionCalculada()),"M5 muestra el mismo ID ACTIVO");
            var antes=idsSql("1=1");
            try{m3.registrar("DEMO001","RT-001",hoy.atStartOfDay(),hoy.plusDays(1).atTime(23,59,59));throw new AssertionError("Duplicado aceptado");}
            catch(IllegalArgumentException e){ok(e.getMessage().contains("PRESTAMO_ABIERTO"),"M3 rechazo de duplicado");}
            ok(antes.equals(idsSql("1=1")),"SQL no agrega prestamo duplicado");
            ok(m4.buscarPrestamosActivos(String.valueOf(id)).stream().anyMatch(x->x.id()==nuevo),"M4 encuentra el mismo ID abierto");
            var retorno=m4.registrarDevolucion(id,hoy,"OPERATIVO","Prueba integral P58 M1-M5");
            var dev=uno(m5,id,"DEVUELTO");
            ok("DEVUELTO".equals(dev.situacionCalculada())&&"OPERATIVO".equals(dev.condicionRetorno())&&retorno.fecha().equals(dev.fechaDevolucion()),"M5 mismo ID DEVUELTO, condicion y hora efectiva");
            ok(disponible()==1,"M2 disponible tras devolucion");
            ok(!ids(m5.obtenerPrestamosAbiertos()).contains(id),"M5 excluye ID devuelto de abiertos");
            var combinado=m5.consultarConFiltros(ReporteService.CONSULTA_DEVUELTOS,"DEVUELTO",hoy,hoy,"RT-001");
            ok(ids(combinado).contains(id)&&combinado.stream().allMatch(x->x.fechaPrestamo().toLocalDate().equals(hoy)&&x.codigoEquipo().equals("RT-001")&&"DEVUELTO".equals(x.situacionCalculada())),"M5 filtros combinados");
            ok(ids(m5.obtenerHistorialGeneral()).stream().filter(x->x==nuevo).count()==1,"Historial conserva exactamente un ID");
            try(var c=ConexionBD.conectar();var p=c.prepareStatement("SELECT situacion,condicion_retorno,fecha_devolucion,id_usuario_devolucion FROM dbo.vw_SituacionPrestamos WHERE id_prestamo=?")){
                p.setInt(1,id);try(var r=p.executeQuery()){
                    ok(r.next()&&"DEVUELTO".equals(r.getString(1))&&"OPERATIVO".equals(r.getString(2))&&retorno.fecha().equals(r.getObject(3,LocalDateTime.class))&&retorno.idUsuario()==r.getInt(4),"SQL final coincide con M4/M5");
                }
            }
            System.out.println("P58: "+aprobadas+"/20 COMPROBACIONES OK | ID "+id+" | "+retorno.fecha());
        }catch(Exception|AssertionError e){
            System.err.println("Prueba interrumpida. ID creado (si existe): "+id+". Consultar SQL antes de reintentar; no reiniciar datos ni repetir a ciegas.");
            throw e;
        }finally{SesionUsuario.cerrar();}
    }
}
