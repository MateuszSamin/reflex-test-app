package com.reflextestapp.reflextestapp;

import javafx.fxml.FXML;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class SimpleVisualTestController extends ReactionTestController {
    private static final Color LAMP_OFF = Color.web("#555555");
    private static final Color LAMP_ON = Color.LIMEGREEN;

    @FXML private Circle lamp;
    @FXML private HBox lampBox;

    @Override
    protected void showStimulusArea(boolean show) {
        lampBox.setVisible(show);
        lampBox.setManaged(show);
    }
    @Override protected void prepareTrial() { lamp.setFill(LAMP_OFF); }
    @Override protected void showStimulus() { lamp.setFill(LAMP_ON); }
    @Override protected void hideStimulus() { lamp.setFill(LAMP_OFF); }
    @Override protected String waitText()   { return "Czekaj na zielone światło…"; }
    @Override protected MenuController.TestsList testType() { return MenuController.TestsList.SIMPLE_VISUAL; }
}