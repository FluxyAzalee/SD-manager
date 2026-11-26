package fr.uga.iut2.genevent.vue;

import fr.uga.iut2.genevent.modele.ChampPersonnalise;
import fr.uga.iut2.genevent.modele.Charge;
import fr.uga.iut2.genevent.modele.Evenement;
import fr.uga.iut2.genevent.modele.RegleCompatibilite;
import fr.uga.iut2.genevent.modele.TypeEvenement;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;


public abstract class IHM {

    /**
     * Données saisies lors de la création d'un nouvel événement.
     */
    public static class InfosNouvelEvenement {
        public final String titre;
        public final LocalDate date;
        public final String lieu;
        public final int dureeMinutes;
        public final TypeEvenement type;
        public final int nbParticipantsMax;
        public final double prixParParticipant;
        public final String description;
        public final String notes;
        public final List<Charge> charges;
        public final List<ChampPersonnalise> champsPersonnalises;
        public final List<RegleCompatibilite> regles;

        public InfosNouvelEvenement(String titre, LocalDate date, String lieu, int dureeMinutes,
                TypeEvenement type, int nbParticipantsMax, double prixParParticipant,
                String description, String notes, List<Charge> charges,
                List<ChampPersonnalise> champsPersonnalises, List<RegleCompatibilite> regles) {
            this.titre = titre;
            this.date = date;
            this.lieu = lieu;
            this.dureeMinutes = dureeMinutes;
            this.type = type;
            this.nbParticipantsMax = nbParticipantsMax;
            this.prixParParticipant = prixParParticipant;
            this.description = description;
            this.notes = notes;
            this.charges = charges;
            this.champsPersonnalises = champsPersonnalises;
            this.regles = regles;
        }
    }

    /**
     * Données saisies lors de l'ajout ou de la modification d'un participant/pilier.
     */
    public static class InfosParticipant {
        public final String nom;
        public final Map<String, String> valeurs;

        public InfosParticipant(String nom, Map<String, String> valeurs) {
            this.nom = nom;
            this.valeurs = valeurs;
        }
    }

    /**
     * Données saisies lors de la mise à jour des infos générales d'un événement.
     */
    public static class InfosMajEvenement {
        public final String titre;
        public final LocalDate date;
        public final String lieu;
        public final int dureeMinutes;
        public final int nbParticipantsMax;
        public final double prixParParticipant;
        public final String description;
        public final String notes;

        public InfosMajEvenement(String titre, LocalDate date, String lieu, int dureeMinutes,
                int nbParticipantsMax, double prixParParticipant, String description, String notes) {
            this.titre = titre;
            this.date = date;
            this.lieu = lieu;
            this.dureeMinutes = dureeMinutes;
            this.nbParticipantsMax = nbParticipantsMax;
            this.prixParParticipant = prixParParticipant;
            this.description = description;
            this.notes = notes;
        }
    }

    /**
     * Rend actif l'interface Humain-machine.
     *
     * L'appel est bloquant : le contrôle est rendu à l'appelant une fois que
     * l'IHM est fermée.
     *
     */
    public abstract void demarrerInteraction();

    /**
     * Affiche un message d'information à l'attention de l'utilisa·teur/trice.
     *
     * @param msg Le message à afficher.
     *
     * @param succes true si le message informe d'une opération réussie, false
     *     sinon.
     */
    public abstract void informerUtilisateur(String msg, boolean succes);

    /**
     * Affiche l'écran d'accueil listant tous les événements.
     */
    public abstract void afficherAccueil();

    /**
     * Affiche le formulaire de création d'un nouvel événement.
     */
    public abstract void saisirNouvelEvenement();

    /**
     * Affiche l'écran de détail d'un événement existant.
     *
     * @param evt l'événement dont on veut afficher le détail.
     */
    public abstract void afficherDetailEvenement(Evenement evt);

    /**
     * Ouvre un dialogue de saisie pour ajouter un participant à l'événement.
     *
     * @param evt l'événement auquel le participant sera ajouté.
     */
    public abstract void saisirNouveauParticipant(Evenement evt);

    /**
     * Ouvre un dialogue de saisie pour ajouter un pilier à l'événement.
     *
     * @param evt l'événement auquel le pilier sera ajouté.
     */
    public abstract void saisirNouveauPilier(Evenement evt);

    /**
     * Demande une confirmation avant la suppression définitive de l'événement.
     *
     * @param evt l'événement dont la suppression est demandée.
     */
    public abstract void demanderConfirmationSuppression(Evenement evt);
}
