package com.example.clientcom;

import com.example.clientcom.dto.ClientRequest;
import com.example.clientcom.dto.ClientResponse;
import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Objects;

public class LoginController {

    @FXML private TextField serverField;
    @FXML private PasswordField adminPasswordField;

    private final Gson gson = new Gson();

    @FXML
    public void initialize() {
        serverField.setText("localhost:5000");
    }

    @FXML
    private void onUserConnect() {
        runBg(() -> {
            try {
                ApiClient.connect(serverField.getText());
                openScene("MainView.fxml", "Annuaire — Utilisateur");
            } catch (Exception e) {
                alert("Connexion", "Impossible de se connecter : " + e.getMessage(), Alert.AlertType.ERROR);
            }
        });
    }

    @FXML
    private void onAdminConnect() {
        String pwd = adminPasswordField.getText();
        runBg(() -> {
            try {
                ApiClient.connect(serverField.getText());
                // Auth admin
                String payload = gson.toJson(new AuthPayload(pwd));
                ClientRequest req = new ClientRequest("POST", "{\"op\":\"AUTH\",\"password\":\"" + pwd + "\"}");
                ClientResponse resp = ApiClient.get().send(req);

                if ("OK".equals(resp.getStatus()) && "ADMIN".equals(resp.getData())) {
                    openScene("MainView.fxml", "Annuaire — Administrateur"); // on commencera par Main; AdminView après
                    // plus tard: openScene("AdminView.fxml", "Annuaire — Administrateur")
                } else {
                    alert("Admin", "Mot de passe incorrect.", Alert.AlertType.ERROR);
                }
            } catch (Exception e) {
                alert("Connexion", "Erreur : " + e.getMessage(), Alert.AlertType.ERROR);
            }
        });
    }

    // ——— utils ———
    private void runBg(Runnable r) { new Thread(r).start(); }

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

    // payload facultatif (pour exemple)
    private record AuthPayload(String password) {}
}
