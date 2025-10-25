package com.example.clientcom.controller;

import com.example.clientcom.service.ApiClient;
import com.example.clientcom.model.ClientRequest;
import com.example.clientcom.model.ClientResponse;
import com.example.clientcom.model.Membre;
import com.example.clientcom.util.SceneManager;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainController {

    @FXML private TextField searchField, domaineField;
    @FXML private ChoiceBox<String> categorieChoice;
    @FXML private TableView<Membre> table;
    @FXML private TableColumn<Membre,String> colId, colNom, colPrenom, colCategorie, colEmail, colMatricule, colPhone, colDomaine;
    @FXML private Label statusLabel;

    private final Gson gson = new Gson();
    private final Type listType = new TypeToken<List<Map<String, Object>>>(){}.getType();

    private final ApiClient apiClient = ApiClient.getInstance();

    @FXML
    public void initialize() {
        categorieChoice.getItems().addAll("PROFESSEUR", "ETUDIANT", "AUXILIAIRE");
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
        sendAndFill(apiClient.getFind(""));
    }

    @FXML
    private void onSearch() { // GET FIND
        String q = safe(searchField.getText());
        ClientRequest request = apiClient.getFind(q);
        System.out.println("type :"+request.getType()+"  Data: "+request.getData());
        sendAndFill(request);
    }

    @FXML
    private void onSearchByCategorie() { // GET CAT
        String cat = categorieChoice.getValue();
        sendAndFill(apiClient.getCat(cat));
    }

    @FXML
    private void onSearchByDomaine() { // GET DOMAIN (prof uniquement côté serveur)
        String d = safe(domaineField.getText());
        sendAndFill(apiClient.getDomain(d));
    }


    private void setStatus(String s) { Platform.runLater(() -> statusLabel.setText(s)); }

    private void setStr(javafx.beans.property.StringProperty prop, Object v) {
        prop.set(v == null ? "" : String.valueOf(v));
    }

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


    // ——— utils ———
    private void sendAndFill(ClientRequest req) {
        try {
            ClientResponse resp = apiClient.send(req);
            if (!"OK".equals(resp.getType().toString())) {
                setStatus("Erreur: " + resp.getData());
                return;
            }
            List<Map<String,Object>> raw = gson.fromJson(resp.getData(), listType);
            List<Membre> list = new ArrayList<>();
            for (Map<String,Object> m : raw) {
                Membre p = new Membre();
                setStr(p.idProperty(),        m.get("id"));
                setStr(p.nomProperty(),       m.get("nom"));
                setStr(p.prenomProperty(),    m.get("prenom"));
                setStr(p.categorieProperty(), m.get("categorie"));
                setStr(p.emailProperty(),     m.get("email"));
                setStr(p.matriculeProperty(), m.get("matricule"));
                setStr(p.phoneProperty(),     m.get("phone"));
                setStr(p.domaineProperty(),   m.get("domaine"));
                Object r = m.get("rouge");
                p.rougeProperty().set( r instanceof Boolean ? (Boolean) r : false );

                // Si rouge → masque (respect de l'énoncé)
                if (p.rougeProperty().get()) {
                    if (p.nomProperty().get() == null) p.nomProperty().set("—");
                    if (p.prenomProperty().get() == null) p.prenomProperty().set("—");
                    p.matriculeProperty().set("");
                    p.categorieProperty().set("[liste rouge]");
                    p.emailProperty().set("");
                    p.phoneProperty().set("");
                    p.domaineProperty().set("");
                }
                list.add(p);
            }
            Platform.runLater(() -> {
                table.getItems().setAll(list);
                setStatus(list.isEmpty() ? "Aucun résultat." : list.size() + " résultat(s).");
            });
        } catch (Exception e) {
            setStatus("Erreur réseau : " + e.getMessage());
        }
    }

}
