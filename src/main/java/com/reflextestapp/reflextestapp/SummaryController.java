package com.reflextestapp.reflextestapp;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

public class SummaryController {
    @FXML private TableView<MenuController.TestsList> summaryTable;
    @FXML private BarChart<String, Number> averageChart;
    @FXML private LineChart<Number, Number> timesChart;

    private Properties results;

    @FXML
    private void initialize() {
        results = ResultsStore.load();
        setupTable();
        fillAverageChart();
        fillTimesChart();
    }

    private void setupTable() {
        TableColumn<MenuController.TestsList, String> nameCol = new TableColumn<>("Test");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().toString()));

        summaryTable.getColumns().setAll(List.of(
                nameCol,
                column("Data", "date"),
                column("Średnia [ms]", "average"),
                column("Najlepszy [ms]", "best"),
                column("Błędy", "errors")
        ));
        summaryTable.getItems().setAll(MenuController.TestsList.values());
        summaryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private TableColumn<MenuController.TestsList, String> column(String title, String field) {
        TableColumn<MenuController.TestsList, String> col = new TableColumn<>(title);
        col.setCellValueFactory(data -> new SimpleStringProperty(
                results.getProperty(data.getValue().name() + "." + field, "—")));
        return col;
    }

    private void fillAverageChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (MenuController.TestsList type : MenuController.TestsList.values()) {
            String average = results.getProperty(type.name() + ".average");
            if (average != null) {
                series.getData().add(new XYChart.Data<>(type.toString(), Integer.parseInt(average)));
            }
        }
        averageChart.getData().add(series);
    }

    private void fillTimesChart() {
        for (MenuController.TestsList type : MenuController.TestsList.values()) {
            List<Integer> times = ResultsStore.loadTimes(results, type);
            if (times.isEmpty()) {
                continue;
            }
            XYChart.Series<Number, Number> series = new XYChart.Series<>();
            series.setName(type.toString());
            for (int i = 0; i < times.size(); i++) {
                series.getData().add(new XYChart.Data<>(i + 1, times.get(i)));
            }
            timesChart.getData().add(series);
        }
    }

    @FXML
    private void backToMenu() {
        try {
            summaryTable.getScene().setRoot(FXMLLoader.load(
                    Objects.requireNonNull(SummaryController.class.getResource("menu-view.fxml"))));
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}