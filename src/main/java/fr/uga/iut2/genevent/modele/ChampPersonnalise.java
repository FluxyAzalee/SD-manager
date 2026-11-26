package fr.uga.iut2.genevent.modele;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ChampPersonnalise implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nom;
    private TypeChamp type;
    private List<String> options;

    public ChampPersonnalise(String nom, TypeChamp type) {
        this.nom = nom;
        this.type = type;
        this.options = new ArrayList<>();
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public TypeChamp getType() {
        return type;
    }

    public void setType(TypeChamp type) {
        this.type = type;
    }

    public List<String> getOptions() {
        return options;
    }

    @Override
    public String toString() {
        return nom;
    }
}
