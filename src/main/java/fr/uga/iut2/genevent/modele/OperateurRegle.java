package fr.uga.iut2.genevent.modele;

public enum OperateurRegle {
    EGAL("="),
    DIFFERENT("≠"),
    INFERIEUR("<"),
    SUPERIEUR(">");

    private final String symbole;

    OperateurRegle(String symbole) {
        this.symbole = symbole;
    }

    public String getSymbole() {
        return symbole;
    }

    @Override
    public String toString() {
        return symbole;
    }
}