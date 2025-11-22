package com.example.clientcom.controller;

import com.example.clientcom.HelloApplication;
import com.example.clientcom.rmiServive.RmiMembreService;
import entity.Membre;
import rmi.IRmiMembreService;
import com.example.clientcom.util.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import java.io.IOException;
import java.rmi.RemoteException;


public class UpdateMembreController {

    @FXML private TextField searchField;
    @FXML private Label statusLabel;
    @FXML private TableView<Membre> tableView;
    @FXML private TableColumn<Membre, String> colId, colNom, colPrenom, colCategorie, colEmail, colMatricule, colPhone;
    @FXML private Button editButton, cancelButton;

    private StackPane parentContentArea; // injecté depuis AdminHome
    private final IRmiMembreService rmiMembreService = RmiMembreService.getInstance().getRmiMembreService();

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
    private void onEdit() {
        Membre selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneManager.alert("Sélection", "Veuillez sélectionner un membre à modifier.", Alert.AlertType.WARNING);
            return;
        }
        if(selected.isRouge()) {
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
