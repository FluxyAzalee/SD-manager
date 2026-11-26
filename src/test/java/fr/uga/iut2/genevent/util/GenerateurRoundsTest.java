package fr.uga.iut2.genevent.util;

import fr.uga.iut2.genevent.modele.Evenement;
import fr.uga.iut2.genevent.modele.ModeComparaison;
import fr.uga.iut2.genevent.modele.OperateurRegle;
import fr.uga.iut2.genevent.modele.Participant;
import fr.uga.iut2.genevent.modele.RegleCompatibilite;
import fr.uga.iut2.genevent.modele.Round;
import fr.uga.iut2.genevent.modele.TypeEvenement;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GenerateurRoundsTest {

    // ROTATION_TOUS

    @Test
    void moinsDe2Participants_retourneListeVide() {
        Evenement evt = new Evenement("Test");
        evt.setType(TypeEvenement.ROTATION_TOUS);
        evt.getParticipants().add(new Participant("Alice"));

        assertTrue(GenerateurRounds.generer(evt).isEmpty());
    }

    @Test
    void deuxParticipants_produitUnRoundUneRencontre() {
        Evenement evt = new Evenement("Test");
        evt.setType(TypeEvenement.ROTATION_TOUS);
        evt.getParticipants().add(new Participant("Alice"));
        evt.getParticipants().add(new Participant("Bob"));

        List<Round> rounds = GenerateurRounds.generer(evt);

        assertEquals(1, rounds.size());
        assertEquals(1, rounds.get(0).getRencontres().size());
    }

    @Test
    void quatreParticipants_produitTroisRounds() {
        Evenement evt = new Evenement("Test");
        evt.setType(TypeEvenement.ROTATION_TOUS);
        evt.getParticipants().add(new Participant("A"));
        evt.getParticipants().add(new Participant("B"));
        evt.getParticipants().add(new Participant("C"));
        evt.getParticipants().add(new Participant("D"));

        List<Round> rounds = GenerateurRounds.generer(evt);

        assertEquals(3, rounds.size());
        for (Round r : rounds) {
            assertEquals(2, r.getRencontres().size());
        }
    }

    @Test
    void rounds_numerotesDepuisUn() {
        Evenement evt = new Evenement("Test");
        evt.setType(TypeEvenement.ROTATION_TOUS);
        evt.getParticipants().add(new Participant("A"));
        evt.getParticipants().add(new Participant("B"));
        evt.getParticipants().add(new Participant("C"));

        List<Round> rounds = GenerateurRounds.generer(evt);

        for (int i = 0; i < rounds.size(); i++)
            assertEquals(i + 1, rounds.get(i).getNumero());
    }

    @Test
    void regleIncompatible_exclutLesPaires() {
        Evenement evt = new Evenement("Test");
        evt.setType(TypeEvenement.ROTATION_TOUS);
        Participant alice = new Participant("Alice");
        alice.getValeurs().put("club", "A");
        Participant bob = new Participant("Bob");
        bob.getValeurs().put("club", "A");
        Participant charlie = new Participant("Charlie");
        charlie.getValeurs().put("club", "B");
        evt.getParticipants().add(alice);
        evt.getParticipants().add(bob);
        evt.getParticipants().add(charlie);
        evt.getRegles().add(new RegleCompatibilite("club", OperateurRegle.DIFFERENT, ModeComparaison.CHAMP, "club"));

        List<Round> rounds = GenerateurRounds.generer(evt);

        for (Round round : rounds) {
            for (var rencontre : round.getRencontres()) {
                String n1 = rencontre.getParticipant1().getNom();
                String n2 = rencontre.getParticipant2().getNom();
                assertFalse(n1.equals("Alice") && n2.equals("Bob"));
                assertFalse(n1.equals("Bob") && n2.equals("Alice"));
            }
        }
    }

    @Test
    void tousIncompatibles_retourneListeVide() {
        Evenement evt = new Evenement("Test");
        evt.setType(TypeEvenement.ROTATION_TOUS);
        Participant a = new Participant("A");
        a.getValeurs().put("club", "X");
        Participant b = new Participant("B");
        b.getValeurs().put("club", "X");
        evt.getParticipants().add(a);
        evt.getParticipants().add(b);
        evt.getRegles().add(new RegleCompatibilite("club", OperateurRegle.DIFFERENT, ModeComparaison.CHAMP, "club"));

        assertTrue(GenerateurRounds.generer(evt).isEmpty());
    }

    // ROTATION_PILIERS

    @Test
    void piliers_sansPiliers_retourneListeVide() {
        Evenement evt = new Evenement("Test");
        evt.setType(TypeEvenement.ROTATION_PILIERS);
        evt.getParticipants().add(new Participant("Alice"));

        assertTrue(GenerateurRounds.generer(evt).isEmpty());
    }

    @Test
    void piliers_sansParticipants_retourneListeVide() {
        Evenement evt = new Evenement("Test");
        evt.setType(TypeEvenement.ROTATION_PILIERS);
        evt.getPiliers().add(new Participant("Pilier"));

        assertTrue(GenerateurRounds.generer(evt).isEmpty());
    }

    @Test
    void piliers_unPilierTroisParticipants_troisRoundsUneRencontreChacun() {
        Evenement evt = new Evenement("Test");
        evt.setType(TypeEvenement.ROTATION_PILIERS);
        evt.getPiliers().add(new Participant("P"));
        evt.getParticipants().add(new Participant("A"));
        evt.getParticipants().add(new Participant("B"));
        evt.getParticipants().add(new Participant("C"));

        List<Round> rounds = GenerateurRounds.generer(evt);

        assertEquals(3, rounds.size());
        for (Round r : rounds) {
            assertEquals(1, r.getRencontres().size());
        }
    }

    // sontCompatibles

    @Test
    void sontCompatibles_sansRegles_retourneVrai() {
        assertTrue(GenerateurRounds.sontCompatibles(
            new Participant("A"), new Participant("B"), List.of()));
    }

    @Test
    void sontCompatibles_regleEgalValeur() {
        Participant p = new Participant("A");
        p.getValeurs().put("niveau", "3");

        RegleCompatibilite egal3 = new RegleCompatibilite("niveau", OperateurRegle.EGAL, ModeComparaison.VALEUR, "3");
        assertTrue(GenerateurRounds.sontCompatibles(p, new Participant("B"), List.of(egal3)));

        RegleCompatibilite egal5 = new RegleCompatibilite("niveau", OperateurRegle.EGAL, ModeComparaison.VALEUR, "5");
        assertFalse(GenerateurRounds.sontCompatibles(p, new Participant("B"), List.of(egal5)));
    }

    @Test
    void sontCompatibles_regleInferieurNumerique() {
        Participant p = new Participant("A");
        p.getValeurs().put("score", "3");

        RegleCompatibilite inf = new RegleCompatibilite("score", OperateurRegle.INFERIEUR, ModeComparaison.VALEUR, "10");
        assertTrue(GenerateurRounds.sontCompatibles(p, new Participant("B"), List.of(inf)));

        RegleCompatibilite sup = new RegleCompatibilite("score", OperateurRegle.SUPERIEUR, ModeComparaison.VALEUR, "10");
        assertFalse(GenerateurRounds.sontCompatibles(p, new Participant("B"), List.of(sup)));
    }

    @Test
    void sontCompatibles_champAbsent_traiteCommeVide() {
        Participant p1 = new Participant("A");
        Participant p2 = new Participant("B");
        RegleCompatibilite regle = new RegleCompatibilite("niveau", OperateurRegle.EGAL, ModeComparaison.VALEUR, "");
        assertTrue(GenerateurRounds.sontCompatibles(p1, p2, List.of(regle)));
    }
}
