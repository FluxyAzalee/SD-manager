package fr.uga.iut2.genevent.vue;

import fr.uga.iut2.genevent.controleur.ControleurDetailEvenement;
import fr.uga.iut2.genevent.controleur.Controleur;
import fr.uga.iut2.genevent.modele.ChampPersonnalise;
import fr.uga.iut2.genevent.modele.Evenement;
import fr.uga.iut2.genevent.modele.GenEvent;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

/**
 * La classe JavaFXGUI est responsable des interactions avec
 * l'utilisa·teur/trice en mode graphique.
 * <p>
 * Attention, pour pouvoir faire le lien avec le
 * {@link fr.uga.iut2.genevent.controleur.Controleur}, JavaFXGUI n'est pas une
 * sous-classe de {@link javafx.application.Application} !
 * <p>
 * Le démarrage de l'application diffère des exemples classiques trouvés dans
 * la documentation de JavaFX : l'interface est démarrée à l'initiative du
 * {@link fr.uga.iut2.genevent.controleur.Controleur} via l'appel de la méthode
 * {@link #demarrerInteraction()}.
 */
public class JavaFXGUI extends IHM {

    private final Controleur controleur;
    private final GenEvent genevent;
    private final CountDownLatch eolBarrier; // /!\ ne pas supprimer /!\ : suivi de la durée de vie de l'interface

    public JavaFXGUI(Controleur controleur, GenEvent genevent) {
        this.controleur = controleur;
        this.genevent = genevent;
        this.eolBarrier = new CountDownLatch(1);
    }

    @Override
    public void demarrerInteraction() {
        Platform.startup(() -> {
            Stage fenetre = new Stage();
            fenetre.setTitle("SD Manager");
            fenetre.setMinWidth(960);
            fenetre.setMinHeight(640);
            fenetre.setOnCloseRequest((WindowEvent t) -> this.eolBarrier.countDown());

            GestionnaireScenes.init(fenetre, this.controleur, this.genevent);
            GestionnaireScenes.naviguerVers("accueil-vue.fxml");
            fenetre.show();
        });

        try {
            this.eolBarrier.await();
        } catch (InterruptedException exc) {
            System.err.println("Erreur d'exécution de l'interface.");
            System.err.flush();
        }
    }

    @Override
    public void informerUtilisateur(String msg, boolean succes) {
        Alert.AlertType type = succes ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING;
        Alert alerte = new Alert(type, msg, ButtonType.OK);
        alerte.setTitle("SD Manager");
        alerte.setHeaderText(null);
        alerte.showAndWait();
    }

    @Override
    public void afficherAccueil() {
        GestionnaireScenes.naviguerVers("accueil-vue.fxml");
    }

    @Override
    public void saisirNouvelEvenement() {
        GestionnaireScenes.naviguerVers("creer-evenement-vue.fxml");
    }

    @Override
    public void afficherDetailEvenement(Evenement evt) {
        ControleurDetailEvenement c = (ControleurDetailEvenement) GestionnaireScenes.naviguerVers("detail-evenement-vue.fxml");
        c.setEvenement(evt);
    }

    @Override
    public void saisirNouveauParticipant(Evenement evt) {
        InfosParticipant infos = afficherDialogueParticipant(evt, "Ajouter un participant");
        if (infos != null)
            this.controleur.ajouterParticipant(evt, infos);
    }

    @Override
    public void saisirNouveauPilier(Evenement evt) {
        InfosParticipant infos = afficherDialogueParticipant(evt, "Ajouter un pilier");
        if (infos != null)
            this.controleur.ajouterPilier(evt, infos);
    }

    private InfosParticipant afficherDialogueParticipant(Evenement evt, String titre) {
        Dialog<InfosParticipant> dialog = new Dialog<>();
        dialog.setTitle(titre);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox contenu = new VBox(8);
        contenu.setStyle("-fx-padding: 16;");
        TextField champNom = new TextField();
        champNom.setPromptText("Prénom Nom");
        contenu.getChildren().addAll(new Label("Nom *"), champNom);

        Map<String, TextField> saisies = new LinkedHashMap<>();
        for (ChampPersonnalise cp : evt.getChampsPersonnalises()) {
            TextField saisie = new TextField();
            saisie.setPromptText(cp.getType().name().toLowerCase());
            saisies.put(cp.getNom(), saisie);
            contenu.getChildren().addAll(new Label(cp.getNom()), saisie);
        }
        dialog.getDialogPane().setContent(new ScrollPane(contenu));

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && !champNom.getText().isBlank()) {
                Map<String, String> valeurs = new LinkedHashMap<>();
                saisies.forEach((k, tf) -> valeurs.put(k, tf.getText().trim()));
                return new InfosParticipant(champNom.getText().trim(), valeurs);
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    @Override
    public void demanderConfirmationSuppression(Evenement evt) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,"Supprimer \"" + evt.getTitre() + "\" ? Cette action est irréversible.", ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Confirmer la suppression");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES)
                this.controleur.supprimerEvenement(evt);
        });
    }
}