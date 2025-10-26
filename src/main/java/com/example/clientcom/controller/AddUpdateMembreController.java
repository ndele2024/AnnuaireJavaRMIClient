package com.example.clientcom.controller;

import com.example.clientcom.model.ClientRequest;
import com.example.clientcom.model.ClientResponse;
import com.example.clientcom.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import com.example.clientcom.model.Membre;
import com.example.clientcom.service.ApiClient;

public class AddUpdateMembreController {

    @FXML private TextField nameField;
    @FXML private TextField firstNameField;
    @FXML private ComboBox<String> categoryComboForm;
    @FXML private TextField matriculeField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField domainField;
    @FXML private Label errorLabelForm;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private Membre membre; // null = ajout, sinon modification

    @FXML
    public void initialize() {
        // Par défaut, champ matricule désactivé
        matriculeField.setDisable(true);

        // Gestion dynamique du champ matricule selon la catégorie
        categoryComboForm.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) return;
            if (newVal.equals("Étudiant")) {
                matriculeField.setDisable(false);
                phoneField.setDisable(true);
                phoneField.clear();
            } else {
                matriculeField.setDisable(true);
                matriculeField.clear();
                phoneField.setDisable(false);
            }
        });
    }

    /** Appelé quand on veut modifier un membre existant */
    public void setMembre(Membre membre) {
        this.membre = membre;
        if (membre != null) {
            nameField.setText(membre.nomProperty().get());
            firstNameField.setText(membre.prenomProperty().get());
            categoryComboForm.setValue(membre.categorieProperty().get());
            matriculeField.setText(membre.matriculeProperty().get());
            emailField.setText(membre.emailProperty().get());
            phoneField.setText(membre.phoneProperty().get());
            domainField.setText(membre.domaineProperty().get());
        }
    }

    @FXML
    private void onSave() {
        errorLabelForm.setText("");

        // Validation simple
        if (nameField.getText().isBlank() || firstNameField.getText().isBlank() ||
                categoryComboForm.getValue() == null || emailField.getText().isBlank()) {
            errorLabelForm.setText("Veuillez remplir tous les champs obligatoires !");
            return;
        }

        // Construction de l'objet membre
        Membre m = new Membre();
        m.nomProperty().set(nameField.getText());
        m.prenomProperty().set(firstNameField.getText());
        m.categorieProperty().set(categoryComboForm.getValue());
        m.emailProperty().set(emailField.getText());
        m.phoneProperty().set(phoneField.getText());
        m.matriculeProperty().set(matriculeField.getText());
        m.domaineProperty().set(domainField.getText());

        try {
            ClientRequest request;
            if (membre == null) {
                request = ApiClient.getInstance().postAdd(m);
            } else {
                m.idProperty().set(membre.idProperty().get());
                request = ApiClient.getInstance().putUpdate(m);
            }

            ClientResponse response = ApiClient.getInstance().send(request);

            if (response.getType().toString().equals("OK")) {
                String msg = "Le membre a été " + (membre == null ? "ajouté" : "modifié") + " avec succès !";
                SceneManager.alert("Succès", msg, Alert.AlertType.INFORMATION);
                clearForm();
            } else {
                errorLabelForm.setText("Erreur : impossible d’enregistrer le membre.");
            }
        } catch (Exception e) {
            errorLabelForm.setText("Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void onCancel() {
        clearForm();
    }

    private void clearForm() {
        nameField.clear();
        firstNameField.clear();
        categoryComboForm.setValue(null);
        matriculeField.clear();
        emailField.clear();
        phoneField.clear();
        domainField.clear();
        errorLabelForm.setText("");
        membre = null;
    }

    @FXML
    private void onBack() {
        SceneManager.switchScene(nameField, "AdminHomeView.fxml", "Annuaire — Administrateur");
    }
}
