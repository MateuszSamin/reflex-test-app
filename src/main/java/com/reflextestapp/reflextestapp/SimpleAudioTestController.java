package com.reflextestapp.reflextestapp;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.Duration;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class SimpleAudioTestController implements TestScreen {
    private static final int TRAINING_TRIALS = 3;
    private static final int TEST_TRIALS = 10;

    private enum Phase { MESSAGE, WAITING, AUDIO_ON, FEEDBACK}

    @FXML private Label infoLabel;
    @FXML private Button actionButton;

    private final Random random = new Random();
    private final List<Double> reactionTimes = new ArrayList<>();
    private PauseTransition timer;

    private Phase phase = Phase.MESSAGE;
    private boolean training;
    private int trialNumber;
    private int errors;
    private long audioOnTime;
    private Clip clip;

    public void loadClip(){
        try {
            AudioInputStream stream = AudioSystem.getAudioInputStream(
                    Objects.requireNonNull(getClass().getResource("audio/beep.wav"))
            );
            clip = AudioSystem.getClip();
            clip.open(stream);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void start() {
        loadClip();
        infoLabel.getScene().setOnKeyPressed(this::onKeyPressed);
        startBlock(true);
    }

    private void startBlock(boolean training){
        this.training = training;
        trialNumber = 0;
        errors = 0;
        reactionTimes.clear();
        actionButton.setVisible(false);
        nextTrial();
    }

    private void nextTrial(){
        int blockSize = training ? TRAINING_TRIALS : TEST_TRIALS;
        if(trialNumber == blockSize){
            finishBlock();
            return;
        }

        trialNumber++;
        phase = Phase.WAITING;

        /*Individual logic*/
        clip.setFramePosition(0);
        infoLabel.setText((training ? "Szkolenie" : "Test") + " – próba " + trialNumber + "/" + blockSize
                + "\nCzekaj na sygnał dźwiękowy…");

        int delay = 1500 + random.nextInt(2500);
        after(delay, this::turnAudioOn);
    }

    private void turnAudioOn(){
        clip.start();
        audioOnTime = System.nanoTime();
        phase = Phase.AUDIO_ON;
        after(1500, () -> {
            errors++;
            endTrial("Za późno – brak reakcji");
        });
    }

    private void onKeyPressed(KeyEvent event){
        long now = System.nanoTime();
        if (event.getCode() != KeyCode.SPACE) {
            return;
        }

        if (phase == Phase.WAITING) {
            errors++;
            endTrial("Za wcześnie!");
        } else if (phase == Phase.AUDIO_ON) {
            double ms = (now - audioOnTime) / 1_000_000.0;
            reactionTimes.add(ms);
            endTrial(String.format("%.0f ms", ms));
        }
    }

    private void endTrial(String message){
        phase = Phase.FEEDBACK;
        clip.stop();
        infoLabel.setText(message);
        after(800, this::nextTrial);
    }

    private void finishBlock(){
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

    private void after(int ms, Runnable action){
        if (timer != null) {
            timer.stop();
        }

        timer = new PauseTransition(Duration.millis(ms));
        timer.setOnFinished(_ -> action.run());
        timer.play();
    }

    private void showMessage(String text, String buttonText, Runnable action) {
        phase = Phase.MESSAGE;
        clip.stop();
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
        if (clip != null) {
            clip.close();
        }
        Scene scene = infoLabel.getScene();
        scene.setOnKeyPressed(null);
        try {
            scene.setRoot(FXMLLoader.load(
                    Objects.requireNonNull(SimpleAudioTestController.class.getResource("menu-view.fxml"))
            ));
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}
