package com.example.clientcom.controller;

import com.example.clientcom.service.ApiClient;
import com.example.clientcom.model.ClientRequest;
import com.example.clientcom.model.ClientResponse;
import com.example.clientcom.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

public class LoginController {

    @FXML private CheckBox viewPassword;
    @FXML private TextField adminPasswordViewField;
    @FXML private TextField serverField;
    @FXML private PasswordField adminPasswordField;
    @FXML private Button adminButton1;

    private final ApiClient apiClient = ApiClient.getInstance();

    @FXML
    public void initialize() {
        InputStream inputStream = getClass().getResourceAsStream("/data/config.txt");
        if (inputStream != null) {
            String contenu = new BufferedReader(new InputStreamReader(inputStream))
                    .lines()
                    .collect(Collectors.joining("\n"));
            serverField.setText(contenu);
        } else {
            serverField.setText("impossible d'obtenir l'adresse du serveur");
        }
    }

    @FXML
    private void onUserConnect() {
            try {
                apiClient.connect(serverField.getText());
                SceneManager.switchScene(serverField, "MainView.fxml", "Annuaire — Utilisateur");
            } catch (Exception e) {
                SceneManager.alert("Connexion", "Impossible de se connecter : Serveur Not Found", Alert.AlertType.ERROR);
            }
    }

    @FXML
    private void connectAdmin(){
        adminPasswordField.setVisible(true);
        adminButton1.setVisible(true);
        viewPassword.setVisible(true);
    }

    @FXML
    private void onAdminConnect() {
        String pwd = adminPasswordField.getText();
            try {
                apiClient.connect(serverField.getText());
                // Auth admin
                ClientRequest req = apiClient.postAuth(pwd);
                ClientResponse resp = apiClient.send(req);

                if ("OK".equals(resp.getType().toString()) && "ADMIN".equals(resp.getData())) {
                    SceneManager.switchScene(serverField, "AdminHomeView.fxml", "Annuaire — Administrateur");
                } else {
                    SceneManager.alert("Admin", "Mot de passe incorrect.", Alert.AlertType.ERROR);
                }
            } catch (Exception e) {
                SceneManager.alert("Connexion", "Impossible de se connecter : Serveur Not Found", Alert.AlertType.ERROR);
            }
    }


    public void updatePasswordField(KeyEvent keyEvent) {
        if (keyEvent.getCode().getCode() == 10){
            onAdminConnect();
            return;
        }
        adminPasswordField.setText(adminPasswordViewField.getText());
    }

    public void updateupdatePasswordViewField(KeyEvent keyEvent) {
        if (keyEvent.getCode().getCode() == 10){
            onAdminConnect();
            return;
        }
        adminPasswordViewField.setText(adminPasswordField.getText());
    }

    public void viewPass() {
        if(viewPassword.isSelected()){
            adminPasswordField.setVisible(false);
            adminPasswordViewField.setVisible(true);
        }
        else{
            adminPasswordField.setVisible(true);
            adminPasswordViewField.setVisible(false);
        }
    }

}
