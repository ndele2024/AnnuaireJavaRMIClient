module com.example.clientcom {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;


    opens com.example.clientcom to javafx.fxml;
    exports com.example.clientcom;
}
