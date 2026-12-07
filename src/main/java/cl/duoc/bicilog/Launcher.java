package cl.duoc.bicilog;

import javafx.application.Application;

//este launcher sirve para poder ejecutar el proyecto sin problemas con los modulos de javafx
//se ejecuta este y el se encarga de lanzar HelloApp
public class Launcher {
    public static void main(String[] args) {
        Application.launch(HelloApp.class, args);
    }
}