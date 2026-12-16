package org.example;

import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader Loader = new FXMLLoader(App.class.getResource("/org/example/main-view.fxml"));
        Scene scene = new Scene(Loader.load(),950,600);
        stage.setTitle("CineVenta- Gestor de peliculas");
        stage.setScene(scene);
        stage.show();
    }
}
