package pe.edu.uni.fiee.prestamosequiposredgrupo5;
import java.time.*;
import java.util.*;

/** Datos temporales en memoria; no sustituye el contrato común. */
public final class PrestamoDemoService {
    public record Alumno(int id, String codigo, String nombre) {}
    public record Equipo(int id, String codigo, String nombre, String estado, boolean activo) {}
    public record PrestamoDemo(int id, Alumno alumno, Equipo equipo, LocalDateTime entrega, LocalDateTime prevista, int usuario) {}
    private final List<Alumno> alumnos = List.of(new Alumno(1,"20231234A","Carlos Pérez"), new Alumno(2,"20235678B","María López"));
    private final List<Equipo> equipos = List.of(new Equipo(1,"RT-001","Router Cisco","OPERATIVO",true),new Equipo(2,"SW-001","Switch Cisco","OPERATIVO",true),new Equipo(3,"AP-001","Punto de acceso","DANADO",true),new Equipo(4,"RT-002","Router MikroTik","OPERATIVO",true),new Equipo(5,"SW-002","Switch inactivo","OPERATIVO",false),new Equipo(6,"AP-002","Punto de acceso","MANTENIMIENTO",true));
    private final List<PrestamoDemo> abiertos = new ArrayList<>();
    public PrestamoDemoService(){ var ahora=LocalDateTime.now(); abiertos.add(new PrestamoDemo(1,alumnos.get(1),equipos.get(3),ahora.minusDays(2),ahora.minusDays(1),1)); }
    public Optional<Alumno> buscarEstudiante(String codigo){return alumnos.stream().filter(a->a.codigo().equalsIgnoreCase(codigo.trim())).findFirst();}
    public Optional<Equipo> buscarEquipo(String codigo){return equipos.stream().filter(e->e.codigo().equalsIgnoreCase(codigo.trim())).findFirst();}
    public synchronized String motivo(Equipo e){if(!e.activo())return "Equipo dado de baja";if(!e.estado().equals("OPERATIVO"))return "Equipo no operativo: "+e.estado();if(abiertos.stream().anyMatch(p->p.equipo().id()==e.id()))return "Equipo con préstamo abierto";return "Disponible";}
    public synchronized PrestamoDemo registrar(String alumno,String equipo,LocalDateTime entrega,LocalDateTime prevista){
        var a=buscarEstudiante(alumno).orElseThrow(()->new IllegalArgumentException("Estudiante inexistente"));
        var e=buscarEquipo(equipo).orElseThrow(()->new IllegalArgumentException("Equipo inexistente"));
        if(entrega==null||prevista==null||prevista.isBefore(entrega))throw new IllegalArgumentException("Fechas inválidas");
        String m=motivo(e);if(!m.equals("Disponible"))throw new IllegalArgumentException(m);
        var p=new PrestamoDemo(abiertos.size()+1,a,e,entrega,prevista,1);abiertos.add(p);return p;
    }
    public synchronized List<PrestamoDemo> listar(){return List.copyOf(abiertos);}
}
