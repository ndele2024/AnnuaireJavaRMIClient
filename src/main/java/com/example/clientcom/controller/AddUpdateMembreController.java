package com.example.clientcom.controller;

import com.example.clientcom.rmiServive.RmiMembreService;
import dto.MembreDto;
import entity.Categorie;
import entity.Membre;
import rmi.IRmiMembreService;
import com.example.clientcom.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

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
    private final IRmiMembreService rmiMembreService = RmiMembreService.getInstance().getRmiMembreService();

    @FXML
    public void initialize() {
        // Par défaut, champ matricule désactivé
        matriculeField.setDisable(true);

        // Gestion dynamique du champ matricule selon la catégorie
        categoryComboForm.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) return;
            if (newVal.equals("Etudiant")) {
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
            nameField.setText(membre.getNom());
            firstNameField.setText(membre.getPrenom());
            categoryComboForm.setValue(membre.getCategorie().toString());
            matriculeField.setText(membre.getMatricule());
            emailField.setText(membre.getEmail());
            phoneField.setText(membre.getPhone());
            domainField.setText(membre.getDomaine());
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
        MembreDto m = new MembreDto();
        m.setNom(nameField.getText());
        m.setPrenom(firstNameField.getText());
        m.setCategorie(Categorie.valueOf(categoryComboForm.getValue().toUpperCase()));
        m.setEmail(emailField.getText());
        m.setPhone(phoneField.getText());
        m.setMatricule(matriculeField.getText());
        m.setDomaine(domainField.getText());
        boolean result = false;
        try {
            if (membre == null) {
                result = rmiMembreService.addMembre(m);
            } else {
                result = rmiMembreService.updateMembre(m, membre.getId());
            }

            if (result) {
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
