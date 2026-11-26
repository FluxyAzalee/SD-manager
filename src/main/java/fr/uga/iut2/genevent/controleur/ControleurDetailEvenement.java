package fr.uga.iut2.genevent.controleur;

import fr.uga.iut2.genevent.modele.Charge;
import fr.uga.iut2.genevent.modele.ChampPersonnalise;
import fr.uga.iut2.genevent.modele.Evenement;
import fr.uga.iut2.genevent.modele.ModeComparaison;
import fr.uga.iut2.genevent.modele.OperateurRegle;
import fr.uga.iut2.genevent.modele.Participant;
import fr.uga.iut2.genevent.modele.RegleCompatibilite;
import fr.uga.iut2.genevent.modele.Rencontre;
import fr.uga.iut2.genevent.modele.Round;
import fr.uga.iut2.genevent.modele.TypeEvenement;
import fr.uga.iut2.genevent.vue.IHM;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.converter.DefaultStringConverter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ControleurDetailEvenement extends ControleurBase {

    @FXML private Label entetetitre;
    @FXML private TabPane panneauOnglets;
    @FXML private Tab ongletPiliers;
    @FXML private TextField champTitre;
    @FXML private DatePicker selecteurDate;
    @FXML private TextField champLieu;
    @FXML private Spinner<Integer> tourniquetDuree;
    @FXML private Spinner<Integer> tourniquetMaxParticipants;
    @FXML private TextField champPrix;
    @FXML private TextArea aireDescription;
    @FXML private TextArea aireNotes;
    @FXML private Label labelStatutSauvegarde;
    @FXML private VBox listeChargesDetail;
    @FXML private Label labelSauvegardeCharges;
    @FXML private VBox listeReglesDetail;
    @FXML private Label labelErreurRegles;
    @FXML private Label labelSauvegardeRegles;
    @FXML private TableView<Participant> tableParticipants;
    @FXML private TableView<Participant> tablePiliers;
    @FXML private Label labelInfoRounds;
    @FXML private VBox resumeRounds;
    @FXML private Button btnAjouterParticipant;
    @FXML private Button btnAjouterPilier;
    @FXML private Label avertissementEvenementPasse;

    private Evenement evenement;

    public void setEvenement(Evenement evenement) {
        this.evenement = evenement;
        remplirOngletInfos();
        remplirOngletCharges();
        remplirOngletRegles();
        configurerTable(tableParticipants, evenement.getParticipants(), false);
        configurerTable(tablePiliers, evenement.getPiliers(), true);
        rafraichirResumeRounds();
        entetetitre.setText(evenement.getTitre());

        if (evenement.getType() == TypeEvenement.ROTATION_TOUS)
            panneauOnglets.getTabs().remove(ongletPiliers);

        if (evenement.getDate() != null && evenement.getDate().isBefore(LocalDate.now())) {
            btnAjouterParticipant.setDisable(true);
            btnAjouterPilier.setDisable(true);
            avertissementEvenementPasse.setVisible(true);
            avertissementEvenementPasse.setManaged(true);
        }
    }

    private void remplirOngletInfos() {
        champTitre.setText(evenement.getTitre());
        selecteurDate.setValue(evenement.getDate());
        champLieu.setText(evenement.getLieu() != null ? evenement.getLieu() : "");
        tourniquetDuree.getValueFactory().setValue(evenement.getDureeMinutes() > 0 ? evenement.getDureeMinutes() : 30);
        tourniquetMaxParticipants.getValueFactory().setValue(evenement.getNbParticipantsMax());
        champPrix.setText(evenement.getPrixParParticipant() > 0 ? String.valueOf(evenement.getPrixParParticipant()) : "");
        aireDescription.setText(evenement.getDescription() != null ? evenement.getDescription() : "");
        aireNotes.setText(evenement.getNotes() != null ? evenement.getNotes() : "");
    }

    private void configurerTable(TableView<Participant> table, List<Participant> liste, boolean estPiliers) {
        table.getColumns().clear();
        table.setEditable(true);

        TableColumn<Participant, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNom()));
        colNom.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());

        colNom.setOnEditCommit(e -> {
            if (!e.getNewValue().isBlank())
                e.getRowValue().setNom(e.getNewValue());

            try {
                controleur.sauvegarder();
            } catch (RuntimeException ignored) {}
        });

        colNom.setPrefWidth(150);
        table.getColumns().add(colNom);

        for (ChampPersonnalise cp : evenement.getChampsPersonnalises()) {
            TableColumn<Participant, String> col = new TableColumn<>(cp.getNom());
            col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValeurs().getOrDefault(cp.getNom(), "")));
            col.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn(new DefaultStringConverter()));

            col.setOnEditCommit(e -> {
                e.getRowValue().getValeurs().put(cp.getNom(), e.getNewValue());
                try {
                    controleur.sauvegarder();
                } catch (RuntimeException ignored) {}
            });

            col.setPrefWidth(120);
            table.getColumns().add(col);
        }

        TableColumn<Participant, Void> colActions = new TableColumn<>("Actions");
        colActions.setCellFactory(col -> new TableCell<Participant, Void>() {
            private final Button btn = new Button("Supprimer");
            {
                btn.getStyleClass().add("btn-danger");
                btn.setOnAction(e -> {
                    Participant p = getTableView().getItems().get(getIndex());
                    if (estPiliers)
                        controleur.supprimerPilier(evenement, p);
                    else
                        controleur.supprimerParticipant(evenement, p);

                    getTableView().getItems().remove(p);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        colActions.setPrefWidth(110);
        table.getColumns().add(colActions);
        table.getItems().setAll(liste);
    }

    @FXML
    private void onSauvegarderInfos() {
        if (champTitre.getText().isBlank()) {
            labelStatutSauvegarde.setText("Le titre est obligatoire.");
            return;
        }

        double prix = 0;

        try {
            if (!champPrix.getText().isBlank())
                prix = Double.parseDouble(champPrix.getText().replace(",", "."));
        } catch (NumberFormatException e) {
            labelStatutSauvegarde.setText("Prix invalide.");
            return;
        }

        IHM.InfosMajEvenement infos = new IHM.InfosMajEvenement(
            champTitre.getText().trim(),
            selecteurDate.getValue(),
            champLieu.getText().trim(),
            tourniquetDuree.getValue(),
            tourniquetMaxParticipants.getValue(),
            prix,
            aireDescription.getText().trim(),
            aireNotes.getText().trim()
        );

        try {
            controleur.sauvegarderInfosEvenement(evenement, infos);
            entetetitre.setText(evenement.getTitre());
            labelStatutSauvegarde.setText("Sauvegardé ✓");
        } catch (RuntimeException e) {
            labelStatutSauvegarde.setText("Erreur de sauvegarde.");
        }
    }

    @FXML
    private void onAjouterParticipant() {
        controleur.demanderAjoutParticipant(evenement);
        tableParticipants.getItems().setAll(evenement.getParticipants());
    }

    @FXML
    private void onAjouterPilier() {
        controleur.demanderAjoutPilier(evenement);
        tablePiliers.getItems().setAll(evenement.getPiliers());
    }

    @FXML
    private void onGenererRounds() {
        try {
            controleur.genererRounds(evenement);
        } catch (RuntimeException e) {
            labelStatutSauvegarde.setText("Erreur de sauvegarde.");
        }

        rafraichirResumeRounds();
    }

    private void rafraichirResumeRounds() {
        resumeRounds.getChildren().clear();
        List<Round> rounds = evenement.getRounds();

        if (rounds.isEmpty()) {
            Label lbl = new Label("Aucun round généré. Cliquez sur \"Générer les rounds\".");
            lbl.getStyleClass().add("empty-state");
            resumeRounds.getChildren().add(lbl);
            labelInfoRounds.setText("");
            return;
        }

        int totalRencontres = 0;
        for (Round r : rounds)
            totalRencontres += r.getRencontres().size();

        labelInfoRounds.setText(rounds.size() + " rounds · " + totalRencontres + " rencontres");

        Set<String> apparies = new HashSet<>();
        for (Round r : rounds) {
            for (Rencontre s : r.getRencontres()) {
                apparies.add(s.getParticipant1().getId().toString());
                apparies.add(s.getParticipant2().getId().toString());
            }
        }

        List<String> nonApparies = new ArrayList<>();
        for (Participant p : evenement.getParticipants())
            if (!apparies.contains(p.getId().toString()))
                nonApparies.add(p.getNom());

        if (!nonApparies.isEmpty()) {
            Label avert = new Label("⚠  Aucune rencontre pour : " + String.join(", ", nonApparies) + " (aucun partenaire compatible)");
            avert.getStyleClass().add("warning-label");
            avert.setWrapText(true);
            resumeRounds.getChildren().add(avert);
        }

        int dureeParRound = evenement.getDureeMinutes() > 0 ? evenement.getDureeMinutes() / rounds.size() : 0;

        for (int i = 0; i < rounds.size(); i++) {
            Round round = rounds.get(i);

            String plage = "";
            if (dureeParRound > 0) {
                int debut = i * dureeParRound;
                int fin = debut + dureeParRound;
                plage = String.format("  %dh%02d – %dh%02d", debut / 60, debut % 60, fin / 60, fin % 60);
            }

            Label entete = new Label("Round " + round.getNumero() + plage);
            entete.getStyleClass().add("round-header");
            FlowPane slots = new FlowPane(10, 10);
            slots.setPrefWrapLength(860);

            if (round.getRencontres().isEmpty()) {
                Label bye = new Label("— Aucune rencontre valide dans ce round —");
                bye.getStyleClass().add("event-meta");
                slots.getChildren().add(bye);
            } else {
                for (Rencontre s : round.getRencontres()) {
                    Label cell = new Label(s.getParticipant1().getNom() + "  ↔  " + s.getParticipant2().getNom());
                    cell.getStyleClass().add("slot-cell");
                    slots.getChildren().add(cell);
                }
            }

            resumeRounds.getChildren().add(new VBox(8, entete, slots));
        }
    }

    private void remplirOngletCharges() {
        listeChargesDetail.getChildren().clear();
        for (Charge c : evenement.getCharges())
            listeChargesDetail.getChildren().add(construireLigneCharge(c.getLibelle(), c.getMontant()));
    }

    private HBox construireLigneCharge(String libelle, double montant) {
        HBox ligne = new HBox(8);
        ligne.setAlignment(Pos.CENTER_LEFT);
        TextField libelleTf = new TextField(libelle);
        libelleTf.setPromptText("Libellé (ex: Salle, Traiteur...)");
        HBox.setHgrow(libelleTf, Priority.ALWAYS);
        TextField montantTf = new TextField(montant > 0 ? String.format("%.2f", montant) : "");
        montantTf.setPromptText("Montant");
        montantTf.setPrefWidth(100);
        Label euro = new Label("€");
        Button supp = new Button("🗑");
        supp.getStyleClass().add("btn-ghost");
        supp.setOnAction(e -> listeChargesDetail.getChildren().remove(ligne));
        ligne.getChildren().addAll(libelleTf, montantTf, euro, supp);
        return ligne;
    }

    @FXML
    private void onAjouterChargeDetail() {
        listeChargesDetail.getChildren().add(construireLigneCharge("", 0));
    }

    @FXML
    private void onSauvegarderCharges() {
        List<Charge> charges = new ArrayList<>();
        for (Node node : listeChargesDetail.getChildren()) {
            if (node instanceof HBox) {
                HBox ligne = (HBox) node;
                if (ligne.getChildren().size() >= 2 && ligne.getChildren().get(0) instanceof TextField && ligne.getChildren().get(1) instanceof TextField) {
                    TextField libelleTf = (TextField) ligne.getChildren().get(0);
                    TextField montantTf = (TextField) ligne.getChildren().get(1);

                    if (!libelleTf.getText().isBlank()) {
                        double montant = 0;

                        try {
                            montant = Double.parseDouble(montantTf.getText().replace(",", "."));
                        } catch (NumberFormatException ignored) {}

                        charges.add(new Charge(libelleTf.getText().trim(), montant));
                    }
                }
            }
        }

        try {
            controleur.sauvegarderCharges(evenement, charges);
            labelSauvegardeCharges.setText("Sauvegardé ✓");
        } catch (RuntimeException e) {
            labelSauvegardeCharges.setText("Erreur de sauvegarde.");
        }
    }

    private void remplirOngletRegles() {
        listeReglesDetail.getChildren().clear();
        for (RegleCompatibilite regle : evenement.getRegles())
            ajouterLigneRegleDetail(regle);
    }

    private void ajouterLigneRegleDetail(RegleCompatibilite existante) {
        List<String> nomChamps = new ArrayList<>();

        for (ChampPersonnalise cp : evenement.getChampsPersonnalises())
            nomChamps.add(cp.getNom());

        if (nomChamps.isEmpty()) {
            labelErreurRegles.setText("Aucun champ participant défini — ajoutez-en lors de la création.");
            labelErreurRegles.setVisible(true);
            labelErreurRegles.setManaged(true);
            return;
        }

        labelErreurRegles.setVisible(false);
        labelErreurRegles.setManaged(false);

        HBox ligne = new HBox(8);
        ligne.setAlignment(Pos.CENTER_LEFT);
        ligne.getStyleClass().add("rule-row");

        ComboBox<String> champBox = new ComboBox<>();
        champBox.getItems().addAll(nomChamps);
        champBox.setPromptText("Champ participant");
        champBox.setPrefWidth(160);

        ComboBox<OperateurRegle> opBox = new ComboBox<>();
        opBox.getItems().addAll(OperateurRegle.values());
        opBox.setPromptText("Op.");
        opBox.setPrefWidth(80);

        ToggleGroup groupeMode = new ToggleGroup();
        ToggleButton modeChamp = new ToggleButton("Champ");
        ToggleButton modeValeur = new ToggleButton("Valeur");
        modeChamp.setToggleGroup(groupeMode);
        modeValeur.setToggleGroup(groupeMode);
        modeChamp.setSelected(true);
        HBox boiteMode = new HBox(0, modeChamp, modeValeur);

        ComboBox<String> cibleChampBox = new ComboBox<>();
        cibleChampBox.getItems().addAll(nomChamps);
        cibleChampBox.setPromptText("Champ partenaire");
        cibleChampBox.setPrefWidth(160);

        TextField cibleValeurField = new TextField();
        cibleValeurField.setPromptText("Valeur fixe");
        cibleValeurField.setPrefWidth(120);
        cibleValeurField.setVisible(false);

        StackPane panneauCible = new StackPane(cibleChampBox, cibleValeurField);

        Label apercu = new Label();
        apercu.getStyleClass().add("rule-preview");
        HBox.setHgrow(apercu, Priority.ALWAYS);

        Runnable rafraichir = () -> mettreAJourApercu(apercu, champBox, opBox, groupeMode, modeValeur, cibleChampBox, cibleValeurField);
        groupeMode.selectedToggleProperty().addListener((obs, old, now) -> {
            boolean estValeur = now == modeValeur;
            cibleValeurField.setVisible(estValeur);
            cibleChampBox.setVisible(!estValeur);
            rafraichir.run();
        });

        champBox.valueProperty().addListener((o, a, b) -> rafraichir.run());
        opBox.valueProperty().addListener((o, a, b) -> rafraichir.run());
        cibleChampBox.valueProperty().addListener((o, a, b) -> rafraichir.run());
        cibleValeurField.textProperty().addListener((o, a, b) -> rafraichir.run());

        if (existante != null) {
            champBox.setValue(existante.getNomChamp());
            opBox.setValue(existante.getOperateur());

            if (existante.getModeComparaison() == ModeComparaison.VALEUR) {
                modeValeur.setSelected(true);
                cibleValeurField.setText(existante.getCible());
                cibleValeurField.setVisible(true);
                cibleChampBox.setVisible(false);
            } else {
                cibleChampBox.setValue(existante.getCible());
            }
        }

        Button supp = new Button("🗑");
        supp.getStyleClass().add("btn-ghost");
        supp.setOnAction(e -> listeReglesDetail.getChildren().remove(ligne));

        ligne.getChildren().addAll(champBox, opBox, boiteMode, panneauCible, apercu, supp);
        listeReglesDetail.getChildren().add(ligne);
        rafraichir.run();
    }

    @FXML
    private void onAjouterRegleDetail() {
        ajouterLigneRegleDetail(null);
    }

    @FXML
    private void onSauvegarderRegles() {
        List<RegleCompatibilite> regles = new ArrayList<>();
        for (Node node : listeReglesDetail.getChildren()) {
            if (node instanceof HBox) {
                HBox ligne = (HBox) node;
                if (ligne.getChildren().size() >= 4 && ligne.getChildren().get(0) instanceof ComboBox && ligne.getChildren().get(1) instanceof ComboBox) {
                    ComboBox<?> champBox = (ComboBox<?>) ligne.getChildren().get(0);
                    ComboBox<?> opBox = (ComboBox<?>) ligne.getChildren().get(1);

                    if (champBox.getValue() instanceof String && opBox.getValue() instanceof OperateurRegle) {
                        String nomChamp = (String) champBox.getValue();
                        OperateurRegle op = (OperateurRegle) opBox.getValue();
                        StackPane panneauCible = (StackPane) ligne.getChildren().get(3);
                        TextField cibleValeur = (TextField) panneauCible.getChildren().get(1);
                        ComboBox<?> cibleChamp = (ComboBox<?>) panneauCible.getChildren().get(0);
                        boolean estValeur = cibleValeur.isVisible();
                        String cible = estValeur ? cibleValeur.getText() : (cibleChamp.getValue() != null ? cibleChamp.getValue().toString() : "");
                        if (!cible.isBlank()) {
                            regles.add(new RegleCompatibilite(nomChamp, op,
                                estValeur ? ModeComparaison.VALEUR : ModeComparaison.CHAMP, cible));
                        }
                    }
                }
            }
        }

        try {
            controleur.sauvegarderRegles(evenement, regles);
            labelSauvegardeRegles.setText("Sauvegardé ✓");
        } catch (RuntimeException e) {
            labelSauvegardeRegles.setText("Erreur de sauvegarde.");
        }
    }

    private void mettreAJourApercu(Label apercu, ComboBox<String> champBox, ComboBox<OperateurRegle> opBox, ToggleGroup groupeMode, ToggleButton modeValeur, ComboBox<String> cibleChampBox, TextField cibleValeurField) {
        if (champBox.getValue() == null || opBox.getValue() == null) {
            apercu.setText("");
            return;
        }

        boolean estValeur = groupeMode.getSelectedToggle() == modeValeur;
        String cible = estValeur ? (cibleValeurField.getText().isBlank() ? "?" : "\"" + cibleValeurField.getText() + "\"") : (cibleChampBox.getValue() != null ? "partenaire." + cibleChampBox.getValue() : "?");
        apercu.setText("participant." + champBox.getValue() + " " + opBox.getValue().getSymbole() + " " + cible);
    }

    @FXML
    private void onSupprimer() {
        controleur.demanderSuppression(evenement);
    }

    @FXML
    private void onRetour() {
        controleur.naviguerAccueil();
    }
}
