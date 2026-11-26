package fr.uga.iut2.genevent.vue;

import fr.uga.iut2.genevent.controleur.Controleur;
import fr.uga.iut2.genevent.modele.Evenement;
import fr.uga.iut2.genevent.modele.Participant;
import fr.uga.iut2.genevent.modele.TypeEvenement;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;

/**
 * La classe CLI est responsable des interactions avec l'utilisa·teur/trice en
 * mode texte.
 * <p>
 * C'est une classe qui n'est associée à aucun état : elle ne contient aucun
 * attribut d'instance.
 * <p>
 * Aucun méthode de cette classe n'est pas censée modifier ses paramètres,
 * c'est pourquoi les paramètres des méthodes sont tous marqués comme `final`.
 *
 */
public class CLI extends IHM {

    /**
     * Nombre maximum d'essais pour la lecture d'une saisie utilisa·teur/trice.
     */
    private static final int MAX_ESSAIS = 3;

    private final Controleur controleur;

    public CLI(final Controleur controleur) {
        this.controleur = controleur;
    }

    private enum Commande {

        QUITTER(0, "Quitter"),
        CREER_EVENEMENT(1, "Créer un nouvel événement"),
        LISTER_EVENEMENTS(2, "Lister les événements"),
        ;

        private final int code;
        private final String description;
        private static final Map<Integer, Commande> valueByCode = new HashMap<>();

        static {
            for (Commande cmd : Commande.values()) {
                Commande.valueByCode.put(cmd.code, cmd);
            }
        }

        public static Commande valueOfCode(final int code) {
            Commande result = Commande.valueByCode.get(code);
            if (result == null) {
                throw new IllegalArgumentException("Code invalide.");
            }
            return result;
        }

        private Commande(final int code, final String description) {
            this.code = code;
            this.description = description;
        }

        public String synopsis() {
            return this.code + " — " + this.description;
        }
    }

    private enum CommandeDetail {

        RETOUR(0, "Retour à l'accueil"),
        AJOUTER_PARTICIPANT(1, "Ajouter un participant"),
        GENERER_ROUNDS(2, "Générer les rounds"),
        SUPPRIMER(3, "Supprimer l'événement"),
        ;

        private final int code;
        private final String description;
        private static final Map<Integer, CommandeDetail> valueByCode = new HashMap<>();

        static {
            for (CommandeDetail cmd : CommandeDetail.values()) {
                CommandeDetail.valueByCode.put(cmd.code, cmd);
            }
        }

        public static CommandeDetail valueOfCode(final int code) {
            CommandeDetail result = CommandeDetail.valueByCode.get(code);
            if (result == null) {
                throw new IllegalArgumentException("Code invalide.");
            }
            return result;
        }

        private CommandeDetail(final int code, final String description) {
            this.code = code;
            this.description = description;
        }

        public String synopsis() {
            return this.code + " — " + this.description;
        }
    }

    private Commande dialogueSaisirCommande() {
        CLI.afficher("\n===== Speed Dating Manager =====");
        for (Commande cmd : Commande.values())
            CLI.afficher("  " + cmd.synopsis());
        CLI.afficher("================================");
        CLI.afficher("Saisir l'identifiant de l'action choisie :");
        return CLI.lireAvecErreurs(CLI::parseCommande);
    }

    private InfosNouvelEvenement dialogueSaisirNouvelEvenement() {
        CLI.afficher("== Saisie d'un nouvel événement ==");
        CLI.afficher("Titre :");
        String titre = CLI.lireAvecErreurs(CLI::parseChaine);
        CLI.afficher("Date (format ISO-8601, ex : 2026-09-15) :");
        LocalDate date = CLI.lireDate();
        CLI.afficher("Lieu :");
        String lieu = CLI.lireAvecErreurs(CLI::parseChaine);
        CLI.afficher("Durée en minutes :");
        int duree = CLI.lireAvecErreurs(CLI::parseEntierPositif);
        CLI.afficher("Participants max :");
        int max = CLI.lireAvecErreurs(CLI::parseEntierPositif);
        CLI.afficher("Type (0 = Tous ↔ Tous, 1 = Rotation Piliers) :");
        TypeEvenement type = CLI.lireAvecErreurs(CLI::parseTypeEvenement);
        return new InfosNouvelEvenement(
            titre, date, lieu, duree, type, max, 0.0, "", "",
            new ArrayList<>(), new ArrayList<>(), new ArrayList<>()
        );
    }

    private InfosParticipant dialogueSaisirParticipant(final Evenement evt) {
        CLI.afficher("== Ajout d'un participant ==");
        CLI.afficher("Nom :");
        String nom = CLI.lireAvecErreurs(CLI::parseChaine);
        Map<String, String> valeurs = new LinkedHashMap<>();
        for (fr.uga.iut2.genevent.modele.ChampPersonnalise cp : evt.getChampsPersonnalises()) {
            CLI.afficher(cp.getNom() + " :");
            valeurs.put(cp.getNom(), CLI.lireAvecErreurs(CLI::parseChaine));
        }
        return new InfosParticipant(nom, valeurs);
    }

    @Override
    public final void demarrerInteraction() {
        Commande cmd;
        do {
            cmd = dialogueSaisirCommande();
            switch (cmd) {
                case QUITTER:
                    CLI.afficher("Au revoir.");
                    break;
                case CREER_EVENEMENT:
                    this.controleur.demanderCreerEvenement();
                    break;
                case LISTER_EVENEMENTS:
                    this.controleur.naviguerAccueil();
                    break;
                default:
                    assert false : "Commande inconnue.";
            }
        } while (cmd != Commande.QUITTER);
    }

    @Override
    public final void informerUtilisateur(final String msg, final boolean succes) {
        CLI.afficher((succes ? "[OK]" : "[KO]") + " " + msg);
    }

    @Override
    public void afficherAccueil() {
        CLI.afficher("\n=== Événements enregistrés ===");
        if (this.controleur.getGenevent().getEvenements().isEmpty()) {
            CLI.afficher("  Aucun événement.");
        } else {
            for (Evenement e : this.controleur.getGenevent().getEvenements()) {
                String date = e.getDate() != null ? e.getDate().toString() : "date non définie";
                CLI.afficher("  - " + e.getTitre() + " (" + date + ")");
            }
        }
    }

    @Override
    public void saisirNouvelEvenement() {
        InfosNouvelEvenement infos = dialogueSaisirNouvelEvenement();
        this.controleur.creerEvenement(infos);
    }

    @Override
    public void afficherDetailEvenement(final Evenement evt) {
        CLI.afficher("\n=== " + evt.getTitre() + " ===");
        CLI.afficher("Date         : " + (evt.getDate() != null ? evt.getDate() : "—"));
        CLI.afficher("Lieu         : " + (evt.getLieu() != null ? evt.getLieu() : "—"));
        CLI.afficher("Durée        : " + evt.getDureeMinutes() + " min");
        CLI.afficher("Participants : " + evt.getParticipants().size() + "/" + evt.getNbParticipantsMax());
        for (Participant p : evt.getParticipants()) {
            CLI.afficher("  - " + p.getNom());
        }
        CLI.afficher("Rounds       : " + evt.getRounds().size());
        for (CommandeDetail cmd : CommandeDetail.values()) {
            CLI.afficher("  " + cmd.synopsis());
        }
        CLI.afficher("Saisir l'identifiant de l'action choisie :");
        CommandeDetail cmd = CLI.lireAvecErreurs(CLI::parseCommandeDetail);
        switch (cmd) {
            case RETOUR:
                this.controleur.naviguerAccueil();
                break;
            case AJOUTER_PARTICIPANT:
                this.controleur.demanderAjoutParticipant(evt);
                break;
            case GENERER_ROUNDS:
                this.controleur.genererRounds(evt);
                CLI.afficher("Rounds générés : " + evt.getRounds().size());
                this.controleur.ouvrirDetailEvenement(evt);
                break;
            case SUPPRIMER:
                this.controleur.demanderSuppression(evt);
                break;
            default:
                assert false : "Commande inconnue.";
        }
    }

    @Override
    public void saisirNouveauParticipant(final Evenement evt) {
        InfosParticipant infos = dialogueSaisirParticipant(evt);
        this.controleur.ajouterParticipant(evt, infos);
    }

    @Override
    public void demanderConfirmationSuppression(final Evenement evt) {
        CLI.afficher("Supprimer \"" + evt.getTitre() + "\" ? Saisir 'oui' pour confirmer :");
        Scanner in = new Scanner(System.in);
        String rep = in.nextLine().trim();
        if (rep.equalsIgnoreCase("oui")) {
            this.controleur.supprimerEvenement(evt);
        } else {
            CLI.afficher("Suppression annulée.");
            this.controleur.ouvrirDetailEvenement(evt);
        }
    }

    @Override
    public void saisirNouveauPilier(final Evenement evt) {
        throw new UnsupportedOperationException("Non implémenté dans la CLI.");
    }

    private static void afficher(final String msg) {
        System.out.println(msg);
        System.out.flush();
    }

    private static <T> T lireAvecErreurs(final Function<String, Optional<T>> parseFunction) {
        Optional<T> result = Optional.empty();
        Scanner in = new Scanner(System.in);
        for (int i = 0; i < CLI.MAX_ESSAIS && result.isEmpty(); i++) {
            String token = in.nextLine().trim();
            result = parseFunction.apply(token);
        }
        return result.orElseThrow(
            () -> new Error("Erreur de lecture (" + CLI.MAX_ESSAIS + " essais infructueux).")
        );
    }

    private static Optional<Commande> parseCommande(final String token) {
        try {
            int code = Integer.parseUnsignedInt(token);
            return Optional.of(Commande.valueOfCode(code));
        } catch (IllegalArgumentException ignored) {
            CLI.afficher("Choix non valide : merci d'entrer un identifiant existant.");
            return Optional.empty();
        }
    }

    private static Optional<CommandeDetail> parseCommandeDetail(final String token) {
        try {
            int code = Integer.parseUnsignedInt(token);
            return Optional.of(CommandeDetail.valueOfCode(code));
        } catch (IllegalArgumentException ignored) {
            CLI.afficher("Choix non valide : merci d'entrer un identifiant existant.");
            return Optional.empty();
        }
    }

    private static Optional<String> parseChaine(final String token) {
        if (token.isBlank()) {
            CLI.afficher("La valeur ne peut pas être vide.");
            return Optional.empty();
        }
        return Optional.of(token);
    }

    private static Optional<Integer> parseEntierPositif(final String token) {
        try {
            int val = Integer.parseInt(token);
            if (val <= 0) {
                CLI.afficher("La valeur doit être un entier strictement positif.");
                return Optional.empty();
            }
            return Optional.of(val);
        } catch (NumberFormatException ignored) {
            CLI.afficher("La valeur doit être un entier strictement positif.");
            return Optional.empty();
        }
    }

    private static Optional<TypeEvenement> parseTypeEvenement(final String token) {
        if (token.equals("0")) {
            return Optional.of(TypeEvenement.ROTATION_TOUS);
        } else if (token.equals("1")) {
            return Optional.of(TypeEvenement.ROTATION_PILIERS);
        } else {
            CLI.afficher("Saisir 0 (Tous ↔ Tous) ou 1 (Rotation Piliers).");
            return Optional.empty();
        }
    }

    private static LocalDate lireDate() {
        return CLI.lireAvecErreurs(CLI::parseDate);
    }

    private static Optional<LocalDate> parseDate(final String token) {
        try {
            return Optional.of(LocalDate.parse(token));
        } catch (DateTimeParseException ignored) {
            CLI.afficher("Date invalide. Format attendu : AAAA-MM-JJ (ex : 2026-09-15).");
            return Optional.empty();
        }
    }
}
