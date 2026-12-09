package cl.duoc.bicilog.controller;

//todas las clases de dao (PersistenciaException), model (OrdenEnvio, EnvioDocumentos) y repository
import cl.duoc.bicilog.dao.*;
import cl.duoc.bicilog.model.*;
import cl.duoc.bicilog.repository.*;
//FXML, FXMLLoader: unen el fxml con el controller y arman la ventana
import javafx.fxml.*;
//Parent y Scene: lo que se muestra dentro de una ventana
import javafx.scene.*;
//TextField, TableView, Label, Alert, etc
import javafx.scene.control.*;
//FXCollections: para convertir una lista normal en la lista de la tabla
import javafx.collections.*;
//Stage y Modality: la ventana y el modo en que bloquea la de atras
import javafx.stage.*;

//controlador de la ventana principal: maneja los eventos, nunca escribe sql
public class MainController {
    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<OrdenEnvio> tabla;
    @FXML
    private TableColumn<OrdenEnvio, String> colCodigo, colTipo,colDescripcion, colRemitente, colEstado, colValor;
    @FXML
    private Label lblEstado;
    @FXML private TableColumn<OrdenEnvio, String> colCantidad;

    //el controller solo habla con el repository, HelloApp se lo pasa
    private OrdenEnvioRepository repository;

    //javafx llama a este metodo solo cuando termina de cargar el fxml
    @FXML
    public void initialize() {
        //cada columna dice que dato de la solicitud muestra
        colCodigo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue() instanceof EnvioDocumentos ? "Documentos" : "Paquete"));
        colDescripcion.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getDescripcion()));
        colRemitente.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getRemitente().getNombre()));
        colEstado.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getEstado()));
        colValor.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty("$" + (int) d.getValue().calcularValor()));
        colCantidad.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getCantidadEnvios())));
        //cada vez que se escribe en el buscador se actualiza la tabla
        txtBuscar.textProperty().addListener((obs, ant, act) -> mostrarTabla());
    }

    //HelloApp llama a este metodo para pasarle el repository
    public void setRepository(OrdenEnvioRepository repository) {

        this.repository = repository;

        try {
            repository.cargar();
            lblEstado.setText("Listo");
        } catch (Exception e) {
            error(e);
        }
        mostrarTabla();
    }

    //pone en la tabla la lista del repository, filtrada por lo que hay en el buscador
    private void mostrarTabla() {
        try {
        tabla.setItems(FXCollections.observableArrayList(repository.buscar(txtBuscar.getText())));
        } catch (Exception e) {
            error(e);
        }
        }

    //boton Nueva: abre el formulario vacio
    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    //boton Editar: abre el formulario con la solicitud elegida
    @FXML
    private void onEditar() {
        try {
            OrdenEnvio v = tabla.getSelectionModel().getSelectedItem();
            if (v == null) throw new IllegalArgumentException("Seleccione una solicitud");
            abrirFormulario(v);
        } catch (Exception e) {
            error(e);
        }
    }

    //boton Eliminar: pregunta y si dicen que si, la borra
    @FXML
    private void onEliminar() {
        try {
            OrdenEnvio v = tabla.getSelectionModel().getSelectedItem();
            if (v == null) throw new IllegalArgumentException("Seleccione una solicitud");
            Alert pregunta = new Alert(Alert.AlertType.CONFIRMATION, "Eliminar la solicitud " + v.getCodigo() + "?");
            if (pregunta.showAndWait().get() == ButtonType.OK) {
                repository.eliminarOrden(v.getCodigo());
                mostrarTabla();
                lblEstado.setText("Solicitud eliminada");
            }
        } catch (Exception e) {
            error(e);
        }
    }

    //abre el formulario en otra ventana, si orden es null es para crear y si no es para editar
    private void abrirFormulario(OrdenEnvio orden) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/bicilog/form-view.fxml"));
            Parent raiz = loader.load();

            //el loader crea el formulario, le saco su controlador y le paso el repository y la solicitud
            FormController form = loader.getController();
            form.configurar(repository, orden);

            Stage ventana = new Stage();
            ventana.setTitle("Solicitud de envio");
            //modal: no se puede tocar la ventana de atras hasta cerrar esta
            ventana.initModality(Modality.APPLICATION_MODAL);
            Scene escenaFormulario = new Scene(raiz); // <-- Cambien esto

            escenaFormulario.getStylesheets().add(getClass().getResource("/cl/duoc/bicilog/estilos.css").toExternalForm());
            ventana.setScene(escenaFormulario);
            //espera a que se cierre el formulario y despues sigue
            ventana.showAndWait();

            //al cerrar el formulario se actualiza la tabla por si hubo cambios
            mostrarTabla();
        } catch (Exception e) {
            error(e);
        }
    }

    //muestra el error abajo y en una ventanita
    private void error(Exception e) {
        e.printStackTrace();
        lblEstado.setText("Error: " + e.getMessage());
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }
}