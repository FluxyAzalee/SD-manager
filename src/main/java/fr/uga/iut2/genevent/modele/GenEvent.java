package fr.uga.iut2.genevent.modele;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GenEvent implements Serializable {

    private static final long serialVersionUID = 1L;  // nécessaire pour la sérialisation

    private List<Evenement> evenements; // association d'évents

    public GenEvent() {
        this.evenements = new ArrayList<>();
    }

    public List<Evenement> getEvenements() {
        return evenements;
    }

    public void ajouterEvenement(Evenement evenement) {
        evenements.add(evenement);
    }

    public void supprimerEvenement(Evenement evenement) {
        evenements.remove(evenement);
    }
}
