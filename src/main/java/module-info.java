module com.example.atlas {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.atlas to javafx.fxml;
    exports com.example.atlas;
}