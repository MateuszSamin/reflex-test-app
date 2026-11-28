package com.reflextestapp.reflextestapp;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class SimpleVisualTestController implements TestScreen {
    private static final int TRAINING_TRIALS = 3;
    private static final int TEST_TRIALS = 10;
    private static final Color LAMP_OFF = Color.web("#555555");
    private static final Color LAMP_ON = Color.LIMEGREEN;

    private enum Phase { MESSAGE, WAITING, LAMP_ON, FEEDBACK }

    @FXML private Label infoLabel;
    @FXML private Circle lamp;
    @FXML private Button actionButton;

    private final Random random = new Random();
    private final List<Double> reactionTimes = new ArrayList<>();
    private PauseTransition timer;

    private Phase phase = Phase.MESSAGE;
    private boolean training;
    private int trialNumber;
    private int errors;
    private long lampOnTime;

    @Override
    public void start() {
        lamp.getScene().setOnKeyPressed(this::onKeyPressed);
        startBlock(true);
    }

    private void startBlock(boolean training) {
        this.training = training;
        trialNumber = 0;
        errors = 0;
        reactionTimes.clear();
        actionButton.setVisible(false);
        nextTrial();
    }

    private void nextTrial() {
        int blockSize = training ? TRAINING_TRIALS : TEST_TRIALS;
        if (trialNumber == blockSize) {
            finishBlock();
            return;
        }
        trialNumber++;
        phase = Phase.WAITING;

        /*individual logic*/
        lamp.setFill(LAMP_OFF);
        infoLabel.setText((training ? "Szkolenie" : "Test") + " – próba " + trialNumber + "/" + blockSize
                + "\nCzekaj na zielone światło…");

        int delay = 1500 + random.nextInt(2500);
        after(delay, this::turnLampOn);
    }

    private void turnLampOn() {
        lamp.setFill(LAMP_ON);
        lampOnTime = System.nanoTime();
        phase = Phase.LAMP_ON;
        after(1500, () -> {
            errors++;
            endTrial("Za późno – brak reakcji");
        });
    }

    private void onKeyPressed(KeyEvent event) {
        long now = System.nanoTime();
        if (event.getCode() != KeyCode.SPACE) {
            return;
        }

        if (phase == Phase.WAITING) {
            errors++;
            endTrial("Za wcześnie!");
        } else if (phase == Phase.LAMP_ON) {
            double ms = (now - lampOnTime) / 1_000_000.0;
            reactionTimes.add(ms);
            endTrial(String.format("%.0f ms", ms));
        }
    }

    private void endTrial(String message) {
        phase = Phase.FEEDBACK;
        lamp.setFill(LAMP_OFF);
        infoLabel.setText(message);
        after(800, this::nextTrial);
    }

    private void finishBlock() {
        if (training) {
            showMessage("Szkolenie zakończone.\nTeraz test właściwy: " + TEST_TRIALS + " prób.",
                    "Rozpocznij test właściwy", () -> startBlock(false));
            return;
        }

        double sum = 0;
        for (double time : reactionTimes) {
            sum += time;
        }
        String summary = reactionTimes.isEmpty()
                ? "Brak poprawnych reakcji."
                : String.format("Średni czas reakcji: %.0f ms", sum / reactionTimes.size());
        showMessage("Koniec testu.\n" + summary + "\nBłędy: " + errors + " z " + TEST_TRIALS,
                "Wróć do menu", this::backToMenu);
    }

    private void after(int ms, Runnable action) {
        if (timer != null) {
            timer.stop();
        }
        timer = new PauseTransition(Duration.millis(ms));
        timer.setOnFinished(_ -> action.run());
        timer.play();
    }

    private void showMessage(String text, String buttonText, Runnable action) {
        phase = Phase.MESSAGE;
        lamp.setFill(LAMP_OFF);
        infoLabel.setText(text);
        actionButton.setText(buttonText);
        actionButton.setOnAction(_ -> action.run());
        actionButton.setVisible(true);
    }

    @FXML
    private void backToMenu() {
        if (timer != null) {
            timer.stop();
        }
        Scene scene = lamp.getScene();
        scene.setOnKeyPressed(null);
        try {
            scene.setRoot(FXMLLoader.load(
                    Objects.requireNonNull(SimpleVisualTestController.class.getResource("menu-view.fxml"))
            ));
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}