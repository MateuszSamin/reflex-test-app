package com.reflextestapp.reflextestapp;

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

    private MenuController.TestsList type;

    public void start(MenuController.TestsList type, String description) {
        this.type = type;
        titleLabel.setText(type.toString());
        this.description.setText(description
                + "\n\nNajpierw przejdziesz sesję szkoleniową, a potem rozpocznie się test właściwy."
                + "\nNaciśnij „Rozpocznij test”, gdy będziesz gotowy.");
    }

    public void backToMenu() {
        try {
            Parent menuView = FXMLLoader.load(
                    Objects.requireNonNull(TestController.class.getResource("menu-view.fxml"))
            );
            backToMenu.getScene().setRoot(menuView);
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    public void runTest() {
        String fxmlFile = switch (type) {
            case SIMPLE_VISUAL -> "simple-visual-test-view.fxml";
            case SIMPLE_AUDIO -> "simple-audio-test-view.fxml";
            case CHOICE_VISUAL -> "choice-visual-test-view.fxml";
            case CHOICE_AUDIO -> "choice-audio-test-view.fxml";
            default -> null;
        };
        if (fxmlFile == null) {
            description.setText("Ten test nie jest jeszcze gotowy.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    Objects.requireNonNull(TestController.class.getResource(fxmlFile))
            );
            Parent testView = loader.load();
            TestScreen screen = loader.getController();
            runTest.getScene().setRoot(testView);
            screen.start();
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}