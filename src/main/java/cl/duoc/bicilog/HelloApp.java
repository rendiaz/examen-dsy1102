package cl.duoc.bicilog;

//el controlador de la ventana principal, los dao de mysql y el repository
import cl.duoc.bicilog.controller.MainController;
import cl.duoc.bicilog.dao.impl.OrdenEnvioDAOImplement;
import cl.duoc.bicilog.dao.impl.RemitenteDAOImplement;
import cl.duoc.bicilog.repository.OrdenEnvioRepository;
//Application: la clase base de toda app javafx
import javafx.application.Application;
//FXMLLoader: carga el fxml
import javafx.fxml.FXMLLoader;
//Scene: la escena que se pone en la ventana
import javafx.scene.Scene;
//Stage: la ventana principal
import javafx.stage.Stage;

//clase de inicio: carga la vista principal (EA2)
public class HelloApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        //el "/" del inicio significa que la ruta parte desde la carpeta resources
        FXMLLoader loader = new FXMLLoader(HelloApp.class.getResource("/cl/duoc/bicilog/main-view.fxml"));
        Scene scene = new Scene(loader.load());

        //esta es la unica clase que conoce los dao de mysql: arma el repository con ellos
        //y se lo pasa al controlador (asi el controlador no sabe nada de mysql)
        OrdenEnvioRepository repository = new OrdenEnvioRepository(new OrdenEnvioDAOImplement(), new RemitenteDAOImplement());
        MainController controller = loader.getController();
        controller.setRepository(repository);

        //RF7: la hoja de estilos se agrega a la escena
        scene.getStylesheets().add(HelloApp.class.getResource("/cl/duoc/bicilog/estilos.css").toExternalForm());
        stage.setTitle("BiciLog");
        stage.setScene(scene);
        stage.show();
    }
}