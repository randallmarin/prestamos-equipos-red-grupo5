package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import java.sql.*;
import java.time.*;
import java.util.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario;

public class ReporteService {
    public static final String CONSULTA_HISTORIAL = "Historial general de préstamos";
    public static final String CONSULTA_ABIERTOS = "Préstamos abiertos (Activos y Vencidos)";
    public static final String CONSULTA_VENCIDOS = "Préstamos vencidos";
    public static final String CONSULTA_DEVUELTOS = "Historial de devoluciones";

    public static final String ORDEN_FECHA_DESC = "Fecha préstamo (más reciente)";
    public static final String ORDEN_FECHA_ASC = "Fecha préstamo (más antigua)";
    public static final String ORDEN_PREVISTA_ASC = "Fecha prevista (próxima primero)";
    public static final String ORDEN_SITUACION = "Situación (Vencido → Activo → Devuelto)";


    @FunctionalInterface interface Fuente {
        List<RegistroReporte> consultar(Filtro filtro) throws SQLException;
    }
    record Filtro(String tipo,String estado,LocalDate desde,LocalDate hasta,String texto,String orden) {}
    private final Fuente fuente;
    public ReporteService(){ this(ReporteService::consultarSql); }
    ReporteService(Fuente fuente){ this.fuente=Objects.requireNonNull(fuente); }

    public List<RegistroReporte> obtenerHistorialGeneral() throws SQLException {return consultarConFiltros(CONSULTA_HISTORIAL,"TODOS",null,null,"");}
    public List<RegistroReporte> obtenerPrestamosActivos() throws SQLException {return consultarConFiltros(CONSULTA_ABIERTOS,"ACTIVO",null,null,"");}
    public List<RegistroReporte> obtenerPrestamosDevueltos() throws SQLException {return consultarConFiltros(CONSULTA_DEVUELTOS,"TODOS",null,null,"");}
    public List<RegistroReporte> obtenerPrestamosVencidos() throws SQLException {return consultarConFiltros(CONSULTA_VENCIDOS,"TODOS",null,null,"");}
    public List<RegistroReporte> obtenerPrestamosAbiertos() throws SQLException {return consultarConFiltros(CONSULTA_ABIERTOS,"TODOS",null,null,"");}

    public List<RegistroReporte> consultarConFiltros(String tipo,String estado,LocalDate desde,LocalDate hasta,String texto) throws SQLException {
        return consultarConFiltros(tipo,estado,desde,hasta,texto,ORDEN_FECHA_DESC);
    }
    public List<RegistroReporte> consultarConFiltros(String tipo,String estado,LocalDate desde,LocalDate hasta,String texto,String orden) throws SQLException {
        if(desde!=null&&hasta!=null&&desde.isAfter(hasta))
            throw new IllegalArgumentException("La fecha 'Desde' no puede ser mayor que 'Hasta'.");
        if(hasta!=null&&hasta.getYear()>=9999)throw new IllegalArgumentException("Fecha Hasta fuera del rango admitido.");
        tipo=tipo==null?CONSULTA_HISTORIAL:tipo;
        estado=estado==null?"TODOS":estado;
        orden=orden==null?ORDEN_FECHA_DESC:orden;
        if(!Set.of(CONSULTA_HISTORIAL,CONSULTA_ABIERTOS,CONSULTA_VENCIDOS,CONSULTA_DEVUELTOS).contains(tipo)
            ||!Set.of("TODOS","ACTIVO","VENCIDO","DEVUELTO").contains(estado)
            ||!Set.of(ORDEN_FECHA_ASC,ORDEN_FECHA_DESC,ORDEN_PREVISTA_ASC,ORDEN_SITUACION).contains(orden))
            throw new IllegalArgumentException("Filtro inválido.");
        return List.copyOf(fuente.consultar(new Filtro(tipo,estado,desde,hasta,texto==null?"":texto.strip(),orden)));
    }
    record Consulta(String sql,List<Object> parametros){}
    static Consulta preparar(Filtro f){
        StringBuilder sql=new StringBuilder("""
            SELECT p.id_prestamo,s.codigo_universitario,CONCAT(s.nombres,N' ',s.apellidos) nombre,
                   e.codigo_inventario,CONCAT(e.tipo,N' ',e.marca,N' ',e.modelo) equipo,
                   p.fecha_prestamo,p.fecha_prevista,p.fecha_devolucion,p.condicion_retorno,p.situacion
            FROM dbo.vw_SituacionPrestamos p
            JOIN dbo.Estudiante s ON s.id_estudiante=p.id_estudiante
            JOIN dbo.Equipo e ON e.id_equipo=p.id_equipo
            WHERE 1=1
            """);
        List<Object> args=new ArrayList<>();
        switch(f.tipo()){
            case CONSULTA_ABIERTOS -> sql.append(" AND p.fecha_devolucion IS NULL");
            case CONSULTA_VENCIDOS -> sql.append(" AND p.situacion=N'VENCIDO'");
            case CONSULTA_DEVUELTOS -> sql.append(" AND p.fecha_devolucion IS NOT NULL");
            default -> {}
        }
        if(!"TODOS".equals(f.estado())){sql.append(" AND p.situacion=?");args.add(f.estado());}
        if(f.desde()!=null){sql.append(" AND p.fecha_prestamo>=?");args.add(f.desde().atStartOfDay());}
        if(f.hasta()!=null){sql.append(" AND p.fecha_prestamo<?");args.add(f.hasta().plusDays(1).atStartOfDay());}
        if(!f.texto().isEmpty()){
            // CHARINDEX trata caracteres especiales como texto literal, sin comodines.
            sql.append("""
                 AND (CHARINDEX(LOWER(?),LOWER(s.codigo_universitario))>0
                   OR CHARINDEX(LOWER(?),LOWER(CONCAT(s.nombres,N' ',s.apellidos)))>0
                   OR CHARINDEX(LOWER(?),LOWER(e.codigo_inventario))>0
                   OR CHARINDEX(LOWER(?),LOWER(CONCAT(e.tipo,N' ',e.marca,N' ',e.modelo)))>0
                   OR CHARINDEX(LOWER(?),LOWER(CONCAT(N'PRE-',p.id_prestamo)))>0)
                """);
            for(int i=0;i<5;i++)args.add(f.texto());
        }
        sql.append(switch(f.orden()){
            case ORDEN_FECHA_ASC -> " ORDER BY p.fecha_prestamo ASC,p.id_prestamo ASC";
            case ORDEN_PREVISTA_ASC -> " ORDER BY p.fecha_prevista ASC,p.id_prestamo ASC";
            case ORDEN_SITUACION -> " ORDER BY CASE p.situacion WHEN N'VENCIDO' THEN 1 WHEN N'ACTIVO' THEN 2 ELSE 3 END,p.fecha_prevista,p.id_prestamo";
            default -> " ORDER BY p.fecha_prestamo DESC,p.id_prestamo DESC";
        });
        return new Consulta(sql.toString(),List.copyOf(args));
    }
    private static List<RegistroReporte> consultarSql(Filtro filtro) throws SQLException {
        var consulta=preparar(filtro);
        try(var c=ConexionBD.conectar()){
            PermisosUsuario.exigirUsuarioVigente(c,PermisosUsuario.Permiso.CONSULTAR_REPORTES);
            try(var ps=c.prepareStatement(consulta.sql())){
                int i=1;
                for(Object a:consulta.parametros()){
                    if(a instanceof LocalDateTime fecha)ps.setObject(i++,fecha);
                    else ps.setNString(i++,String.valueOf(a));
                }
                try(var rs=ps.executeQuery()){
                    List<RegistroReporte> filas=new ArrayList<>();
                    while(rs.next())filas.add(new RegistroReporte(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5),
                        rs.getObject(6,LocalDateTime.class),rs.getObject(7,LocalDateTime.class),rs.getObject(8,LocalDateTime.class),rs.getString(9),rs.getString(10)));
                    return List.copyOf(filas);
                }
            }
        }
    }
    public record RegistroReporte(int idPrestamo,String codigoEstudiante,String nombreEstudiante,String codigoEquipo,String descripcionEquipo,
         LocalDateTime fechaPrestamo,LocalDateTime fechaPrevista,LocalDateTime fechaDevolucion,String condicionRetorno,String situacionCalculada){
        public String estadoAlmacenado(){return fechaDevolucion==null?"ABIERTO":"DEVUELTO";}
    }
}
