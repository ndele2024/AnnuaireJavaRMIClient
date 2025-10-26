module com.example.clientcom {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;


    opens com.example.clientcom to javafx.fxml;
    exports com.example.clientcom;
    exports com.example.clientcom.model;
    exports com.example.clientcom.dto;
    exports com.example.clientcom.controller;
    opens com.example.clientcom.controller to javafx.fxml;
    exports com.example.clientcom.service;
    opens com.example.clientcom.service to javafx.fxml;
}
