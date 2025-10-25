package com.example.clientcom.controller;

import com.example.clientcom.HelloApplication;
import com.example.clientcom.util.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

public class AdminHomeController {

    @FXML
    private StackPane contentPane;

    @FXML
    public void initialize() {
        // Charge la vue d'accueil par défaut
        loadView("MainView.fxml");
    }

    // ===== Gestion des menus =====

    @FXML
    private void onHome() {
        loadView("MainView.fxml");
    }

    @FXML
    private void onListByCategorie() {
        loadView("ListCategorieView.fxml");
    }

    @FXML
    private void onListByDomaine() {
        loadView("ListDomaineView.fxml");
    }

    @FXML
    private void onAddMembre() {
        loadView("AddUpdateMembreview.fxml");
    }

    @FXML
    private void onEditMembre() {
        loadView("EditMembreView.fxml");
    }

    @FXML
    private void onDeleteMembre() {
        loadView("DeleteMembreView.fxml");
    }

    @FXML
    private void onRedList() {
        loadView("RedListView.fxml");
    }

    @FXML
    private void onAddToRedList() {
        loadView("AddToRedListView.fxml");
    }

    @FXML
    private void onRemoveFromRedList() {
        loadView("RemoveFromRedListView.fxml");
    }

    @FXML
    private void onLogout() {
        // Retour à la page de connexion
        //SceneManager.switchScene(contentPane, "LoginView.fxml", "Annuaire UQTR");
    }


    // ===== Méthode utilitaire =====

    private void loadView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fxmlFile));
            Node view = loader.load();
            contentPane.getChildren().setAll(view);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur chargement de la vue : " + fxmlFile + " → " + e.getMessage());
        }
    }
}
