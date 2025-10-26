package com.example.clientcom;

import com.example.clientcom.model.ClientRequest;
import com.example.clientcom.service.ApiClient;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.text.Font;

import java.io.IOException;
import java.util.Objects;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {

        Font font = Font.loadFont(getClass().getResourceAsStream("/fonts/Nunito-Regular.ttf"), 14);
        if (font != null) {
            System.out.println("Nom interne de la police : " + font.getName());
        } else {
            System.out.println("Police NON chargée !");
        }

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("LoginView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        // Ajouter le CSS global
        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/com/example/clientcom/style.css")).toExternalForm()
        );

        stage.setOnCloseRequest(e -> {
            try {
                if(!ApiClient.getIsConnect()) {
                    onDisconnect();
                    ApiClient.getInstance().close();
                    System.out.println("Connexion fermée.");
                }
            } catch (Exception ex) {
                System.out.println(ex.getMessage());
            }
        });
        stage.setTitle("Annuaire Uqtr");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public void onDisconnect() {
        try {
            ClientRequest request = ApiClient.getInstance().postQuit();
            ApiClient.getInstance().send(request);
        } catch (IOException e) {
            System.out.println("Erreur: Deconnexion impossible");
        }

    }

    public static void main(String[] args) {
        launch();
    }
}