package fr.uga.iut2.genevent.controleur;

import fr.uga.iut2.genevent.modele.Evenement;
import fr.uga.iut2.genevent.modele.TypeEvenement;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ControleurAccueil extends ControleurBase {

    @FXML private VBox listeEnCours;
    @FXML private VBox listeAVenir;
    @FXML private VBox listePasses;

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Pas appelé par le JavaFX car sinon exec pendant le chargement donc erreur
    @Override
    public void initialiser() {
        rafraichirListes();
    }

    private void rafraichirListes() {
        listeEnCours.getChildren().clear();
        listeAVenir.getChildren().clear();
        listePasses.getChildren().clear();
        LocalDate aujd = LocalDate.now();

        for (Evenement evt : genevent.getEvenements()) {
            VBox carte = construireCarte(evt);
            if (evt.getDate() == null || evt.getDate().isAfter(aujd)) {
                listeAVenir.getChildren().add(carte);
            } else if (evt.getDate().isBefore(aujd)) {
                listePasses.getChildren().add(carte);
            } else {
                listeEnCours.getChildren().add(carte);
            }
        }

        if (genevent.getEvenements().isEmpty()) {
            Label vide = new Label("Aucun événement. Créez-en un !");
            vide.getStyleClass().add("empty-state");
            listeAVenir.getChildren().add(vide);
        }
    }

    private VBox construireCarte(Evenement evt) {
        VBox carte = new VBox(6);
        carte.getStyleClass().add("card");

        String classeBadge = evt.getType() == TypeEvenement.ROTATION_TOUS ? "badge-rotation-all" : "badge-rotation-pillar";
        String texteBadge = evt.getType() == TypeEvenement.ROTATION_TOUS ? "Tous ↔ Tous" : "Rotation Piliers";

        Label badge = new Label(texteBadge);
        badge.getStyleClass().add(classeBadge);

        Label titre = new Label(evt.getTitre());
        titre.getStyleClass().add("event-title");

        String dateStr = evt.getDate() != null ? evt.getDate().format(FORMAT_DATE) : "Date non définie";
        String lieuStr = evt.getLieu() != null && !evt.getLieu().isBlank() ? " · " + evt.getLieu() : "";
        Label meta = new Label(dateStr + lieuStr);
        meta.getStyleClass().add("event-meta");

        Label participants = new Label(evt.getParticipants().size() + " / " + evt.getNbParticipantsMax() + " participants");
        participants.getStyleClass().add("event-meta");

        carte.getChildren().addAll(badge, titre, meta, participants);
        carte.setOnMouseClicked(e -> controleur.ouvrirDetailEvenement(evt));
        return carte;
    }

    @FXML
    private void onCreerEvenement() {
        controleur.demanderCreerEvenement();
    }
}
