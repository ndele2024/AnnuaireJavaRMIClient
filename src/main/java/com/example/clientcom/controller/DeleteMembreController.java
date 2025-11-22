package com.example.clientcom.controller;

import com.example.clientcom.rmiServive.RmiMembreService;
import entity.Membre;
import rmi.IRmiMembreService;
import com.example.clientcom.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;

import java.io.IOException;
import java.rmi.RemoteException;

public class DeleteMembreController {

    @FXML private TextField searchField;
    @FXML private Label statusLabel;
    @FXML private TableView<Membre> tableView;
    @FXML private TableColumn<Membre, String> colId, colNom, colPrenom, colCategorie, colEmail, colMatricule, colPhone;

    private final IRmiMembreService rmiMembreService = RmiMembreService.getInstance().getRmiMembreService();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        // style "liste rouge" : n'affiche que Nom/Prénom, grise la ligne
        tableView.setRowFactory(tv -> new TableRow<>() {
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

        try {
            SceneManager.sendAndFill(rmiMembreService.findMembre(""), statusLabel, tableView);
        } catch (RemoteException e) {
            SceneManager.alert("Annuaire", "Impossible de se connecter au serveur.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            SceneManager.alert("Recherche", "Veuillez entrer un terme de recherche.", Alert.AlertType.WARNING);
            return;
        }

        try {
            SceneManager.sendAndFill(rmiMembreService.findMembre(query), statusLabel, tableView);
        } catch (RemoteException e) {
            SceneManager.alert("Annuaire", "Impossible de se connecter au serveur.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onDelete() {
        Membre selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneManager.alert("Sélection", "Veuillez sélectionner un membre à supprimer.", Alert.AlertType.WARNING);
            return;
        }

        if (selected.isRouge()) {
            SceneManager.alert("Opération invalide", "Le membre est dans la liste rouge, vous ne pouvez pas le supprimer.", Alert.AlertType.ERROR);
            return;
        }

        //Boîte de confirmation
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmation de suppression");
        confirmAlert.setHeaderText("Supprimer le membre ?");
        confirmAlert.setContentText("Voulez-vous vraiment supprimer le membre : "
                + selected.getNom() + " " + selected.getPrenom() + " ?\nCette action est irréversible.");

        ButtonType btnOui = new ButtonType("Oui, supprimer", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnNon = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmAlert.getButtonTypes().setAll(btnOui, btnNon);

        //Attente de la réponse utilisateur
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == btnOui) {
                try {

                    if (rmiMembreService.deleteMembre(selected.getId())) {
                        SceneManager.alert("Succès", "Le membre a été supprimé avec succès !", Alert.AlertType.INFORMATION);
                        SceneManager.sendAndFill(rmiMembreService.findMembre(""), statusLabel, tableView);
                    } else {
                        SceneManager.alert("Erreur", "Erreur lors de la tentative de suppression.", Alert.AlertType.ERROR);
                    }

                } catch (IOException e) {
                    SceneManager.alert("Erreur", "Impossible de communiquer avec le serveur : " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
    }

    @FXML
    private void onCancel() {
        SceneManager.switchScene(searchField, "AdminHomeView.fxml", "Annuaire — Administrateur");
    }

    @FXML
    public void onGoSearch(KeyEvent keyEvent) {
        if (keyEvent.getCode().getCode() == 10){
            onSearch();
        }
    }

}
