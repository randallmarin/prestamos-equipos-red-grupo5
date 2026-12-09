import java.sql.*;
import java.time.*;
import java.util.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.DevolucionJdbcService;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario.Permiso;

public class PruebaP56 {
    static void ok(boolean b,String s){if(!b)throw new AssertionError(s);System.out.println("OK: "+s);}
    static int autorizar(Connection c,boolean escritura)throws SQLException{
        return PermisosUsuario.exigirUsuarioVigente(c,escritura?Permiso.REGISTRAR_DEVOLUCION:Permiso.CONSULTAR_DEVOLUCIONES).getId();
    }
    static List<String> estado() throws SQLException {
        var datos=new ArrayList<String>();
        try(var c=ConexionBD.conectar();var s=c.createStatement()){
            for(String q:List.of("SELECT * FROM dbo.Prestamo ORDER BY id_prestamo","SELECT * FROM dbo.Equipo ORDER BY id_equipo")){
                try(var r=s.executeQuery(q)){
                    int n=r.getMetaData().getColumnCount();
                    while(r.next()){
                        var fila=new ArrayList<String>();
                        for(int i=1;i<=n;i++)fila.add(r.getString(i));
                        datos.add(fila.toString());
                    }
                }
            }
        }
        return datos;
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1||!args[0].equals("--demo-local"))throw new IllegalArgumentException("Use --demo-local");
        int inexistente;LocalDate hoy;
        try(var c=ConexionBD.conectar();var s=c.createStatement();var r=s.executeQuery("SELECT DB_NAME(), CONVERT(date,SYSDATETIME()), COALESCE(MAX(id_prestamo),0)+1 FROM dbo.Prestamo")){
            if(!r.next()||!"PrestamosEquiposRed".equalsIgnoreCase(r.getString(1))||!c.getMetaData().getURL().startsWith("jdbc:sqlserver://127.0.0.1:1433"))throw new IllegalStateException("Solo base demo local");
            hoy=r.getObject(2,LocalDate.class);inexistente=r.getInt(3);
        }
        var consola=System.console();if(consola==null)throw new IllegalStateException("Ejecutar desde PowerShell");
        char[] clave=consola.readPassword("Clave del usuario encargado_demo (aplicacion): ");
        try{SesionUsuario.iniciar(new ServicioAutenticacion().autenticar("encargado_demo",new String(clave)).orElseThrow());}
        finally{Arrays.fill(clave,'\0');}
        try{
            var servicio=new DevolucionJdbcService(ConexionBD::conectar,PruebaP56::autorizar);
            var antes=estado();
            System.out.println("ID inexistente: "+inexistente+" | Filas SQL antes: "+antes.size());
            ok(servicio.buscarPrestamosActivos(Integer.toString(inexistente)).stream().noneMatch(a->a.id()==inexistente),"Busqueda no encuentra ID inexistente");
            try{servicio.registrarDevolucion(inexistente,hoy,"OPERATIVO","Prueba P56");throw new AssertionError("Acepto ID inexistente");}
            catch(IllegalArgumentException e){ok(e.getMessage().contains("inexistente"),"Rechazo de prestamo inexistente");}
            try{servicio.registrarDevolucion(6,hoy,"OPERATIVO","Prueba P56 duplicada");throw new AssertionError("Acepto ID 6 cerrado");}
            catch(IllegalArgumentException e){ok(e.getMessage().contains("cerrado")||e.getMessage().contains("abierto"),"Rechazo secuencial PRE-006 ya devuelto");}
            var despues=estado();
            System.out.println("Filas SQL despues: "+despues.size());
            ok(antes.equals(despues),"SQL antes/despues identico en Prestamo y Equipo");
            ok(servicio.listarPrestamosActivos().stream().noneMatch(a->a.id()==6||a.id()==7),"PRE-006 y PRE-007 excluidos de abiertos");
            ok(servicio.listarDevolucionesRegistradas().stream().filter(a->a.id()==6||a.id()==7).count()==2,"Historial conserva PRE-006 y PRE-007");
            System.out.println("P56: 6/6 COMPROBACIONES COMPLEMENTARIAS OK");
        }finally{SesionUsuario.cerrar();}
    }
}
