package cl.duoc.bicilog.Excepciones;

//excepcion para los errores de la base de datos apagado,malo o alguna fila que no existe)
//en el codigo base el de cursos_capacitacion del profe el dao se tragaba los errores con un println aca no pa que quede mejor
//los lanzamos para que el controlador no muestre un exito falso (lo pide el checklist en la seccion del word)
//lista de comprobacion antes de entregar :3
public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}