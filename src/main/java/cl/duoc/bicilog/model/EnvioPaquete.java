package cl.duoc.bicilog.model;

public class EnvioPaquete extends OrdenEnvio{
    private String tamanio; //S o M
    private String proteccion;// simple, reforzado

    public EnvioPaquete(String codigo, String descripcion, int cantidadEnvios, Remitente remitente, String tamanio, String proteccion) {
        super(codigo, descripcion, cantidadEnvios, remitente);
        if (tamanio == null || (!tamanio.equalsIgnoreCase("pequeno") && !tamanio.equalsIgnoreCase("mediano"))){
            throw new IllegalArgumentException("El tamaño ingresado no es valido");
        }
        if (proteccion == null || (!proteccion.equalsIgnoreCase("simple") && !proteccion.equalsIgnoreCase("reforzada"))){
            throw new IllegalArgumentException("valor ingresado no es valido");
        }
        this.tamanio = tamanio;
        this.proteccion = proteccion;
    }

    @Override
    public double calcularValor() {
        double tarifaTamanio = tamanio.equalsIgnoreCase("mediano") ? 3500.0 : 2000.0;
        double recargoProteccion = proteccion.equalsIgnoreCase("reforzada") ? 500.0 : 0.0;
        return getCantidadEnvios() * (tarifaTamanio + recargoProteccion);
    }

    @Override
    public String obtenerResumen() {
        return "Envio de Parquete ["+ getCodigo() + "] - " +getCantidadEnvios() + " envios, tamaño  " + tamanio + ", protección" + proteccion + ". Remitente: " +getRemitente().getNombre();
    }

    public String getTamanio() {
        return tamanio;
    }

    public void setTamanio(String tamanio) {
        this.tamanio = tamanio;
    }

    public String getProteccion() {
        return proteccion;
    }

    public void setProteccion(String proteccion) {
        this.proteccion = proteccion;
    }
}
