package com.example.clientcom.controller;

import com.example.clientcom.service.ApiClient;
import com.example.clientcom.model.ClientRequest;
import com.example.clientcom.model.ClientResponse;
import com.example.clientcom.model.Membre;
import com.example.clientcom.util.SceneManager;
import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;

import java.io.IOException;

public class MainController {

    @FXML private TextField searchField, domaineField;
    @FXML private ChoiceBox<String> categorieChoice;
    @FXML private TableView<Membre> table;
    @FXML private TableColumn<Membre,String> colId, colNom, colPrenom, colCategorie, colEmail, colMatricule, colPhone, colDomaine;
    @FXML private Label statusLabel;

    private final Gson gson = new Gson();

    private final ApiClient apiClient = ApiClient.getInstance();

    @FXML
    public void initialize() {
        categorieChoice.getItems().addAll("PROFESSEUR", "ETUDIANT", "AUXILLIAIRE");
        categorieChoice.getSelectionModel().selectFirst();

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colDomaine.setCellValueFactory(new PropertyValueFactory<>("domaine"));

        // style "liste rouge" : n'affiche que Nom/Prénom, grise la ligne
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Membre item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else if (item.rougeProperty().get()) {
                    setStyle("-fx-background-color: #ffecec; -fx-text-fill: red;");
                } else {
                    setStyle("");
                }
            }
        });
        SceneManager.sendAndFill(apiClient.getFind(""), statusLabel, gson, table);
    }

    @FXML
    private void onSearch() { // GET FIND
        String q = safe(searchField.getText());
        ClientRequest request = apiClient.getFind(q);
        System.out.println("type :"+request.getType()+"  Data: "+request.getData());
        SceneManager.sendAndFill(request, statusLabel, gson, table);
    }

    @FXML
    private void onSearchByCategorie() { // GET CAT
        String cat = categorieChoice.getValue();
        SceneManager.sendAndFill(apiClient.getCat(cat), statusLabel, gson, table);
    }

    @FXML
    private void onSearchByDomaine() { // GET DOMAIN (prof uniquement côté serveur)
        String d = safe(domaineField.getText());
        SceneManager.sendAndFill(apiClient.getDomain(d), statusLabel, gson, table);
    }


    private void setStatus(String s) { Platform.runLater(() -> statusLabel.setText(s)); }

    private String safe(String s) { return (s == null) ? "" : s.trim().replace("\"","\\\""); }

    public void onDisconnect() {
        ClientResponse resp;
        try {
            ClientRequest request = apiClient.postQuit();
            System.out.println("type :"+request.getType()+"  Data: "+request.getData());
            resp = apiClient.send(request);
            if (!"OK".equals(resp.getType().toString())) {
                setStatus("Erreur: " + resp.getData());
                SceneManager.alert("Erreur", "Erreur Deconnexion", Alert.AlertType.ERROR);
                return;
            }

            SceneManager.switchScene(searchField, "LoginView.fxml", "Annuaire Uqtr");

        } catch (IOException e) {
            setStatus("Erreur: Deconnexion impossible");
            SceneManager.alert("Erreur", "Erreur Deconnexion", Alert.AlertType.ERROR);
        }

    }

    @FXML
    public void onGoSearch(KeyEvent keyEvent) {
        if (keyEvent.getCode().getCode() == 10){
            onSearch();
        }
    }

    @FXML
    public void onGetDomain(KeyEvent keyEvent) {
        if (keyEvent.getCode().getCode() == 10){
            onSearchByDomaine();
        }
    }
}
