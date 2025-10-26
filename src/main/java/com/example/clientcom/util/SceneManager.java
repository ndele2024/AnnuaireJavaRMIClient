package com.example.clientcom.util;

import com.example.clientcom.HelloApplication;
import com.example.clientcom.model.ClientRequest;
import com.example.clientcom.model.ClientResponse;
import com.example.clientcom.model.Membre;
import com.example.clientcom.service.ApiClient;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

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
                stage.setMaximized(true);
                stage.show();

            } catch (Exception ex) {
                alert("Erreur UI", "Impossible de charger la scène : " + ex.getMessage(), Alert.AlertType.ERROR);
                //ex.printStackTrace();
            }
        });
    }

    public static void switchSceneWithData(Node anyNode, String fxml, String title, Consumer<Object> controllerConsumer) throws IOException {
        FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/com/example/clientcom/" + fxml));
        Stage stage = (Stage) anyNode.getScene().getWindow();
        Scene scene = new Scene(loader.load(), stage.getWidth(), stage.getHeight());
        Object controller = loader.getController();
        controllerConsumer.accept(controller);
        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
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

    public static void sendAndFill(ClientRequest req, Label statusLabel, Gson gson, TableView<Membre> table) {
        Type listType = new TypeToken<List<Map<String, Object>>>(){}.getType();
        try {
            ClientResponse resp = ApiClient.getInstance().send(req);
            if (!"OK".equals(resp.getType().toString())) {
                statusLabel.setText("Erreur: " + resp.getData());
                return;
            }
            List<Map<String,Object>> raw = gson.fromJson(resp.getData(), listType);
            List<Membre> list = new ArrayList<>();
            for (Map<String,Object> m : raw) {
                Membre p = new Membre();
                setStr(p.idProperty(),        m.get("id"));
                setStr(p.nomProperty(),       m.get("nom"));
                setStr(p.prenomProperty(),    m.get("prenom"));
                setStr(p.categorieProperty(), m.get("categorie"));
                setStr(p.emailProperty(),     m.get("email"));
                setStr(p.matriculeProperty(), m.get("matricule"));
                setStr(p.phoneProperty(),     m.get("phone"));
                setStr(p.domaineProperty(),   m.get("domaine"));
                Object r = m.get("rouge");
                p.rougeProperty().set( r instanceof Boolean ? (Boolean) r : false );

                // Si rouge → masque (respect de l'énoncé)
                if (p.rougeProperty().get()) {
                    if (p.nomProperty().get() == null) p.nomProperty().set("—");
                    if (p.prenomProperty().get() == null) p.prenomProperty().set("—");
                    p.matriculeProperty().set("");
                    p.categorieProperty().set("[liste rouge]");
                    p.emailProperty().set("");
                    p.phoneProperty().set("");
                    p.domaineProperty().set("");
                }
                list.add(p);
            }
            Platform.runLater(() -> {
                table.getItems().setAll(list);
                statusLabel.setText(list.isEmpty() ? "Aucun résultat." : list.size() + " résultat(s).");
            });
        } catch (Exception e) {
            statusLabel.setText("Erreur réseau : " + e.getMessage());
        }
    }

    private static void setStr(javafx.beans.property.StringProperty prop, Object v) {
        prop.set(v == null ? "" : String.valueOf(v));
    }
}

