module cl.duoc.bicilog {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.bicilog to javafx.fxml;
    exports cl.duoc.bicilog;
}