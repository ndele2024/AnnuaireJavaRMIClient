package com.example.clientcom.controller;

import com.example.clientcom.model.ClientResponse;
import com.example.clientcom.model.Membre;
import com.example.clientcom.model.ClientRequest;
import com.example.clientcom.service.ApiClient;
import com.example.clientcom.util.SceneManager;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class DeleteMembreController {

    @FXML private TextField searchField;
    @FXML private Label statusLabel;
    @FXML private TableView<Membre> tableView;
    @FXML private TableColumn<Membre, String> colId, colNom, colPrenom, colCategorie, colEmail, colMatricule, colPhone;
    @FXML private Button editButton, cancelButton;

    private final Gson gson = new Gson();
    private final Type listType = new TypeToken<List<Map<String, Object>>>() {}.getType();
    private final ApiClient apiClient = ApiClient.getInstance();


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
    private void onDelete() {
        Membre selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneManager.alert("Sélection", "Veuillez sélectionner un membre à supprimer.", Alert.AlertType.WARNING);
            return;
        }

        if ("Liste rouge".equals(selected.idProperty().get())) {
            SceneManager.alert("Opération invalide", "Le membre est dans la liste rouge, vous ne pouvez pas le supprimer.", Alert.AlertType.ERROR);
            return;
        }

        //Boîte de confirmation
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmation de suppression");
        confirmAlert.setHeaderText("Supprimer le membre ?");
        confirmAlert.setContentText("Voulez-vous vraiment supprimer le membre : "
                + selected.nomProperty().get() + " " + selected.prenomProperty().get() + " ?\nCette action est irréversible.");

        ButtonType btnOui = new ButtonType("Oui, supprimer", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnNon = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmAlert.getButtonTypes().setAll(btnOui, btnNon);

        //Attente de la réponse utilisateur
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == btnOui) {
                try {
                    ClientRequest request = apiClient.delDelete(selected.idProperty().get());
                    ClientResponse apiResponse = apiClient.send(request);

                    if ("OK".equals(apiResponse.getType().toString())) {
                        SceneManager.alert("Succès", "Le membre a été supprimé avec succès !", Alert.AlertType.INFORMATION);
                        ClientRequest refresh = apiClient.getFind("");
                        SceneManager.sendAndFill(refresh, statusLabel, gson, tableView);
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
