package fr.uga.iut2.genevent.modele;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Round implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int numero;
    private final List<Rencontre> rencontres;

    public Round(int numero) {
        this.numero = numero;
        this.rencontres = new ArrayList<>();
    }

    public int getNumero() {
        return numero;
    }

    public List<Rencontre> getRencontres() {
        return rencontres;
    }
}