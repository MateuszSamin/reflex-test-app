package com.reflextestapp.reflextestapp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.io.IOException;
import java.util.Objects;

public class MenuController {
    enum TestsList{
        SIMPLE_VISUAL("Prosty wzrokowy"),
        SIMPLE_AUDIO("Prosty słuchowy"),
        CHOICE_VISUAL("Złożony wzrokowy"),
        CHOICE_AUDIO("Złożony słuchowy");

        private final String label;

        TestsList(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    @FXML private ListView<TestsList> testList;
    @FXML private Label descriptionLabel;
    @FXML private Button openButton;

    @FXML
    private void initialize(){
        testList.getItems().setAll(TestsList.values());

        testList.getSelectionModel().selectedItemProperty().addListener(
                (observable, previous, selected) -> showDescription(selected)
        );
        testList.getSelectionModel().selectFirst();
    }

    private void showDescription(TestsList selected){
        if (selected == null) { descriptionLabel.setText(""); return; }
        String instruction = switch (selected){
            case SIMPLE_VISUAL -> "Naciśnij spację, gdy pojawi się zielone koło.";
            case SIMPLE_AUDIO -> "Naciśnij spację, gdy usłyszysz ton.";
            case CHOICE_VISUAL -> "Naciśnij A gdy zapali się lewe światło albo L gdy zapali się prawę światło.";
            case CHOICE_AUDIO -> "Naciśnij A dla wysokiego tonu albo L dla niskiego.";
            default -> "";
        };

        descriptionLabel.setText(instruction);
    }

    public void openSelectedTest() {
        TestsList selected = testList.getSelectionModel().getSelectedItem();

        if(selected == null){
            descriptionLabel.setText("Wybierz test");
            return;
        }

        try{
            FXMLLoader loader = new FXMLLoader(
                    MenuController.class.getResource("test-view.fxml")
            );

            Parent testView = loader.load();
            TestController controller = loader.getController();
            openButton.getScene().setRoot(testView);
            controller.start(selected, descriptionLabel.getText());
        } catch(IOException exception){
            descriptionLabel.setText("Nie udało się wczytać ekranu testu.");
            exception.printStackTrace();
        }
    }

    @FXML
    private void openSummary() {
        try {
            Parent summaryView = FXMLLoader.load(
                    Objects.requireNonNull(MenuController.class.getResource("summary-view.fxml"))
            );
            openButton.getScene().setRoot(summaryView);
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}
