package com.example.clientcom.controller;

import com.example.clientcom.model.Membre;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;

public class AdminHomeController {

    @FXML private Button addRedList;
    @FXML private Button removeRedList;
    @FXML private TableView<Membre> redList;

    public void activeRedListMenu() {
        addRedList.setVisible(true);
        removeRedList.setVisible(true);
        redList.setVisible(true);
    }


}
