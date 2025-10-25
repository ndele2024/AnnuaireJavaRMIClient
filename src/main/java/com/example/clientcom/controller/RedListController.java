package com.example.clientcom.controller;

import com.example.clientcom.model.Membre;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class RedListController {

    @FXML private Button removeRedList, addRedList, rechercher;
    @FXML private TextField textfield;
    @FXML private TableView<Membre> redList;
    @FXML private TableView<Membre> annuaire;

}
