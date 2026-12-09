package pe.edu.uni.fiee.prestamosequiposredgrupo5.service;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.dao.DevolucionDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/** M4 JDBC. Los adaptadores de conexion y autorizacion son los comunes de M1.
 * No hay credenciales ni sesion demo en este servicio. */
public final class DevolucionJdbcService {
    @FunctionalInterface public interface Conexion { Connection abrir() throws SQLException; }
    @FunctionalInterface public interface Autorizacion {
        int exigir(Connection c, boolean escritura) throws SQLException;
    }
    private final Conexion conexion;
    private final Autorizacion autorizacion;
    private final DevolucionDAO dao=new DevolucionDAO();
    public DevolucionJdbcService(Conexion conexion, Autorizacion autorizacion){
        this.conexion=java.util.Objects.requireNonNull(conexion);
        this.autorizacion=java.util.Objects.requireNonNull(autorizacion);
    }
    public List<DevolucionDAO.Abierto> listarPrestamosActivos() throws SQLException {
        try(var c=conexion.abrir()){autorizacion.exigir(c,false);return dao.listar(c);}
    }
    public List<DevolucionDAO.Abierto> buscarPrestamosActivos(String texto) throws SQLException {
        String q=texto==null?"":texto.trim().toLowerCase(Locale.ROOT);
        return listarPrestamosActivos().stream().filter(r->q.isEmpty()||
            String.format("PRE-%03d",r.id()).toLowerCase(Locale.ROOT).contains(q)||
            Integer.toString(r.id()).equals(q)||r.codigoEstudiante().toLowerCase(Locale.ROOT).contains(q)||
            r.estudiante().toLowerCase(Locale.ROOT).contains(q)||r.codigoEquipo().toLowerCase(Locale.ROOT).contains(q)||
            r.equipo().toLowerCase(Locale.ROOT).contains(q)).toList();
    }
    public List<DevolucionDAO.Retorno> listarDevolucionesRegistradas() throws SQLException {
        try(var c=conexion.abrir()){autorizacion.exigir(c,false);return dao.historial(c);}
    }
    public static String condicion(String valor){
        if(valor==null) throw new IllegalArgumentException("Seleccione condicion.");
        return switch(valor.strip().toUpperCase(Locale.ROOT)){
            case "OPERATIVO" -> "OPERATIVO";
            case "DANADO","DAÑADO" -> "DANADO";
            case "MANTENIMIENTO","EN MANTENIMIENTO" -> "MANTENIMIENTO";
            default -> throw new IllegalArgumentException("Condicion invalida.");
        };
    }
    public static LocalDateTime resolverFecha(LocalDate dia,LocalDateTime inicio,LocalDateTime ahora){
        if(dia==null||dia.isBefore(inicio.toLocalDate())||dia.isAfter(ahora.toLocalDate()))
            throw new IllegalArgumentException("Fecha de devolucion fuera del intervalo permitido.");
        // DatePicker: hoy = hora real del servidor; fecha pasada = inicio del dia,
        // ajustado a la hora del prestamo cuando corresponde al mismo dia.
        LocalDateTime fecha=dia.equals(ahora.toLocalDate())?ahora.withNano(0):dia.atStartOfDay();
        if(fecha.isBefore(inicio)&&dia.equals(inicio.toLocalDate())) fecha=inicio;
        if(fecha.isBefore(inicio)||fecha.isAfter(ahora))
            throw new IllegalArgumentException("Hora de devolucion invalida.");
        return fecha;
    }
    public DevolucionDAO.Retorno registrarDevolucion(int id,LocalDate dia,String estado,String observaciones) throws SQLException {
        if(id<=0||dia==null) throw new IllegalArgumentException("Seleccione prestamo y fecha.");
        String cond=condicion(estado);
        String obs=observaciones==null?"":observaciones.strip();
        if(obs.length()>500) throw new IllegalArgumentException("Observaciones: maximo 500 caracteres.");
        if(!"OPERATIVO".equals(cond)&&obs.isBlank())
            throw new IllegalArgumentException("Describa el dano o mantenimiento.");
        try(var c=conexion.abrir()){
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try{
                int usuario=autorizacion.exigir(c,true);
                if(usuario<=0) throw new SecurityException("Usuario no autorizado.");
                int equipo=dao.equipoDePrestamo(c,id);
                dao.bloquearEquipo(c,equipo);
                LocalDateTime inicio=dao.fechaAbierta(c,id,equipo);
                LocalDateTime fecha=resolverFecha(dia,inicio,dao.ahoraServidor(c));
                dao.cerrar(c,id,equipo,fecha,cond,obs,usuario);
                c.commit();
                return new DevolucionDAO.Retorno(id,fecha,cond,obs,usuario);
            }catch(SQLException|RuntimeException ex){
                try{c.rollback();}catch(SQLException rb){ex.addSuppressed(rb);}
                throw ex;
            }
        }
    }
}
