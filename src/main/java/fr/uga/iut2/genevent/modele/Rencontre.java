package fr.uga.iut2.genevent.modele;

import java.io.Serializable;

public class Rencontre implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Participant participant1;
    private final Participant participant2;

    public Rencontre(Participant participant1, Participant participant2) {
        this.participant1 = participant1;
        this.participant2 = participant2;
    }

    public Participant getParticipant1() {
        return participant1;
    }

    public Participant getParticipant2() {
        return participant2;
    }
}