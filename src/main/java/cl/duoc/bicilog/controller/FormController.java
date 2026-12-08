package cl.duoc.bicilog.controller;

//dao (PersistenciaException), model (envios, Remitente, ReglaNegocioException) y repository
import cl.duoc.bicilog.dao.*;
import cl.duoc.bicilog.model.*;
import cl.duoc.bicilog.repository.*;
//FXML: conecta las variables y metodos con el fxml
import javafx.fxml.*;
//Alert, CheckBox, ComboBox, Label, TextField
import javafx.scene.control.*;
//Stage: la ventana, la necesitamos para poder cerrarla
import javafx.stage.*;

//controlador del formulario (form-view.fxml)
//sirve para registrar (RF1) y editar (RF4) una solicitud
public class FormController {
    //los textos de la lista de tipo, en constantes para no equivocarse al escribirlos
    private static final String DOCUMENTOS = "EnvioDocumentos";
    private static final String PAQUETE = "EnvioPaquete";

    //cada @FXML se conecta con el fx:id que tiene el mismo nombre en form-view.fxml
    @FXML
    private Label lblTitulo, lblInfoRemitente;
    @FXML
    private TextField txtCodigo, txtDescripcion, txtCantidad, txtKilometros;
    @FXML
    private ComboBox<String> cmbTipo, cmbPrioridad, cmbTamanio, cmbProteccion;
    @FXML
    private CheckBox chkNuevoRemitente;
    @FXML
    private ComboBox<Remitente> cmbRemitente;
    @FXML
    private TextField txtRemCodigo, txtRemNombre, txtRemCorreo;

    private OrdenEnvioRepository repository;
    //false = estoy registrando, true = estoy editando
    private boolean esEdicion = false;
    //al editar se guarda el estado que ya tenia la solicitud, porque el formulario no lo cambia
    private String estadoActual = "Pendiente";

    //initialize se ejecuta solo al cargar el fxml, aca se llenan las listas desplegables
    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll(DOCUMENTOS, PAQUETE);
        cmbPrioridad.getItems().addAll("normal", "urgente");
        cmbTamanio.getItems().addAll("pequeno", "mediano");
        cmbProteccion.getItems().addAll("simple", "reforzada");

        //se deja seleccionada la primera opcion de cada lista
        cmbTipo.getSelectionModel().selectFirst();
        cmbPrioridad.getSelectionModel().selectFirst();
        cmbTamanio.getSelectionModel().selectFirst();
        cmbProteccion.getSelectionModel().selectFirst();

        //RF6: cada vez que cambia el tipo se habilitan solo los campos de ese tipo
        cmbTipo.valueProperty().addListener((obs, ant, act) -> actualizarCamposPorTipo());
        actualizarCamposPorTipo();

        //si marco "remitente nuevo" se apaga la lista y se prenden los campos para escribirlo
        chkNuevoRemitente.selectedProperty().addListener((obs, ant, act) -> actualizarModoRemitente());
        actualizarModoRemitente();

        //al elegir un remitente se muestra cuantas solicitudes tiene (usa la sobrecarga buscar(Remitente))

        cmbRemitente.valueProperty().addListener((obs, ant, act) -> mostrarInfoRemitente(act));

        //prueba formateador de codigo
        txtCodigo.setTextFormatter(new javafx.scene.control.TextFormatter<>(change ->{
            if(!change.getControlNewText().startsWith("ENV-")){
                return null;
            }

            if (change.getText().matches("[a-zA-Z0-9-]*")) {
                change.setText(change.getText().toUpperCase());
                return change;
            }
            return null;
        }));
        txtRemCodigo.setTextFormatter(new javafx.scene.control.TextFormatter<>(change ->{
            if (change.isDeleted() && !change.getControlNewText().startsWith("ENT-")){
                return null;//AAAAAAAAAAAAAAA
            }
            if (change.getText().matches("[a-zA-Z0-9-]*")){
                change.setText(change.getText().toUpperCase());
                return change;
            }
            return null;
        }));

        txtKilometros.setTextFormatter(new javafx.scene.control.TextFormatter<>(change ->{
            if (change.getText().matches("\\d*")) {
                return change;
            }
            return null;
        }));
        txtCantidad.setTextFormatter(new javafx.scene.control.TextFormatter<>(change ->{
            if (change.getText().matches("\\d*")) {
                return change;
            }
            return null;
        }));



    }

    //MainController llama a este metodo para pasarnos el repository y, si es edicion, la solicitud
    public void configurar(OrdenEnvioRepository repository, OrdenEnvio orden) {
        this.repository = repository;
        try {
            cmbRemitente.getItems().setAll(repository.listarRemitentes());
            if (orden != null) {
                esEdicion = true;
                precargar(orden);
            } else {
                txtCodigo.setText("ENV-");
                txtCodigo.positionCaret(txtCodigo.getText().length());
            }
        } catch (Exception e) {
            error(e);
        }
    }

    //RF6: solo se habilitan los campos propios del tipo elegido
    private void actualizarCamposPorTipo() {
        boolean documentos = DOCUMENTOS.equals(cmbTipo.getValue());
        boolean paquete = PAQUETE.equals(cmbTipo.getValue());
        //setDisable(true) apaga el campo, por eso se manda lo contrario de "es de este tipo"
        txtKilometros.setDisable(!documentos);
        cmbPrioridad.setDisable(!documentos);
        cmbTamanio.setDisable(!paquete);
        cmbProteccion.setDisable(!paquete);
    }

    //si marco "remitente nuevo" se apaga la lista y se prenden los 3 campos para escribirlo
    private void actualizarModoRemitente() {
        boolean nuevo = chkNuevoRemitente.isSelected();
        cmbRemitente.setDisable(nuevo);
        txtRemCodigo.setDisable(!nuevo);
        txtRemNombre.setDisable(!nuevo);
        txtRemCorreo.setDisable(!nuevo);

        if (nuevo && (txtRemCodigo.getText() == null || txtRemCodigo.getText().isEmpty())){
            txtRemCodigo.setText("ENT-");
            txtRemCodigo.positionCaret(txtRemCodigo.getText().length());
        }
    }

    //muestra cuantas solicitudes tiene el remitente elegido
    private void mostrarInfoRemitente(Remitente remitente) {
        if (remitente == null || repository == null) {
            lblInfoRemitente.setText("");
        } else {
            lblInfoRemitente.setText("Solicitudes registradas: " + repository.buscar(remitente).size());
        }
    }

    //RF4: rellena el formulario con los datos de la solicitud seleccionada
    private void precargar(OrdenEnvio orden) {
        lblTitulo.setText("Editar solicitud");
        txtCodigo.setText(orden.getCodigo());
        //el codigo no se puede cambiar
        txtCodigo.setDisable(true);
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadEnvios()));
        //se recuerda el estado para no perderlo al guardar
        estadoActual = orden.getEstado();

        //se pregunta que tipo de objeto es para cargar sus campos propios
        if (orden instanceof EnvioDocumentos) {
            //se convierte al tipo hijo para poder usar sus getters
            EnvioDocumentos documentos = (EnvioDocumentos) orden;
            cmbTipo.setValue(DOCUMENTOS);
            txtKilometros.setText(String.valueOf(documentos.getKilometros()));
            cmbPrioridad.setValue(documentos.getPrioridad().toLowerCase());
        } else if (orden instanceof EnvioPaquete) {
            EnvioPaquete paquete = (EnvioPaquete) orden;
            cmbTipo.setValue(PAQUETE);
            cmbTamanio.setValue(paquete.getTamanio().toLowerCase());
            cmbProteccion.setValue(paquete.getProteccion().toLowerCase());
        }

        //al editar se elige entre remitentes que ya existen
        chkNuevoRemitente.setDisable(true);
        for (Remitente r : cmbRemitente.getItems()) {
            //se compara por codigo porque el objeto de la lista no es el mismo que el de la solicitud
            if (r.getCodigo().equals(orden.getRemitente().getCodigo())) {
                cmbRemitente.setValue(r);
            }
        }
    }

    //boton Guardar: registra o actualiza segun el modo
    @FXML
    private void onGuardar() {
        try {
            boolean remitenteNuevo = chkNuevoRemitente.isSelected();
            //los constructores del modelo validan los datos y lanzan error con un mensaje si algo esta mal
            Remitente remitente = leerRemitente();
            OrdenEnvio orden = leerOrden(remitente);

            if (esEdicion) {
                repository.actualizarOrden(orden);
            } else {
                repository.registrarOrden(orden, remitenteNuevo);
            }
            //solo se cierra si todo salio bien, si algo falla salta al catch y la ventana sigue abierta
            cerrar();
        } catch (Exception e) {
            error(e);
        }
    }

    //boton Cancelar: cierra sin tocar nada, porque nunca se llama al repository
    @FXML
    private void onCancelar() {
        cerrar();
    }

    //desde cualquier componente se llega a su ventana (Stage) y se cierra
    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    //arma el remitente: uno nuevo escrito a mano o el elegido de la lista
    private Remitente leerRemitente() {
        if (chkNuevoRemitente.isSelected()) {
            //el constructor de Remitente valida codigo, correo y nombre
            return new Remitente(txtRemCodigo.getText().trim(), txtRemNombre.getText().trim(), txtRemCorreo.getText().trim());
        }
        Remitente elegido = cmbRemitente.getValue();
        if (elegido == null) throw new IllegalArgumentException("Seleccione un remitente o registre uno nuevo");
        return elegido;
    }

    //arma la solicitud con lo que hay en el formulario
    private OrdenEnvio leerOrden(Remitente remitente) {
        String codigo = txtCodigo.getText().trim();
        String descripcion = txtDescripcion.getText();
        int cantidad = leerEntero(txtCantidad, "La cantidad de envios");

        //se declara con la clase padre porque puede terminar siendo cualquiera de las dos hijas
        OrdenEnvio orden;
        //RF6: solo se leen los campos del tipo elegido
        if (DOCUMENTOS.equals(cmbTipo.getValue())) {
            int kilometros = leerEntero(txtKilometros, "Los kilometros");
            orden = new EnvioDocumentos(codigo, descripcion, cantidad, remitente, kilometros, cmbPrioridad.getValue());
        } else {
            orden = new EnvioPaquete(codigo, descripcion, cantidad, remitente, cmbTamanio.getValue(), cmbProteccion.getValue());
        }
        //el estado no se edita en el formulario: una solicitud nueva parte en Pendiente y al editar se mantiene
        orden.setEstado(estadoActual);
        return orden;
    }

    //pasa el texto a numero entero, con mensajes claros si esta vacio o no es un numero
    private int leerEntero(TextField campo, String nombre) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) throw new IllegalArgumentException(nombre + " es obligatorio");
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un numero entero");
        }
    }

    //muestra el error en una ventanita
    private void error(Exception e) {
        e.printStackTrace();
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }
}
