package com.example.clientcom.controller;

import com.example.clientcom.rmiServive.RmiMembreService;
import entity.Membre;
import rmi.IRmiMembreService;
import com.example.clientcom.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;

import java.rmi.RemoteException;

public class MainController {

    @FXML private TextField searchField, domaineField;
    @FXML private ChoiceBox<String> categorieChoice;
    @FXML private TableView<Membre> table;
    @FXML private TableColumn<Membre,String> colId, colNom, colPrenom, colCategorie, colEmail, colMatricule, colPhone, colDomaine;
    @FXML private Label statusLabel;

    private final IRmiMembreService rmiMembreService = RmiMembreService.getInstance().getRmiMembreService();

    @FXML
    public void initialize() {
        categorieChoice.getItems().addAll("PROFESSEUR", "ETUDIANT", "AUXILLIAIRE");
        categorieChoice.getSelectionModel().selectFirst();

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colDomaine.setCellValueFactory(new PropertyValueFactory<>("domaine"));

        // style "liste rouge" : n'affiche que Nom/Prénom, grise la ligne
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Membre item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else if (item.isRouge()) {
                    setStyle("-fx-background-color: #ffecec; -fx-text-fill: #f50606;");
                } else {
                    setStyle("");
                }
            }
        });

        try {
            SceneManager.sendAndFill(rmiMembreService.findMembre(""), statusLabel, table);
        } catch (RemoteException e) {
            SceneManager.alert("Annuaire", "Impossible de se connecter au serveur.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onSearch() throws RemoteException { // GET FIND
        String text = safe(searchField.getText());
        SceneManager.sendAndFill(rmiMembreService.findMembre(text), statusLabel, table);
    }

    @FXML
    private void onSearchByCategorie() throws RemoteException { // GET CAT
        String cat = categorieChoice.getValue();
        SceneManager.sendAndFill(rmiMembreService.getByCategorie(cat), statusLabel, table);
    }

    @FXML
    private void onSearchByDomaine() throws RemoteException { // GET DOMAIN (prof uniquement côté serveur)
        String d = safe(domaineField.getText());
        SceneManager.sendAndFill(rmiMembreService.getByBomaine(d), statusLabel, table);
    }


    private String safe(String s) { return (s == null) ? "" : s.trim().replace("\"","\\\""); }

    public void onDisconnect() {

            SceneManager.switchScene(searchField, "LoginView.fxml", "Annuaire Uqtr");
    }

    @FXML
    public void onGoSearch(KeyEvent keyEvent) throws RemoteException {
        if (keyEvent.getCode().getCode() == 10){
            onSearch();
        }
    }

    @FXML
    public void onGetDomain(KeyEvent keyEvent) throws RemoteException {
        if (keyEvent.getCode().getCode() == 10){
            onSearchByDomaine();
        }
    }

}
