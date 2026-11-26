package fr.uga.iut2.genevent.modele;

import java.io.Serializable;

public class RegleCompatibilite implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nomChamp;
    private OperateurRegle operateur;
    private ModeComparaison modeComparaison;
    private String cible;

    public RegleCompatibilite(String nomChamp, OperateurRegle operateur, ModeComparaison modeComparaison, String cible) {
        this.nomChamp = nomChamp;
        this.operateur = operateur;
        this.modeComparaison = modeComparaison;
        this.cible = cible;
    }

    public String getDescription() {
        String cibleStr = modeComparaison == ModeComparaison.CHAMP ? "partenaire." + cible : "\"" + cible + "\"";
        return "participant." + nomChamp + " " + operateur.getSymbole() + " " + cibleStr;
    }

    public String getNomChamp() {
        return nomChamp;
    }

    public void setNomChamp(String nomChamp) {
        this.nomChamp = nomChamp;
    }

    public OperateurRegle getOperateur() {
        return operateur;
    }

    public void setOperateur(OperateurRegle operateur) {
        this.operateur = operateur;
    }

    public ModeComparaison getModeComparaison() {
        return modeComparaison;
    }

    public void setModeComparaison(ModeComparaison modeComparaison) {
        this.modeComparaison = modeComparaison;
    }

    public String getCible() {
        return cible;
    }

    public void setCible(String cible) {
        this.cible = cible;
    }

    @Override
    public String toString() {
        return getDescription();
    }
}