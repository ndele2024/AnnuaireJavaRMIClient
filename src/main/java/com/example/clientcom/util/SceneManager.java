package com.example.clientcom.util;

import com.example.clientcom.HelloApplication;

import entity.Membre;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.util.List;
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
                //Scene scene = new Scene(loader.load(), 1000, 680);
                Stage stage = (Stage) control.getScene().getWindow();
                Scene scene = new Scene(loader.load(), stage.getWidth(), stage.getHeight());
                scene.getStylesheets().add(
                        Objects.requireNonNull(
                                SceneManager.class.getResource("/com/example/clientcom/style.css")
                        ).toExternalForm()
                );

                //Stage stage = (Stage) control.getScene().getWindow();
                stage.setTitle(title);
                stage.setScene(scene);
                stage.setMaximized(true);
                stage.show();

            } catch (Exception ex) {
                alert("Erreur UI", "Impossible de charger la scène : " + ex.getMessage(), Alert.AlertType.ERROR);
                //ex.printStackTrace();
            }
        });
    }

    /*public static void switchSceneWithData(Node anyNode, String fxml, String title, Consumer<Object> controllerConsumer) throws IOException {
        FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/com/example/clientcom/" + fxml));
        Stage stage = (Stage) anyNode.getScene().getWindow();
        Scene scene = new Scene(loader.load(), stage.getWidth(), stage.getHeight());
        scene.getStylesheets().add(
                Objects.requireNonNull(
                        SceneManager.class.getResource("/com/example/clientcom/style.css")
                ).toExternalForm()
        );
        Object controller = loader.getController();
        controllerConsumer.accept(controller);
        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
    }*/

    public static void alert(String title, String msg, Alert.AlertType type) {
        Platform.runLater(() -> {
            Alert a = new Alert(type);
            a.setTitle(title);
            a.setHeaderText(null);
            a.setContentText(msg);
            a.showAndWait();
        });
    }

    public static void sendAndFill(List<Membre> list, Label statusLabel, TableView<Membre> table) {

            Platform.runLater(() -> {
                table.getItems().setAll(list);
                statusLabel.setText(list.isEmpty() ? "Aucun résultat." : list.size() + " résultat(s).");
            });
    }

}

