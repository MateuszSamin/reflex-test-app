package com.reflextestapp.reflextestapp;

import javafx.fxml.FXML;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class SimpleVisualTestController extends ReactionTestController {
    private static final Color LAMP_OFF = Color.web("#555555");
    private static final Color LAMP_ON = Color.LIMEGREEN;

    @FXML private Circle lamp;

    @Override protected void prepareTrial() { lamp.setFill(LAMP_OFF); }
    @Override protected void showStimulus() { lamp.setFill(LAMP_ON); }
    @Override protected void hideStimulus() { lamp.setFill(LAMP_OFF); }
    @Override protected String waitText()   { return "Czekaj na zielone światło…"; }
}