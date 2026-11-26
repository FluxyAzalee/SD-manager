package fr.uga.iut2.genevent.controleur;

import fr.uga.iut2.genevent.modele.Evenement;
import fr.uga.iut2.genevent.modele.Participant;
import fr.uga.iut2.genevent.modele.Rencontre;
import fr.uga.iut2.genevent.modele.Round;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ControleurPlanningRounds extends ControleurBase {

    @FXML private Label entetetitre;
    @FXML private Label labelStats;
    @FXML private VBox conteneurPlanning;

    private Evenement evenement;

    public void setEvenement(Evenement evenement) {
        this.evenement = evenement;
        entetetitre.setText("Planning — " + evenement.getTitre());
        construirePlanning();
    }

    private void construirePlanning() {
        conteneurPlanning.getChildren().clear();
        List<Round> rounds = evenement.getRounds();
        if (rounds.isEmpty()) {
            Label vide = new Label("Aucun round généré. Retournez sur l'onglet Rounds et cliquez \"Générer\".");
            vide.getStyleClass().add("empty-state");
            conteneurPlanning.getChildren().add(vide);
            labelStats.setText("");
            return;
        }

        Set<String> apparies = new HashSet<>();
        for (Round round : rounds) {
            for (Rencontre rencontre : round.getRencontres()) {
                apparies.add(rencontre.getParticipant1().getId().toString());
                apparies.add(rencontre.getParticipant2().getId().toString());
            }
        }

        List<String> nonApparies = new ArrayList<>();
        for (Participant p : evenement.getParticipants()) {
            if (!apparies.contains(p.getId().toString()))
                nonApparies.add(p.getNom());
        }

        int totalRencontres = 0;
        for (Round r : rounds)
            totalRencontres += r.getRencontres().size();

        labelStats.setText(rounds.size() + " rounds · " + totalRencontres + " rencontres");

        if (!nonApparies.isEmpty()) {
            Label avert = new Label("⚠  Aucune rencontre pour : " + String.join(", ", nonApparies) + " (aucun partenaire compatible)");
            avert.getStyleClass().add("warning-label");
            avert.setWrapText(true);
            conteneurPlanning.getChildren().add(avert);
        }

        for (Round round : rounds) {
            Label enteteRound = new Label("Round " + round.getNumero());
            enteteRound.getStyleClass().add("round-header");
            FlowPane slots = new FlowPane(10, 10);
            slots.setPrefWrapLength(900);

            if (round.getRencontres().isEmpty()) {
                Label bye = new Label("— Aucune rencontre valide dans ce round —");
                bye.getStyleClass().add("event-meta");
                slots.getChildren().add(bye);
            } else {
                for (Rencontre slot : round.getRencontres()) {
                    Label cell = new Label(slot.getParticipant1().getNom() + "  ↔  " + slot.getParticipant2().getNom());
                    cell.getStyleClass().add("slot-cell");
                    slots.getChildren().add(cell);
                }
            }

            conteneurPlanning.getChildren().add(new VBox(8, enteteRound, slots));
        }
    }

    @FXML
    private void onRetour() {
        controleur.ouvrirDetailEvenement(evenement);
    }
}
