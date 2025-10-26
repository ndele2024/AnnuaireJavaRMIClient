package com.example.clientcom.controller;

import com.example.clientcom.model.ClientRequest;
import com.example.clientcom.model.ClientResponse;
import com.example.clientcom.model.Membre;
import com.example.clientcom.service.ApiClient;
import com.example.clientcom.util.SceneManager;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class RedListController {

    @FXML private TextField searchField;
    @FXML private TableView<Membre> mainTable;
    @FXML private TableView<Membre> redListTable;
    @FXML private TableColumn<Membre, String> colMatricule, colNom, colPrenom, colCategorie, colEmail, colPhone, colDomaine;
    @FXML private TableColumn<Membre, String> colRedNom, colRedPrenom;
    @FXML private Button searchButton, addRedList, removeRedList, backButton;
    @FXML private Label statusLabel;

    private final Gson gson = new Gson();
    private final Type listType = new TypeToken<List<Map<String, Object>>>() {}.getType();
    private final ApiClient apiClient = ApiClient.getInstance();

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

        refreshTables();
    }

    // 🔍 Recherche
    @FXML
    private void onSearch() {
        String query = searchField.getText().trim();
        ClientRequest request = apiClient.getFind(query);
        SceneManager.sendAndFill(request, statusLabel, gson, mainTable);
    }

    // ➕ Ajouter à la liste rouge
    @FXML
    private void onAddToRedList() {
        Membre selected = mainTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneManager.alert("Sélection", "Veuillez sélectionner un membre à ajouter.", Alert.AlertType.WARNING);
            return;
        }

        if (selected.rougeProperty().get()){
            SceneManager.alert("Operation invalide", "Le membre est déja dans la liste rouge", Alert.AlertType.WARNING);
            return;
        }

        try {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmation d’ajout");
            confirm.setHeaderText("Ajouter ce membre à la liste rouge ?");
            confirm.setContentText(selected.nomProperty().get() + " " + selected.prenomProperty().get());

            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                ClientRequest request = apiClient.postRedAdd(selected.idProperty().get());
                ClientResponse response = apiClient.send(request);

                if (response.getType().toString().equals("OK")) {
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

    // ➖ Retirer de la liste rouge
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
            confirm.setContentText(selected.nomProperty().get() + " " + selected.prenomProperty().get());

            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                ClientRequest request = apiClient.delRedRemove(selected.idProperty().get());
                ClientResponse response = apiClient.send(request);

                if (response.getType().toString().equals("OK")) {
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
            ClientRequest requestAll = apiClient.getFind("");
            SceneManager.sendAndFill(requestAll, statusLabel, gson, mainTable);

            ClientRequest requestRed = apiClient.getRedList();
            SceneManager.sendAndFill(requestRed, statusLabel, gson, redListTable);

        } catch (Exception e) {
            statusLabel.setText("Erreur : impossible de charger les données.");
        }
    }

    @FXML
    private void onBack() {
        SceneManager.switchScene(backButton, "AdminHomeView.fxml", "Annuaire — Administrateur");
    }
}
