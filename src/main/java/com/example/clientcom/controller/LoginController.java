package com.example.clientcom.controller;

import com.example.clientcom.ApiClient;
import com.example.clientcom.HelloApplication;
import com.example.clientcom.dto.ClientRequest;
import com.example.clientcom.dto.ClientResponse;
import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Objects;
import java.util.stream.Collectors;

public class LoginController {

    @FXML private CheckBox viewPassword;
    @FXML private TextField adminPasswordViewField;
    @FXML private TextField serverField;
    @FXML private PasswordField adminPasswordField;
    @FXML private Button adminButton1;

    private final Gson gson = new Gson();
    private final ApiClient apiClient = new ApiClient();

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
                openScene("MainView.fxml", "Annuaire — Utilisateur");
            } catch (Exception e) {
                alert("Connexion", "Impossible de se connecter : " + e.getMessage(), Alert.AlertType.ERROR);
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
                //String payload = gson.toJson(new AuthPayload(pwd));
                ClientRequest req = new ClientRequest("POST", "{\"op\":\"AUTH\",\"password\":\"" + pwd + "\"}");
                ClientResponse resp = apiClient.send(req);

                if ("OK".equals(resp.getType()) && "ADMIN".equals(resp.getData())) {
                    openScene("MainView.fxml", "Annuaire — Administrateur"); // on commencera par Main; AdminView après
                    // plus tard: openScene("AdminView.fxml", "Annuaire — Administrateur")
                } else {
                    alert("Admin", "Mot de passe incorrect.", Alert.AlertType.ERROR);
                }
            } catch (Exception e) {
                alert("Connexion", "Erreur : " + e.getMessage(), Alert.AlertType.ERROR);
            }
    }

    // ——— utils ———

    private void openScene(String fxml, String title) {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fxml));
                Scene scene = new Scene(loader.load(), 1000, 680);
                scene.getStylesheets().add(
                        Objects.requireNonNull(
                                getClass().getResource("/com/example/clientcom/style.css")
                        ).toExternalForm()
                );
                Stage st = (Stage) serverField.getScene().getWindow();
                st.setTitle(title);
                st.setScene(scene);
                st.show();
            } catch (Exception ex) {
                alert("UI", "Chargement UI : " + ex.getMessage(), Alert.AlertType.ERROR);
                ex.printStackTrace(); // 👈 ajoute ça pour voir l’exception exacte
            }
        });
    }


    private void alert(String title, String msg, Alert.AlertType type) {
        Platform.runLater(() -> {
            Alert a = new Alert(type);
            a.setTitle(title);
            a.setHeaderText(null);
            a.setContentText(msg);
            a.showAndWait();
        });
    }

    public void updatePasswordField(KeyEvent keyEvent) {
        adminPasswordField.setText(adminPasswordViewField.getText());
    }

    public void updateupdatePasswordViewField(){
        adminPasswordViewField.setText(adminPasswordField.getText());
    }

    public void viewPass(MouseEvent mouseEvent) {
        if(viewPassword.isSelected()){
            adminPasswordField.setVisible(false);
            adminPasswordViewField.setVisible(true);
        }
        else{
            adminPasswordField.setVisible(true);
            adminPasswordViewField.setVisible(false);
        }
    }

    // payload facultatif (pour exemple)
    private record AuthPayload(String password) {}
}
