package com.example.clientcom;


import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;

public class LoginController {

    @FXML
    private TextField serverField;

    @FXML
    private PasswordField adminPasswordField;

    @FXML
    public void initialize() {
        // Valeur par défaut
        serverField.setText("localhost:5000");
    }

    @FXML
    private void onUserConnect() {
        String server = serverField.getText();
        showAlert("Connexion utilisateur", "Tentative de connexion au serveur: " + server);
        // TODO: ouvrir MainView.fxml
    }

    @FXML
    private void onAdminConnect() {
        String pwd = adminPasswordField.getText();
        if ("admin123".equals(pwd)) {
            showAlert("Connexion admin", "Mot de passe correct → ouverture AdminView");
            // TODO: ouvrir AdminView.fxml
        } else {
            showAlert("Erreur", "Mot de passe administrateur incorrect !");
        }
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}

