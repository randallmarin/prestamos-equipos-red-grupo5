package pe.edu.uni.fiee.prestamosequiposredgrupo5.model;

public class Equipo {

    // Atributos del equipo
    private int idEquipo;
    private String codigoInventario;
    private String tipo;
    private String marca;
    private String modelo;
    private String numeroSerie;
    private String ubicacion;
    private String estadoFisico;
    private String observaciones;
    private boolean activo;

    // Constructor vacío
    public Equipo() {
        this.activo = true;
        this.estadoFisico = "OPERATIVO";
    }

    // Constructor completo
    public Equipo(int idEquipo, String codigoInventario,
                  String tipo, String marca, String modelo,
                  String numeroSerie, String ubicacion,
                  String estadoFisico, String observaciones,
                  boolean activo) {

        this.idEquipo = idEquipo;
        this.codigoInventario = codigoInventario;
        this.tipo = tipo;
        this.marca = marca;
        this.modelo = modelo;
        this.numeroSerie = numeroSerie;
        this.ubicacion = ubicacion;
        this.estadoFisico = estadoFisico;
        this.observaciones = observaciones;
        this.activo = activo;
    }

    // Getters y setters

    public int getIdEquipo() {
        return idEquipo;
    }

    public void setIdEquipo(int idEquipo) {
        this.idEquipo = idEquipo;
    }

    public String getCodigoInventario() {
        return codigoInventario;
    }

    public void setCodigoInventario(String codigoInventario) {
        this.codigoInventario = codigoInventario;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public void setNumeroSerie(String numeroSerie) {
        this.numeroSerie = numeroSerie;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getEstadoFisico() {
        return estadoFisico;
    }

    public void setEstadoFisico(String estadoFisico) {
        this.estadoFisico = estadoFisico;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    // Representación del equipo
    @Override
    public String toString() {
        return codigoInventario + " - " + marca + " " + modelo;
    }
}
