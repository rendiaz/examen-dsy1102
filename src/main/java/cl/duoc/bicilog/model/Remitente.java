package cl.duoc.bicilog.model;
//atributos propios de remitente ya que solicita datos
public class Remitente {
    private String codigo;
    private String nombre;
    private String correo;
    public Remitente(String codigo, String nombre, String correo) {

        //los if que vienen a continuacion son las restricciones de el formato de cada una de estas variables.
        //en este caso el if revisa que el campo no esté vacio y revisa que el formato de codigo (ENT-000?)coincida con lo que dice la rubrica usando regex
        // esta como place holder despues se pondrá bien
        //1 valida formato codigo
        if (codigo == null || !codigo.matches("^ENT-\\d{4}$")){
            throw new IllegalArgumentException("El código del remitente está vacio o no coincide con el formato correcto");

        }
        //2 valida nombre pulcro
        //acá se validan nombres que no esté vacio
        //no estaba en la rubrica pero hice que cuando se ingresen nombres solo pueda contener letras y espacios

        if (nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("el nombre del remitente no puede estar vacio");
        }
        if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")){
            throw new IllegalArgumentException("el nombre solo puede contener letras y espacios");
        }
        //3 valida formato correo
        //que no esté vacio y que arroje error a quien no tenga el formato XXXX@Xmail.XX
        if (correo == null || !correo.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")){
            throw new IllegalArgumentException("El correo no tiene un formato valido");

        }

        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;


    }

    public String getCodigo() {
        return codigo;
    }


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }


    @Override
    //esto hace que cuando se guarda el objeto o la variable en la memoria cuando la solicites no te salga así "juan perez @as234234" sino que salga "juan perez"
    //que recuerde no lo enseñaron pero es buena practica y re util :p
    public String toString(){
        return nombre;

    }
}
