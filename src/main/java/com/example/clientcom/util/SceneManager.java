package com.example.clientcom.util;

import com.example.clientcom.HelloApplication;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Control;
import javafx.stage.Stage;

import java.util.Objects;

public class SceneManager {

    /**
     * Remplace le contenu de la fenêtre actuelle (Stage) par un nouveau FXML.
     * @param control Un élément de la scène actuelle (ex: un bouton ou champ TextField)
     * @param fxml Nom du fichier FXML à charger
     * @param title Nouveau titre de la fenêtre
     */
    public static void switchScene(Control control, String fxml, String title) {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fxml));
                Scene scene = new Scene(loader.load(), 1000, 680);
                scene.getStylesheets().add(
                        Objects.requireNonNull(
                                SceneManager.class.getResource("/com/example/clientcom/style.css")
                        ).toExternalForm()
                );

                Stage stage = (Stage) control.getScene().getWindow();
                stage.setTitle(title);
                stage.setScene(scene);
                stage.show();

            } catch (Exception ex) {
                alert("Erreur UI", "Impossible de charger la scène : " + ex.getMessage(), Alert.AlertType.ERROR);
                //ex.printStackTrace();
            }
        });
    }

    public static void alert(String title, String msg, Alert.AlertType type) {
        Platform.runLater(() -> {
            Alert a = new Alert(type);
            a.setTitle(title);
            a.setHeaderText(null);
            a.setContentText(msg);
            a.showAndWait();
        });
    }
}

