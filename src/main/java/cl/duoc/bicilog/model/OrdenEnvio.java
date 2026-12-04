package cl.duoc.bicilog.model;
//orden envio es abstracta porque obtiene lo comun y comparte
//con las clases hijas los atributos y estas deben definir como
//calcular su valor
public abstract class OrdenEnvio implements Resumible {
    private String codigo;
    private String descripcion;
    private int cantidadEnvios;
    private String estado;
    //referencia a remitente se refiere a clase
    private Remitente remitente;

    public OrdenEnvio(String codigo, String descripcion, int cantidadEnvios, Remitente remitente) {
        if (codigo == null || !codigo.matches("^ENV-\\d{4}$")){
            throw new IllegalArgumentException("El código de envío está vacio o no coincide con el formato correcto");

        }
        if (descripcion == null || descripcion.trim().isEmpty()){
            throw new IllegalArgumentException("La descripcion no puede estar vacia");
        }
        if (cantidadEnvios < 1 || cantidadEnvios >100){
            throw new IllegalArgumentException("la cantidad de envios debe estar entre 1 y 100");
        }
        if (remitente == null){
            throw new IllegalArgumentException("El remitente es obligatorio");
        }

        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadEnvios = cantidadEnvios;
        this.remitente = remitente;
        this.estado = "Pendiente";//se agrega el estado pendiente
    }
    //abstract double lo pide directamente el caso asignado,
    //calcular valores polimorficamente
    public abstract double calcularValor ();
    //declara que todas las clases deben calcular su valor
    //y cada sub clase lo re define con su propia formula :)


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
