package com.iset.mobileproject.models;

import java.util.List;

public class Enfant {

    private long id;
    private String nom;
    private String prenom;
    private float age;
    private  float poid;
    private float taille ;
    private float longueur;
    private List<Vaccin> listeVaccin;

    public Enfant(long id, String nom, String prenom, float age, float poid, float taille, float longueur) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
        this.poid = poid;
        this.taille = taille;
        this.longueur = longueur;
        this.listeVaccin = null; // or new ArrayList<>()
    }
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public float getAge() { return age; }
    public void setAge(float age) { this.age = age; }

    public float getPoid() { return poid; }
    public void setPoid(float poid) { this.poid = poid; }

    public float getTaille() { return taille; }
    public void setTaille(float taille) { this.taille = taille; }

    public float getLongueur() { return longueur; }
    public void setLongueur(float longueur) { this.longueur = longueur; }

    public List<Vaccin> getListeVaccin() { return listeVaccin; }
    public void setListeVaccin(List<Vaccin> listeVaccin) { this.listeVaccin = listeVaccin;}
    @Override
    public String toString() {
        return nom + " - " + age + " ans";
    }
}