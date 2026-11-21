module com.reflextestapp.reflextestapp {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.reflextestapp.reflextestapp to javafx.fxml;
    exports com.reflextestapp.reflextestapp;
}