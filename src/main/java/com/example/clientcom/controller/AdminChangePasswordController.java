package com.example.clientcom.controller;


import com.example.clientcom.rmiServive.RmiMembreService;
import com.example.clientcom.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import rmi.IRmiMembreService;

import java.rmi.RemoteException;

public class AdminChangePasswordController {

    @FXML
    private PasswordField oldPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label statusLabel;

    private final IRmiMembreService rmiMembreService = RmiMembreService.getInstance().getRmiMembreService();

    @FXML
    private void onSave() throws RemoteException {

        String oldPwd = oldPasswordField.getText().trim();
        String newPwd = newPasswordField.getText().trim();
        String confirmPwd = confirmPasswordField.getText().trim();

        // Vérification de base
        if (oldPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
            statusLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        if (!newPwd.equals(confirmPwd)) {
            statusLabel.setText("Les mots de passe ne correspondent pas.");
            return;
        }

        if (!rmiMembreService.authenticateAdmin(oldPwd)) {
            statusLabel.setText("ERREUR! Le mot de passe est incorrect");
            return;
        }

        try {
            // Envoi de la requête au serveur

            if (rmiMembreService.updatePasswordAdmin(newPwd)) {
                SceneManager.alert("Succès", "Mot de passe modifié avec succès", Alert.AlertType.INFORMATION);
                onCancel();
            } else {
                statusLabel.setText("Erreur : impossible de mettre a jour le mot de passe ");
            }

        } catch (Exception e) {
            SceneManager.alert("Erreur", "Impossible de modifier le mot de passe : " + e.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onCancel() {
        SceneManager.switchScene(oldPasswordField, "AdminHomeView.fxml", "Annuaire — Administrateur");
    }
}
