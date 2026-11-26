package fr.uga.iut2.genevent.controleur;

import fr.uga.iut2.genevent.modele.ChampPersonnalise;
import fr.uga.iut2.genevent.modele.Charge;
import fr.uga.iut2.genevent.modele.ModeComparaison;
import fr.uga.iut2.genevent.modele.OperateurRegle;
import fr.uga.iut2.genevent.modele.RegleCompatibilite;
import fr.uga.iut2.genevent.modele.TypeChamp;
import fr.uga.iut2.genevent.modele.TypeEvenement;
import fr.uga.iut2.genevent.vue.IHM;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ControleurCreerEvenement extends ControleurBase {

    @FXML private Accordion accordion;
    @FXML private TitledPane panneauInfos;
    @FXML private TextField champTitre;
    @FXML private DatePicker selecteurDate;
    @FXML private TextField champLieu;
    @FXML private Spinner<Integer> tourniquetDuree;
    @FXML private RadioButton radioTousTous;
    @FXML private RadioButton radioPiliers;
    @FXML private Spinner<Integer> tourniquetMaxParticipants;
    @FXML private TextField champPrix;
    @FXML private TextArea aireDescription;
    @FXML private TextArea aireNotes;
    @FXML private VBox listeCharges;
    @FXML private VBox listeChampsPerso;
    @FXML private VBox listeRegles;
    @FXML private Label erreurReglesInline;
    @FXML private Label labelErreur;

    @FXML
    private void initialize() {
        radioTousTous.setSelected(true);
        selecteurDate.setConverter(new StringConverter<LocalDate>() {
            private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            @Override
            public String toString(LocalDate d) {
                return d != null ? fmt.format(d) : "";
            }

            @Override
            public LocalDate fromString(String s) {
                if (s == null || s.isBlank()) return null;
                try {
                    return LocalDate.parse(s, fmt);
                } catch (Exception e) {
                    return null;
                }
            }
        });
    }

    @FXML
    private void onAjouterCharge() {
        HBox ligne = new HBox(8);
        ligne.setAlignment(Pos.CENTER_LEFT);
        ligne.getStyleClass().add("rule-row");
        TextField libelleTf = new TextField();
        libelleTf.setPromptText("Libellé (ex: Salle, Traiteur...)");
        HBox.setHgrow(libelleTf, Priority.ALWAYS);
        TextField montantTf = new TextField();
        montantTf.setPromptText("Montant");
        montantTf.setPrefWidth(100);
        Label euro = new Label("€");
        Button supp = new Button("🗑");
        supp.getStyleClass().add("btn-ghost");
        supp.setOnAction(e -> listeCharges.getChildren().remove(ligne));
        ligne.getChildren().addAll(libelleTf, montantTf, euro, supp);
        listeCharges.getChildren().add(ligne);
    }

    @FXML
    private void onAjouterChampPerso() {
        HBox ligne = new HBox(8);
        ligne.setAlignment(Pos.CENTER_LEFT);
        ligne.getStyleClass().add("rule-row");
        TextField champNom = new TextField();
        champNom.setPromptText("Nom du champ (ex: Âge, Sexe...)");
        champNom.setPrefWidth(180);
        ComboBox<TypeChamp> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(TypeChamp.values());
        typeBox.setPromptText("Type");
        typeBox.setPrefWidth(130);
        TextField optionsField = new TextField();
        optionsField.setPromptText("Options séparées par , (pour ENUM)");
        optionsField.setVisible(false);
        HBox.setHgrow(optionsField, Priority.ALWAYS);
        typeBox.valueProperty().addListener((obs, old, now) -> optionsField.setVisible(now == TypeChamp.ENUM));
        Button supp = new Button("🗑");
        supp.getStyleClass().add("btn-ghost");
        supp.setOnAction(e -> listeChampsPerso.getChildren().remove(ligne));
        ligne.getChildren().addAll(champNom, typeBox, optionsField, supp);
        listeChampsPerso.getChildren().add(ligne);
    }

    @FXML
    private void onAjouterRegle() {
        List<String> nomChamps = collecterNomsChamps();
        if (nomChamps.isEmpty()) {
            erreurReglesInline.setVisible(true);
            erreurReglesInline.setManaged(true);
            return;
        }

        erreurReglesInline.setVisible(false);
        erreurReglesInline.setManaged(false);
        labelErreur.setText("");
        listeRegles.getChildren().add(construireLigneRegle(nomChamps, null));
    }

    private HBox construireLigneRegle(List<String> nomChamps, RegleCompatibilite existante) {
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
        supp.setOnAction(e -> listeRegles.getChildren().remove(ligne));

        ligne.getChildren().addAll(champBox, opBox, boiteMode, panneauCible, apercu, supp);
        return ligne;
    }

    private void mettreAJourApercu(Label apercu, ComboBox<String> champBox, ComboBox<OperateurRegle> opBox, ToggleGroup groupeMode, ToggleButton modeValeur, ComboBox<String> cibleChampBox, TextField cibleValeurField) {
        if (champBox.getValue() == null || opBox.getValue() == null) {
            apercu.setText("");
            return;
        }


        String cible = groupeMode.getSelectedToggle() == modeValeur? (cibleValeurField.getText().isBlank() ? "?" : "\"" + cibleValeurField.getText() + "\"") : (cibleChampBox.getValue() != null ? "partenaire." + cibleChampBox.getValue() : "?");
        apercu.setText("participant." + champBox.getValue() + " " + opBox.getValue().getSymbole() + " " + cible);
    }

    private List<String> collecterNomsChamps() {
        List<String> noms = new ArrayList<>();

        for (Node node : listeChampsPerso.getChildren()) {
            if (node instanceof HBox) {
                HBox ligne = (HBox) node;

                if (!ligne.getChildren().isEmpty() && ligne.getChildren().get(0) instanceof TextField) {
                    TextField tf = (TextField) ligne.getChildren().get(0);

                    if (!tf.getText().isBlank())
                        noms.add(tf.getText().trim());
                }
            }
        }

        return noms;
    }

    @FXML
    private void onCreer() {
        if (champTitre.getText().isBlank()) {
            labelErreur.setText("Le titre est obligatoire.");
            accordion.setExpandedPane(panneauInfos);
            return;
        }

        if (selecteurDate.getValue() == null) {
            labelErreur.setText("La date est obligatoire.");
            accordion.setExpandedPane(panneauInfos);
            return;
        }

        try {
            int dur = Integer.parseInt(tourniquetDuree.getEditor().getText().trim());
            tourniquetDuree.getValueFactory().setValue(Math.max(5, dur));
        } catch (NumberFormatException ignored) {}

        if (tourniquetDuree.getValue() == null || tourniquetDuree.getValue() < 5) {
            labelErreur.setText("La durée est obligatoire (minimum 5 min).");
            accordion.setExpandedPane(panneauInfos);
            return;
        }

        double prix = 0;
        try {
            if (!champPrix.getText().isBlank())
                prix = Double.parseDouble(champPrix.getText().replace(",", "."));
        } catch (NumberFormatException e) {
            labelErreur.setText("Le prix doit être un nombre (ex: 15.00).");
            return;
        }

        labelErreur.setText("");

        List<Charge> charges = new ArrayList<>();
        for (Node node : listeCharges.getChildren()) {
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

        List<ChampPersonnalise> champsPerso = new ArrayList<>();
        for (Node node : listeChampsPerso.getChildren()) {
            if (node instanceof HBox) {
                HBox ligne = (HBox) node;
                if (ligne.getChildren().size() >= 2 && ligne.getChildren().get(0) instanceof TextField && ligne.getChildren().get(1) instanceof ComboBox) {
                    TextField nomTf = (TextField) ligne.getChildren().get(0);
                    ComboBox<?> typeBox = (ComboBox<?>) ligne.getChildren().get(1);

                    if (typeBox.getValue() instanceof TypeChamp && !nomTf.getText().isBlank()) {
                        TypeChamp tc = (TypeChamp) typeBox.getValue();
                        ChampPersonnalise cp = new ChampPersonnalise(nomTf.getText().trim(), tc);

                        if (tc == TypeChamp.ENUM && ligne.getChildren().size() >= 3 && ligne.getChildren().get(2) instanceof TextField) {
                            TextField optTf = (TextField) ligne.getChildren().get(2);

                            for (String opt : optTf.getText().split(",")) {
                                if (!opt.isBlank()) cp.getOptions().add(opt.trim());
                            }
                        }
                        champsPerso.add(cp);
                    }
                }
            }
        }

        List<RegleCompatibilite> regles = new ArrayList<>();
        for (Node node : listeRegles.getChildren()) {
            if (node instanceof HBox) {
                HBox ligne = (HBox) node;
                if (ligne.getChildren().size() >= 4
                    && ligne.getChildren().get(0) instanceof ComboBox
                    && ligne.getChildren().get(1) instanceof ComboBox) {
                    ComboBox<?> champBox = (ComboBox<?>) ligne.getChildren().get(0);
                    ComboBox<?> opBox = (ComboBox<?>) ligne.getChildren().get(1);
                    if (champBox.getValue() instanceof String && opBox.getValue() instanceof OperateurRegle) {
                        String nomChamp = (String) champBox.getValue();
                        OperateurRegle op = (OperateurRegle) opBox.getValue();
                        StackPane panneauCible = (StackPane) ligne.getChildren().get(3);
                        TextField cibleValeur = (TextField) panneauCible.getChildren().get(1);
                        ComboBox<?> cibleChamp = (ComboBox<?>) panneauCible.getChildren().get(0);
                        boolean estValeur = cibleValeur.isVisible();
                        String cible = estValeur ? cibleValeur.getText()
                            : (cibleChamp.getValue() != null ? cibleChamp.getValue().toString() : "");
                        if (!cible.isBlank()) {
                            regles.add(new RegleCompatibilite(nomChamp, op,
                                estValeur ? ModeComparaison.VALEUR : ModeComparaison.CHAMP, cible));
                        }
                    }
                }
            }
        }

        TypeEvenement type = radioPiliers.isSelected() ? TypeEvenement.ROTATION_PILIERS : TypeEvenement.ROTATION_TOUS;
        IHM.InfosNouvelEvenement infos = new IHM.InfosNouvelEvenement(
            champTitre.getText().trim(),
            selecteurDate.getValue(),
            champLieu.getText().trim(),
            tourniquetDuree.getValue(),
            type,
            tourniquetMaxParticipants.getValue(),
            prix,
            aireDescription.getText().trim(),
            aireNotes.getText().trim(),
            charges,
            champsPerso,
            regles
        );
        try {
            controleur.creerEvenement(infos);
        } catch (RuntimeException e) {
            labelErreur.setText("Erreur de sauvegarde.");
        }
    }

    @FXML
    private void onRetour() {
        controleur.naviguerAccueil();
    }
}
