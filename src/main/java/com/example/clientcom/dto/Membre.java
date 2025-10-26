package com.example.clientcom.dto;

public class Membre {
    private String id;
    private String nom;
    private String prenom;
    private String categorie;
    private String matricule;
    private String email;
    private String phone;
    private String domaine;
    private boolean isRouge;

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getDomaine() { return domaine; }
    public void setDomaine(String domaine) { this.domaine = domaine; }
    public boolean isRouge() {
        return isRouge;
    }

    public void setRouge(boolean rouge) {
        isRouge = rouge;
    }
}
