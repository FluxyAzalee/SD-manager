package fr.uga.iut2.genevent.modele;

import java.io.Serializable;

public class Charge implements Serializable {
    private static final long serialVersionUID = 1L;

    private String libelle;
    private double montant;

    public Charge(String libelle, double montant) {
        this.libelle = libelle;
        this.montant = montant;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public double getMontant() {
        return montant;
    }
    public void setMontant(double montant) {
        this.montant = montant;
    }

    @Override
    public String toString() {
        return montant > 0 ? libelle + " (" + String.format("%.2f", montant) + " €)" : libelle;
    }
}
