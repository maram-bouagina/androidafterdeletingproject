package com.iset.mobileproject.models;

import java.io.Serializable;

public class Vaccin  implements Serializable {
    private static final long serialVersionUID = 1L;
    private long id;
    private String nom_v;
    private String etat;
    private int nbFoisMustHave;
    private int nbFoisVacciné;
    private String date;


    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNom_v() { return nom_v; }
    public void setNom_v(String nom_v) { this.nom_v = nom_v; }

    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }

    public int getNbFoisMustHave() { return nbFoisMustHave; }
    public void setNbFoisMustHave(int nbFoisMustHave) { this.nbFoisMustHave = nbFoisMustHave; }

    public int getNbFoisVacciné() { return nbFoisVacciné; }
    public void setNbFoisVacciné(int nbFoisVacciné) { this.nbFoisVacciné = nbFoisVacciné; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    @Override
    public String toString() {
        return nom_v + " (" + nbFoisVacciné + "/" + nbFoisMustHave + ") - " + (date == null ? "" : date);
    }
}
