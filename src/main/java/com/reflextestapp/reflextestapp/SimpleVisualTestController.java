package com.reflextestapp.reflextestapp;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;

import java.io.IOException;

public class SimpleVisualTestController {
    @FXML private Button backToMenu;

    public void backToMenu() {
        try{
            Parent menuView = FXMLLoader.load(
                    SimpleVisualTestController.class.getResource("menu-view.fxml")
            );
            backToMenu.getScene().setRoot(menuView);
        } catch (IOException exception){
            exception.printStackTrace();
        }

    }
}
