package com.example.clientcom.controller;

import com.example.clientcom.model.Membre;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class DeleteMembreController {

    @FXML private Button rechercher, supprimer;
    @FXML private TextField textfield;
    @FXML private TableView<Membre> annuaire;
}
