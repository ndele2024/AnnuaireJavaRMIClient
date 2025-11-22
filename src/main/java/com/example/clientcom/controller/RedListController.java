package com.example.clientcom.controller;

import com.example.clientcom.rmiServive.RmiMembreService;
import entity.Membre;
import rmi.IRmiMembreService;
import com.example.clientcom.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.rmi.RemoteException;

public class RedListController {

    @FXML private TextField searchField;
    @FXML private TableView<Membre> mainTable;
    @FXML private TableView<Membre> redListTable;
    @FXML private TableColumn<Membre, String> colMatricule, colNom, colPrenom, colCategorie, colEmail, colPhone, colDomaine;
    @FXML private TableColumn<Membre, String> colRedNom, colRedPrenom;
    @FXML private Button searchButton, addRedList, removeRedList, backButton;
    @FXML private Label statusLabel;

    private final IRmiMembreService rmiMembreService = RmiMembreService.getInstance().getRmiMembreService();

    @FXML
    public void initialize() {
        // --- Colonnes table principale
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colDomaine.setCellValueFactory(new PropertyValueFactory<>("domaine"));

        // --- Colonnes liste rouge
        colRedNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colRedPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));

        // style "liste rouge" : n'affiche que Nom/Prénom, grise la ligne
        mainTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Membre item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else if (item.isRouge()) {
                    setStyle("-fx-background-color: #ffecec; -fx-text-fill: #f50606;");
                } else {
                    setStyle("");
                }
            }
        });

        refreshTables();
    }

    // Recherche
    @FXML
    private void onSearch() {
        String query = searchField.getText().trim();
        try {
            SceneManager.sendAndFill(rmiMembreService.findMembre(query), statusLabel, mainTable);
        } catch (RemoteException e) {
            SceneManager.alert("Annuaire", "Impossible de se connecter au serveur.", Alert.AlertType.ERROR);
        }
    }

    // Ajouter à la liste rouge
    @FXML
    private void onAddToRedList() {
        Membre selected = mainTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneManager.alert("Sélection", "Veuillez sélectionner un membre à ajouter.", Alert.AlertType.WARNING);
            return;
        }

        if (selected.isRouge()){
            SceneManager.alert("Operation invalide", "Le membre est déja dans la liste rouge", Alert.AlertType.WARNING);
            return;
        }

        try {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmation d’ajout");
            confirm.setHeaderText("Ajouter ce membre à la liste rouge ?");
            confirm.setContentText(selected.getNom() + " " + selected.getPrenom());

            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {

                if (rmiMembreService.addMembreToRedList(selected.getId())) {
                    SceneManager.alert("Succès", "Le membre a été ajouté à la liste rouge.", Alert.AlertType.INFORMATION);
                    refreshTables();
                } else {
                    SceneManager.alert("Erreur", "Impossible d’ajouter ce membre à la liste rouge.", Alert.AlertType.ERROR);
                }
            }

        } catch (IOException e) {
            SceneManager.alert("Erreur", "Erreur de communication : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // Retirer de la liste rouge
    @FXML
    private void onRemoveFromRedList() {
        Membre selected = redListTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneManager.alert("Sélection", "Veuillez sélectionner un membre à retirer.", Alert.AlertType.WARNING);
            return;
        }

        try {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmation de retrait");
            confirm.setHeaderText("Retirer ce membre de la liste rouge ?");
            confirm.setContentText(selected.getNom() + " " + selected.getPrenom());

            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {

                if (rmiMembreService.removeToRedList(selected.getId())) {
                    SceneManager.alert("Succès", "Le membre a été retiré de la liste rouge.", Alert.AlertType.INFORMATION);
                    refreshTables();
                } else {
                    SceneManager.alert("Erreur", "Impossible de retirer ce membre.", Alert.AlertType.ERROR);
                }
            }

        } catch (IOException e) {
            SceneManager.alert("Erreur", "Erreur de communication : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // Actualiser les deux tables
    private void refreshTables() {
        try {
            SceneManager.sendAndFill(rmiMembreService.findMembre(""), statusLabel, mainTable);

            SceneManager.sendAndFill(rmiMembreService.getRedListMembre(), statusLabel, redListTable);

        } catch (Exception e) {
            statusLabel.setText("Erreur : impossible de charger les données.");
        }
    }

    @FXML
    private void onBack() {
        SceneManager.switchScene(backButton, "AdminHomeView.fxml", "Annuaire — Administrateur");
    }

}
