package cl.duoc.bicilog.model;
//orden envio es abstracta porque obtiene lo comun y comparte
//con las clases hijas los atributos y estas deben definir como
//calcular su valor
public abstract class OrdenEnvio {
    private String codigo;
    private String descripcion;
    private int cantidadEnvios;
    private String estado;
    //referencia a remitente se refiere a clase
    private Remitente remitente;

    public OrdenEnvio(String codigo, String descripcion, int cantidadEnvios, String estado, Remitente remitente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadEnvios = cantidadEnvios;
        this.estado = estado;
        this.remitente = remitente;
    }
    //abstract double lo pide directamente el caso asignado,
    //calcular valores polimorficamente
    //declara que todas las clases deben calcular su valor
    //y cada sub clase lo re define con su propia formula :)
    public abstract double calcularValor ();

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidadEnvios() {
        return cantidadEnvios;
    }

    public void setCantidadEnvios(int cantidadEnvios) {
        this.cantidadEnvios = cantidadEnvios;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Remitente getRemitente() {
        return remitente;
    }

    public void setRemitente(Remitente remitente) {
        this.remitente = remitente;
    }
}
