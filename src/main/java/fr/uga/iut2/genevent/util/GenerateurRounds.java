package fr.uga.iut2.genevent.util;

import fr.uga.iut2.genevent.modele.Evenement;
import fr.uga.iut2.genevent.modele.ModeComparaison;
import fr.uga.iut2.genevent.modele.Participant;
import fr.uga.iut2.genevent.modele.RegleCompatibilite;
import fr.uga.iut2.genevent.modele.Rencontre;
import fr.uga.iut2.genevent.modele.Round;
import fr.uga.iut2.genevent.modele.TypeEvenement;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe utilitaire pour générer les rounds d'un événement.
 */
public class GenerateurRounds {

    private GenerateurRounds() {}

    /**
     * Génère les rounds pour un événement donné.
     *
     * @param evenement l'événement pour lequel générer les rounds
     * @return une liste de rounds générés
     */
    public static List<Round> generer(Evenement evenement) {
        List<Round> brut;
        if (evenement.getType() == TypeEvenement.ROTATION_TOUS) {
            brut = genererRotationTous(evenement);
        } else {
            brut = genererRotationPiliers(evenement);
        }
        List<Round> resultat = new ArrayList<>();
        int num = 1;
        for (Round r : brut) {
            if (!r.getRencontres().isEmpty()) {
                Round renumerote = new Round(num++);
                renumerote.getRencontres().addAll(r.getRencontres());
                resultat.add(renumerote);
            }
        }
        return resultat;
    }

    /**
     * Génère les rounds pour un événement de type ROTATION_TOUS.
     * @param evenement
     * @return liste des rounds tous
     */
    private static List<Round> genererRotationTous(Evenement evenement) {
        List<Participant> participants = evenement.getParticipants();
        if (participants.size() < 2) return new ArrayList<>();

        List<int[]> paires = new ArrayList<>();
        for (int i = 0; i < participants.size(); i++) {
            for (int j = i + 1; j < participants.size(); j++) {
                if (sontCompatibles(participants.get(i), participants.get(j), evenement.getRegles())) {
                    paires.add(new int[]{i, j});
                }
            }
        }

        if (paires.isEmpty()) return new ArrayList<>();

        List<Round> resultat = new ArrayList<>();
        boolean[] traite = new boolean[paires.size()];
        int restant = paires.size();
        int numRound = 1;

        while (restant > 0) {
            Round round = new Round(numRound++);
            boolean[] utilise = new boolean[participants.size()];
            for (int k = 0; k < paires.size(); k++) {
                if (traite[k]) continue;
                int i = paires.get(k)[0];
                int j = paires.get(k)[1];
                if (!utilise[i] && !utilise[j]) {
                    round.getRencontres().add(new Rencontre(participants.get(i), participants.get(j)));
                    utilise[i] = true;
                    utilise[j] = true;
                    traite[k] = true;
                    restant--;
                }
            }
            resultat.add(round);
        }
        return resultat;
    }

    /**
     * Génère les rounds pour un événement de type ROTATION_PILIERS.
     * @param evenement
     * @return liste des rounds pilliers
     */
    private static List<Round> genererRotationPiliers(Evenement evenement) {
        List<Participant> piliers = evenement.getPiliers();
        List<Participant> participants = evenement.getParticipants();
        if (piliers.isEmpty() || participants.isEmpty()) return new ArrayList<>();

        List<Round> resultat = new ArrayList<>();
        for (int r = 0; r < participants.size(); r++) {
            Round round = new Round(r + 1);
            for (int j = 0; j < piliers.size(); j++) {
                Participant p1 = piliers.get(j);
                Participant p2 = participants.get((j + r) % participants.size());
                if (sontCompatibles(p1, p2, evenement.getRegles())) {
                    round.getRencontres().add(new Rencontre(p1, p2));
                }
            }
            resultat.add(round);
        }
        return resultat;
    }

    public static boolean sontCompatibles(Participant p1, Participant p2, List<RegleCompatibilite> regles) {
        for (RegleCompatibilite regle : regles) {
            if (!satisfait(p1, p2, regle))
                return false;
        }

        return true;
    }

    /**
     * Vérifie si deux participants satisfont une règle de compatibilité donnée.
     * @param p1
     * @param p2
     * @param regle
     * @return si les deux participant sont compatibles à une régle
     */
    private static boolean satisfait(Participant p1, Participant p2, RegleCompatibilite regle) {
        String v1 = p1.getValeurs().getOrDefault(regle.getNomChamp(), "");
        String v2 = regle.getModeComparaison() == ModeComparaison.CHAMP ? p2.getValeurs().getOrDefault(regle.getCible(), "") : regle.getCible();
        switch (regle.getOperateur()) {
            case EGAL:      return v1.equals(v2);
            case DIFFERENT: return !v1.equals(v2);
            case INFERIEUR: return comparerNumerique(v1, v2) < 0;
            case SUPERIEUR: return comparerNumerique(v1, v2) > 0;
            default:        return false;
        }
    }

    private static int comparerNumerique(String a, String b) {
        try {
            return Double.compare(Double.parseDouble(a), Double.parseDouble(b));
        } catch (NumberFormatException e) {
            return a.compareTo(b);
        }
    }
}
