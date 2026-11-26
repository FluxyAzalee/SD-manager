package fr.uga.iut2.genevent.vue;

import fr.uga.iut2.genevent.controleur.ControleurBase;
import fr.uga.iut2.genevent.controleur.Controleur;
import fr.uga.iut2.genevent.modele.GenEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Gestionnaire de navigation entre les vues FXML.
 * Classe utilitaire statique initialisée au démarrage de l'interface JavaFX.
 */
public final class GestionnaireScenes {

    private static Stage fenetrePrincipale;
    private static Controleur controleur;
    private static GenEvent genevent;

    private GestionnaireScenes() {}

    public static void init(Stage fenetre, Controleur ctrl, GenEvent application) {
        fenetrePrincipale = fenetre;
        controleur = ctrl;
        genevent = application;
    }

    public static GenEvent getGenevent() {
        return genevent;
    }

    /**
     * Charge une vue FXML, injecte le contexte dans son contrôleur et l'affiche.
     * <p>
     * Au premier appel, une {@link Scene} est créée et rattachée à la fenêtre,
     * la fenêtre adopte la taille préférée définie dans le FXML.
     * Et pour les navigations suivantes, la fenêtre ne se redimensionne jamais
     * automatiquement, ce qui garantit que les boutons restent visibles.
     *
     * @return le contrôleur de la vue chargée.
     */
    public static ControleurBase naviguerVers(String nomFxml) {
        try {
            FXMLLoader chargeur = new FXMLLoader(GestionnaireScenes.class.getResource(nomFxml));
            Parent racine = chargeur.load();

            ControleurBase ctrl = chargeur.getController();
            ctrl.setContext(controleur, genevent);

            if (fenetrePrincipale.getScene() == null) {
                Scene scene = new Scene(racine);
                scene.getStylesheets().add(
                    Objects.requireNonNull(GestionnaireScenes.class.getResource("styles.css")).toExternalForm()
                );
                fenetrePrincipale.setScene(scene);
            } else {
                fenetrePrincipale.getScene().setRoot(racine);
            }

            ctrl.initialiser();

            return ctrl;
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger la vue : " + nomFxml, e);
        }
    }
}