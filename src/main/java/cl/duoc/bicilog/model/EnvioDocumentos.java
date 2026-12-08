package cl.duoc.bicilog.model;

public class EnvioDocumentos extends OrdenEnvio{
    private int kilometros; //entre 1 y 500
    private String prioridad; //sea normal o urgente

    public EnvioDocumentos(String codigo, String descripcion, int cantidadEnvios, Remitente remitente, int kilometros, String prioridad) {
        super(codigo, descripcion, cantidadEnvios, remitente);

        if(kilometros < 1 || kilometros > 500){
            throw new IllegalArgumentException("Los kilometros deben estar entre 1 y 500");

        }
        if (prioridad == null || (!prioridad.equalsIgnoreCase("normal") && !prioridad.equalsIgnoreCase("urgente"))){
            throw new IllegalArgumentException("la prioridad debe ser 'normal o 'urgente'" );
        }
        this.kilometros=kilometros;
        this.prioridad=prioridad;
    }

    @Override
    public double calcularValor() {
        double tarifa = prioridad.equalsIgnoreCase("urgente") ? 150.0 : 50;
        return getCantidadEnvios() * kilometros * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Envio de Documentos ["+ getCodigo() + "] - " +getCantidadEnvios() + " envios a " + kilometros + " km, prioridad " + prioridad + ". Remitente: " +getRemitente().getNombre();
    }

    public int getKilometros() {
        return kilometros;
    }

    public void setKilometros(int kilometros) {
        this.kilometros = kilometros;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }
}
