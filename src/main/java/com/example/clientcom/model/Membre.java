package com.example.clientcom.model;

import javafx.beans.property.*;

public class Membre {
    private final StringProperty id = new SimpleStringProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty prenom = new SimpleStringProperty();
    private final StringProperty categorie = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final StringProperty matricule = new SimpleStringProperty();
    private final StringProperty phone = new SimpleStringProperty();
    private final StringProperty domaine = new SimpleStringProperty();
    private final BooleanProperty rouge = new SimpleBooleanProperty(false);

    public StringProperty idProperty() { return matricule; }
    public StringProperty nomProperty() { return nom; }
    public StringProperty prenomProperty() { return prenom; }
    public StringProperty categorieProperty() { return categorie; }
    public StringProperty emailProperty() { return email; }
    public StringProperty matriculeProperty() { return matricule; }
    public StringProperty phoneProperty() { return phone; }
    public StringProperty domaineProperty() { return domaine; }
    public BooleanProperty rougeProperty() { return rouge; }

    // getters/setters simples (optionnel)
}
