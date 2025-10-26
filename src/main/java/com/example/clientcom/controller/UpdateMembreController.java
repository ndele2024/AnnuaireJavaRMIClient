package com.example.clientcom.controller;

import com.example.clientcom.HelloApplication;
import com.example.clientcom.model.Membre;
import com.example.clientcom.model.ClientRequest;
import com.example.clientcom.model.ClientResponse;
import com.example.clientcom.service.ApiClient;
import com.example.clientcom.util.SceneManager;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class UpdateMembreController {

    @FXML private TextField searchField;
    @FXML private Label statusLabel;
    @FXML private TableView<Membre> tableView;
    @FXML private TableColumn<Membre, String> colId, colNom, colPrenom, colCategorie, colEmail, colMatricule, colPhone;
    @FXML private Button editButton, cancelButton;

    private final Gson gson = new Gson();
    private final Type listType = new TypeToken<List<Map<String, Object>>>() {}.getType();
    private final ApiClient apiClient = ApiClient.getInstance();

    private StackPane parentContentArea; // injecté depuis AdminHome

    public void setParentContentArea(StackPane contentArea) {
        this.parentContentArea = contentArea;
    }
    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        ClientRequest request = apiClient.getFind("");
        SceneManager.sendAndFill(request, statusLabel, gson, tableView);
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            SceneManager.alert("Recherche", "Veuillez entrer un terme de recherche.", Alert.AlertType.WARNING);
            return;
        }

        ClientRequest request = apiClient.getFind(query);

        SceneManager.sendAndFill(request, statusLabel, gson, tableView);
    }

    @FXML
    private void onEdit() {
        Membre selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneManager.alert("Sélection", "Veuillez sélectionner un membre à modifier.", Alert.AlertType.WARNING);
            return;
        }
        if(selected.idProperty().get().equals("Liste rouge")) {
            SceneManager.alert("Opération invalide", "Le membre est dans la liste rouge vous ne pouvez pas le modifier", Alert.AlertType.ERROR);
            return;
        }

        try {
            // Charger la vue avec le membre sélectionné
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("AddUpdateMembreView.fxml"));
            Node view = loader.load();
            AddUpdateMembreController controller = loader.getController();
            controller.setMembre(selected);
            parentContentArea.getChildren().setAll(view);

        } catch (IOException e) {
            SceneManager.alert("Erreur", "Impossible d’ouvrir la page de modification : " + e.getMessage(), Alert.AlertType.ERROR);
        }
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
