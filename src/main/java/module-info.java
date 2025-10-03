module com.example.clientcom {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.clientcom to javafx.fxml;
    exports com.example.clientcom;
}