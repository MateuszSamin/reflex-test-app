package com.reflextestapp.reflextestapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("menu-view.fxml")
        );
        Scene scene = new Scene(loader.load(), 1020, 740);
        scene.getStylesheets().add(
                Objects.requireNonNull(HelloApplication.class.getResource("style.css")).toExternalForm()
        );
        stage.setTitle("DriverReflex");
        stage.setScene(scene);
        stage.show();
    }
}
