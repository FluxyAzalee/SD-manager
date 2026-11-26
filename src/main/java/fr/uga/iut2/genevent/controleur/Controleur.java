package fr.uga.iut2.genevent.controleur;

import fr.uga.iut2.genevent.modele.Charge;
import fr.uga.iut2.genevent.modele.Evenement;
import fr.uga.iut2.genevent.modele.GenEvent;
import fr.uga.iut2.genevent.modele.Participant;
import fr.uga.iut2.genevent.modele.RegleCompatibilite;
import fr.uga.iut2.genevent.util.GenerateurRounds;
import fr.uga.iut2.genevent.util.Persisteur;
import fr.uga.iut2.genevent.vue.CLI;
import fr.uga.iut2.genevent.vue.IHM;
import fr.uga.iut2.genevent.vue.JavaFXGUI;

import java.io.IOException;
import java.util.List;

/**
 * Contrôleur principal de l'application.
 * <p>
 * Médiateur entre le modèle ({@link GenEvent}) et l'interface humain-machine ({@link IHM}).
 * Les contrôleurs FXML appellent ses méthodes pour toute opération métier (créer, sauvegarder,
 * supprimer, naviguer…) ; le contrôleur délègue ensuite à l'IHM pour les mises à jour visuelles.
 */
public class Controleur {

    private final GenEvent genevent;
    private final IHM ihm;

    public Controleur(GenEvent genevent) {
        this.genevent = genevent;
        this.ihm = new JavaFXGUI(this, genevent); // ou CLI(this)
    }

    public GenEvent getGenevent() {
        return genevent;
    }

    public void demarrer() {
        this.ihm.demarrerInteraction();
    }

    public void naviguerAccueil() {
        this.ihm.afficherAccueil();
    }

    public void demanderCreerEvenement() {
        this.ihm.saisirNouvelEvenement();
    }

    public void ouvrirDetailEvenement(Evenement evt) {
        this.ihm.afficherDetailEvenement(evt);
    }

    public void demanderAjoutParticipant(Evenement evt) {
        this.ihm.saisirNouveauParticipant(evt);
    }

    public void demanderAjoutPilier(Evenement evt) {
        this.ihm.saisirNouveauPilier(evt);
    }

    public void demanderSuppression(Evenement evt) {
        this.ihm.demanderConfirmationSuppression(evt);
    }


    /**
     * Crée un nouvel événement à partir des données saisies, l'enregistre dans le
     * modèle, sauvegarde et navigue vers l'accueil.
     */
    public void creerEvenement(IHM.InfosNouvelEvenement infos) {
        Evenement evt = new Evenement(infos.titre);
        evt.setDate(infos.date);
        evt.setLieu(infos.lieu);
        evt.setDureeMinutes(infos.dureeMinutes);
        evt.setType(infos.type);
        evt.setNbParticipantsMax(infos.nbParticipantsMax);
        evt.setPrixParParticipant(infos.prixParParticipant);
        evt.setDescription(infos.description);
        evt.setNotes(infos.notes);
        evt.getCharges().addAll(infos.charges);
        evt.getChampsPersonnalises().addAll(infos.champsPersonnalises);
        evt.getRegles().addAll(infos.regles);
        this.genevent.ajouterEvenement(evt);
        sauvegarder();
        this.ihm.afficherAccueil();
    }

    /**
     * Met à jour les informations générales d'un événement existant et sauvegarde.
     */
    public void sauvegarderInfosEvenement(Evenement evt, IHM.InfosMajEvenement infos) {
        evt.setTitre(infos.titre);
        evt.setDate(infos.date);
        evt.setLieu(infos.lieu);
        evt.setDureeMinutes(infos.dureeMinutes);
        evt.setNbParticipantsMax(infos.nbParticipantsMax);
        evt.setPrixParParticipant(infos.prixParParticipant);
        evt.setDescription(infos.description);
        evt.setNotes(infos.notes);
        sauvegarder();
    }

    /**
     * Ajoute un participant à l'événement, sauvegarde et rafraîchit la vue détail.
     */
    public void ajouterParticipant(Evenement evt, IHM.InfosParticipant infos) {
        Participant p = new Participant(infos.nom);
        infos.valeurs.forEach((k, v) -> p.getValeurs().put(k, v));
        evt.getParticipants().add(p);
        sauvegarder();
    }

    /**
     * Ajoute un pilier à l'événement, sauvegarde et rafraîchit la vue détail.
     */
    public void ajouterPilier(Evenement evt, IHM.InfosParticipant infos) {
        Participant p = new Participant(infos.nom);
        infos.valeurs.forEach((k, v) -> p.getValeurs().put(k, v));
        evt.getPiliers().add(p);
        sauvegarder();
    }

    /**
     * Retire un participant de l'événement et sauvegarde.
     */
    public void supprimerParticipant(Evenement evt, Participant p) {
        evt.getParticipants().remove(p);
        sauvegarder();
    }

    /**
     * Retire un pilier de l'événement et sauvegarde.
     */
    public void supprimerPilier(Evenement evt, Participant p) {
        evt.getPiliers().remove(p);
        sauvegarder();
    }

    public void sauvegarderCharges(Evenement evt, List<Charge> charges) {
        evt.getCharges().clear();
        evt.getCharges().addAll(charges);
        sauvegarder();
    }

    public void sauvegarderRegles(Evenement evt, List<RegleCompatibilite> regles) {
        evt.getRegles().clear();
        evt.getRegles().addAll(regles);
        sauvegarder();
    }

    /**
     * Génère les rounds de l'événement et sauvegarde.
     */
    public void genererRounds(Evenement evt) {
        evt.setRounds(GenerateurRounds.generer(evt));
        sauvegarder();
    }

    /**
     * Supprime définitivement l'événement, sauvegarde et navigue vers l'accueil.
     */
    public void supprimerEvenement(Evenement evt) {
        this.genevent.supprimerEvenement(evt);
        sauvegarder();
        this.ihm.afficherAccueil();
    }

    /**
     * Persiste l'état courant sur disque.
     *
     * @throws RuntimeException si la sauvegarde échoue (wrapping de {@link IOException}).
     */
    public void sauvegarder() {
        try {
            Persisteur.sauverEtat(this.genevent);
        } catch (IOException e) {
            throw new RuntimeException("Erreur de sauvegarde : " + e.getMessage(), e);
        }
    }
}
