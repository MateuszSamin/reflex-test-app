package com.reflextestapp.reflextestapp;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;
import java.util.Objects;

public class TestController {
    @FXML private Button backToMenu;
    @FXML private Button runTest;
    @FXML private Label titleLabel;
    @FXML private Label description;

    public void start(MenuController.TestsList type, String description){
        titleLabel.setText(type.toString());
        this.description.setText(description + " Najpierw przjedziesz sesje testową zanim rozpocznie się prawdziwa gra. Naciśnij start jak będziesz gotowy");
    }

    public void backToMenu() {
        try{
            Parent menuView = FXMLLoader.load(
                    Objects.requireNonNull(TestController.class.getResource("menu-view.fxml"))
            );
            backToMenu.getScene().setRoot(menuView);
        } catch (IOException exception){
            exception.printStackTrace();
        }
    }

    public void runTest() {
        try{
            Parent runTestView = FXMLLoader.load(
                    Objects.requireNonNull(TestController.class.getResource("run-test-view.fxml"))
            );
            runTest.getScene().setRoot(runTestView);
        } catch (IOException exception){
            exception.printStackTrace();
        }
    }
}
