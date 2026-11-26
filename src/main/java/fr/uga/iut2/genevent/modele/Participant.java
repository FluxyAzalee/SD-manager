package fr.uga.iut2.genevent.modele;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Participant implements Serializable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private String nom;
    private Map<String, String> valeurs;

    public Participant(String nom) {
        this.id = UUID.randomUUID();
        this.nom = nom;
        this.valeurs = new HashMap<>();
    }

    public UUID getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Map<String, String> getValeurs() {
        return valeurs;
    }

    @Override
    public String toString() {
        return nom;
    }
}