package fr.uga.iut2.genevent.controleur;

import fr.uga.iut2.genevent.modele.GenEvent;

/**
 * Classe de base pour tous les contrôleurs de vues FXML.
 * <p>
 * Les deux champs protégés ({@link #controleur} et {@link #genevent}) sont injectés
 * par {@link fr.uga.iut2.genevent.vue.GestionnaireScenes} via {@link #setContext}.
 */
public abstract class ControleurBase {

    protected Controleur controleur;
    protected GenEvent genevent;

    /**
     * Injecte le contrôleur principal et le modèle
     */
    public void setContext(Controleur controleur, GenEvent genevent) {
        this.controleur = controleur;
        this.genevent = genevent;
    }

    /**
     * Méthode optionnelle appelée après l'injection du contexte pour éviter erreur.
     */
    public void initialiser() {};
}
