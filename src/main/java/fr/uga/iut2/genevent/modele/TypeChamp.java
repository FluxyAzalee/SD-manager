package fr.uga.iut2.genevent.modele;

public enum TypeChamp {
    TEXTE("Texte"),
    NOMBRE("Nombre"),
    BOOLEEN("Booléen"),
    ENUM("Liste (enum)");

    private final String libelle;

    TypeChamp(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}