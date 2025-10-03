package com.example.clientcom;

import com.example.clientcom.dto.ClientRequest;
import com.example.clientcom.dto.ClientResponse;
import com.example.clientcom.model.PersonnelModel;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainController {

    @FXML private TextField searchField, domaineField;
    @FXML private ChoiceBox<String> categorieChoice;
    @FXML private TableView<PersonnelModel> table;
    @FXML private TableColumn<PersonnelModel,String> colMatricule, colNom, colPrenom, colCategorie, colEmail, colPhone, colDomaine;
    @FXML private Label statusLabel;

    private final Gson gson = new Gson();
    private final Type listType = new TypeToken<List<Map<String, Object>>>(){}.getType();

    @FXML
    public void initialize() {
        categorieChoice.getItems().addAll("PROFESSEUR", "ETUDIANT", "AUXILIAIRE");
        categorieChoice.getSelectionModel().selectFirst();

        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colDomaine.setCellValueFactory(new PropertyValueFactory<>("domaine"));

        // style "liste rouge" : n'affiche que Nom/Prénom, grise la ligne
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(PersonnelModel item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else if (item.rougeProperty().get()) {
                    setStyle("-fx-background-color: #ffecec;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    @FXML
    private void onSearch() { // GET FIND
        String q = safe(searchField.getText());
        sendAndFill(new ClientRequest("GET", "{\"op\":\"FIND\",\"q\":\"" + q + "\"}"));
    }

    @FXML
    private void onSearchByCategorie() { // GET CAT
        String cat = categorieChoice.getValue();
        sendAndFill(new ClientRequest("GET", "{\"op\":\"CAT\",\"categorie\":\"" + cat + "\"}"));
    }

    @FXML
    private void onSearchByDomaine() { // GET DOMAIN (prof uniquement côté serveur)
        String d = safe(domaineField.getText());
        sendAndFill(new ClientRequest("GET", "{\"op\":\"DOMAIN\",\"q\":\"" + d + "\"}"));
    }

    // ——— utils ———
    private void sendAndFill(ClientRequest req) {
        runBg(() -> {
            try {
                ClientResponse resp = ApiClient.get().send(req);
                if (!"OK".equals(resp.getStatus())) {
                    setStatus("Erreur: " + resp.getData());
                    return;
                }
                List<Map<String,Object>> raw = gson.fromJson(resp.getData(), listType);
                List<PersonnelModel> list = new ArrayList<>();
                for (Map<String,Object> m : raw) {
                    PersonnelModel p = new PersonnelModel();
                    setStr(p.matriculeProperty(), m.get("matricule"));
                    setStr(p.nomProperty(),       m.get("nom"));
                    setStr(p.prenomProperty(),    m.get("prenom"));
                    setStr(p.categorieProperty(), m.get("categorie"));
                    setStr(p.emailProperty(),     m.get("email"));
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
        });
    }

    private void runBg(Runnable r) { new Thread(r).start(); }

    private void setStatus(String s) { Platform.runLater(() -> statusLabel.setText(s)); }

    private void setStr(javafx.beans.property.StringProperty prop, Object v) {
        prop.set(v == null ? "" : String.valueOf(v));
    }

    private String safe(String s) { return (s == null) ? "" : s.trim().replace("\"","\\\""); }
}
