module cl.duoc.bicilog {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.bicilog.controller to javafx.fxml;
    opens cl.duoc.bicilog to javafx.fxml;
    exports cl.duoc.bicilog;
}