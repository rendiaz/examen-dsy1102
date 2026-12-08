package cl.duoc.bicilog.Excepciones;
//excepcion propia para cuando se rompe una regla de negocio
//codigo duplicado o limite de r3 pasado extiende Runtime
// para no tener que poner throws en todos lados y asi el controlador
//la atrapa por separado :3
//no lo enseño el profe pero lo vi en el youtube

public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
