package com.reflextestapp.reflextestapp;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;

public class TestController {
    @FXML private Button backToMenu;
    @FXML private Label titleLabel;

    private MenuController.TestsList type;

    public void start(MenuController.TestsList type){
        this.type = type;
        titleLabel.setText(type.toString());
    }

    public void backToMenu() {
        try{
            Parent menuView = FXMLLoader.load(
                    TestController.class.getResource("menu-view.fxml")
            );
            backToMenu.getScene().setRoot(menuView);
        } catch (IOException exception){
            exception.printStackTrace();
        }

    }
}
