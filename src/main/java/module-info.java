module com.example.clientcom {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires java.rmi;
    requires RmiMembreService;


    opens com.example.clientcom to javafx.fxml;
    exports com.example.clientcom;
    exports com.example.clientcom.controller;
    opens com.example.clientcom.controller to javafx.fxml;
}
