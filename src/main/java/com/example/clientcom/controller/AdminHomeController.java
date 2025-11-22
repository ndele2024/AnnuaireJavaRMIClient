package com.example.clientcom.controller;
import com.example.clientcom.HelloApplication;
import com.example.clientcom.util.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.MenuBar;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class AdminHomeController {

    @FXML
    private StackPane contentPane;
    @FXML
    MenuBar menuBar;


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
    private void onAddMembre() {
        loadView("AddUpdateMembreView.fxml");
    }

    @FXML
    private void onEditMembre() {
        loadUpdateMembreView("UpdateMembreView.fxml");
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
    private void onLogout() {
        // Retour à la page de connexion
        SceneManager.switchScene(menuBar, "LoginView.fxml", "Annuaire UQTR");
    }

    public void onChangePassword() {
        loadView("AdminChangePasswordView.fxml");
    }

    // ===== Méthode utilitaire =====

    private void loadView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fxmlFile));
            Node view = loader.load();
            contentPane.getChildren().setAll(view);
        } catch (Exception e) {
            //e.printStackTrace();
            System.err.println("Erreur chargement de la vue : " + fxmlFile + " → " + e.getMessage());
        }
    }

    private void loadUpdateMembreView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fxmlFile));
            Node view = loader.load();

            UpdateMembreController controller = loader.getController();
            controller.setParentContentArea(contentPane);
            contentPane.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
