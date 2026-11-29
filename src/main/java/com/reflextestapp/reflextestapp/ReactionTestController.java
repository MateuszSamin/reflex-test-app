package com.reflextestapp.reflextestapp;

import javafx.animation.PauseTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

import java.io.IOException;
import java.util.*;

public abstract class ReactionTestController implements TestScreen {
    private static final int TRAINING_TRIALS = 3;
    private static final int TEST_TRIALS = 10;

    private enum Phase { MESSAGE, WAITING, STIMULUS, FEEDBACK }

    @FXML protected Label infoLabel;
    @FXML protected Button actionButton;
    @FXML protected TableView<TrialResult> resultsTable;
    @FXML protected HBox resultsBox;
    @FXML protected LineChart<Number, Number> resultsChart;

    private final Random random = new Random();
    private final List<Double> reactionTimes = new ArrayList<>();
    private PauseTransition timer;
    private Phase phase = Phase.MESSAGE;
    private boolean training;
    private int trialNumber;
    private int errors;
    private long stimulusTime;
    private final List<TrialResult> trials = new ArrayList<>();

    protected abstract void prepareTrial();
    protected abstract void showStimulus();
    protected abstract void hideStimulus();
    protected abstract String waitText();
    protected abstract MenuController.TestsList testType();

    protected void onExit() { }
    protected void showStimulusArea(boolean show) { }

    @Override
    public void start() {
        infoLabel.getScene().setOnKeyPressed(this::onKeyPressed);
        setupTable();
        startBlock(true);
    }

    private void startBlock(boolean training) {
        this.training = training;
        trialNumber = 0;
        errors = 0;
        reactionTimes.clear();
        trials.clear();
        showResults(false);
        showStimulusArea(true);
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

        prepareTrial();
        infoLabel.setText((training ? "Szkolenie" : "Test") + " – próba " + trialNumber + "/" + blockSize
                + "\n" + waitText());

        int delay = 1500 + random.nextInt(2500);
        after(delay, this::stimulusOn);
    }

    private void stimulusOn() {
        showStimulus();
        stimulusTime = System.nanoTime();
        phase = Phase.STIMULUS;
        after(1500, () -> {
            errors++;
            recordTrial(null, "Za późno");
            endTrial("Za późno – brak reakcji");
        });
    }

    protected boolean isReactionKey(KeyCode code) {
        return code == KeyCode.SPACE;
    }

    protected KeyCode correctKey() {
        return KeyCode.SPACE;
    }

    private void onKeyPressed(KeyEvent event) {
        long now = System.nanoTime();
        KeyCode code = event.getCode();
        if (!isReactionKey(code)) {
            return;
        }

        if (phase == Phase.WAITING) {
            errors++;
            recordTrial(null, "Za wcześnie");
            endTrial("Za wcześnie!");
        } else if (phase == Phase.STIMULUS) {
            if (code != correctKey()) {
                errors++;
                recordTrial(null, "Zły klawisz");
                endTrial("Zły klawisz!");
                return;
            }
            double ms = (now - stimulusTime) / 1_000_000.0;
            reactionTimes.add(ms);
            recordTrial(ms, "OK");
            endTrial(String.format("%.0f ms", ms));
        }
    }

    private void endTrial(String message) {
        phase = Phase.FEEDBACK;
        hideStimulus();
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
                : String.format("Średni czas reakcji: %.0f ms\nNajlepszy czas: %.0f ms\nNajgorszy czas: %.0f ms",
                sum / reactionTimes.size(),
                Collections.min(reactionTimes),
                Collections.max(reactionTimes));
        resultsTable.getItems().setAll(trials);
        if (!reactionTimes.isEmpty()) {
            fillChart(sum / reactionTimes.size());
        }
        String saveInfo = "";
        if (!reactionTimes.isEmpty()) {
            boolean saved = ResultsStore.save(testType(),
                    sum / reactionTimes.size(),
                    Collections.min(reactionTimes),
                    errors,
                    reactionTimes);
            saveInfo = saved ? "Wynik zapisany." : "Nie udało się zapisać wyniku.";
        }
        showResults(true);
        showStimulusArea(false);
        showMessage("Koniec testu.\n" + summary + "\nBłędy: " + errors + " z " + TEST_TRIALS + "\n" + saveInfo,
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
        infoLabel.setText(text);
        actionButton.setText(buttonText);
        actionButton.setOnAction(_ -> action.run());
        actionButton.setVisible(true);
    }

    private void recordTrial(Double ms, String status) {
        trials.add(new TrialResult(trialNumber, ms, status));
    }

    private void setupTable() {
        TableColumn<TrialResult, String> numberCol = new TableColumn<>("Próba");
        numberCol.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().number())));

        TableColumn<TrialResult, String> timeCol = new TableColumn<>("Czas [ms]");
        timeCol.setCellValueFactory(data -> {
            Double ms = data.getValue().timeMs();
            return new SimpleStringProperty(ms == null ? "–" : String.format("%.0f", ms));
        });

        TableColumn<TrialResult, String> statusCol = new TableColumn<>("Wynik");
        statusCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().status()));

        resultsTable.getColumns().setAll(List.of(numberCol, timeCol, statusCol));
        resultsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void showResults(boolean show) {
        resultsBox.setVisible(show);
        resultsBox.setManaged(show);
    }

    private void fillChart(double average) {
        XYChart.Series<Number, Number> timesSeries = new XYChart.Series<>();
        timesSeries.setName("Czas reakcji");
        for (TrialResult trial : trials) {
            if (trial.timeMs() != null) {
                timesSeries.getData().add(new XYChart.Data<>(trial.number(), trial.timeMs()));
            }
        }

        XYChart.Series<Number, Number> averageSeries = new XYChart.Series<>();
        averageSeries.setName("Średnia");
        averageSeries.getData().add(new XYChart.Data<>(1, average));
        averageSeries.getData().add(new XYChart.Data<>(TEST_TRIALS, average));

        resultsChart.getData().setAll(List.of(timesSeries, averageSeries));
    }

    @FXML
    protected void backToMenu() {
        if (timer != null) {
            timer.stop();
        }
        onExit();
        Scene scene = infoLabel.getScene();
        scene.setOnKeyPressed(null);
        try {
            scene.setRoot(FXMLLoader.load(
                    Objects.requireNonNull(ReactionTestController.class.getResource("menu-view.fxml"))));
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}