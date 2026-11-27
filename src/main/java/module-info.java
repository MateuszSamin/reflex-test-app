module com.reflextestapp.reflextestapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    opens com.reflextestapp.reflextestapp to javafx.fxml;
    exports com.reflextestapp.reflextestapp;
}