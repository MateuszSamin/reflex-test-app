package com.reflextestapp.reflextestapp;

import javafx.fxml.FXML;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.Random;

public class ChoiceVisualTestController extends ReactionTestController {
    private static final Color LAMP_OFF = Color.web("#555555");
    private static final Color LAMP_ON = Color.LIMEGREEN;

    @FXML
    private Circle leftLamp;
    @FXML private Circle rightLamp;
    @FXML private HBox lampBox;

    private final Random random = new Random();
    private boolean leftSide;

    @Override
    protected void prepareTrial() {
        leftLamp.setFill(LAMP_OFF);
        rightLamp.setFill(LAMP_OFF);
        leftSide = random.nextBoolean();
    }

    @Override
    protected void showStimulusArea(boolean show) {
        lampBox.setVisible(show);
        lampBox.setManaged(show);
    }

    @Override
    protected void showStimulus() {
        (leftSide ? leftLamp : rightLamp).setFill(LAMP_ON);
    }

    @Override
    protected void hideStimulus() {
        leftLamp.setFill(LAMP_OFF);
        rightLamp.setFill(LAMP_OFF);
    }

    @Override
    protected String waitText() {
        return "Lewa lampka -> A, prawa lampka -> L";
    }

    @Override protected MenuController.TestsList testType() { return MenuController.TestsList.CHOICE_VISUAL; }

    @Override
    protected boolean isReactionKey(KeyCode code) {
        return code == KeyCode.A || code == KeyCode.L;
    }

    @Override
    protected KeyCode correctKey() {
        return leftSide ? KeyCode.A : KeyCode.L;
    }
}