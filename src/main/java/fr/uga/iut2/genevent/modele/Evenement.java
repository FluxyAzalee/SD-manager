package fr.uga.iut2.genevent.modele;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Evenement implements Serializable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private String titre;
    private LocalDate date;
    private String lieu;
    private int dureeMinutes;
    private TypeEvenement type;
    private int nbParticipantsMax;
    private double prixParParticipant;
    private List<Charge> charges;
    private List<ChampPersonnalise> champsPersonnalises;
    private List<Participant> participants;
    private List<Participant> piliers;
    private List<RegleCompatibilite> regles;
    private List<Round> rounds;
    private String notes;
    private String description;

    public Evenement(String titre) {
        this.id = UUID.randomUUID();
        this.titre = titre;
        this.type = TypeEvenement.ROTATION_TOUS;
        this.nbParticipantsMax = 20;
        this.charges = new ArrayList<>();
        this.champsPersonnalises = new ArrayList<>();
        this.participants = new ArrayList<>();
        this.piliers = new ArrayList<>();
        this.regles = new ArrayList<>();
        this.rounds = new ArrayList<>();
    }

    public UUID getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public int getDureeMinutes() {
        return dureeMinutes;
    }

    public void setDureeMinutes(int dureeMinutes) {
        this.dureeMinutes = dureeMinutes;
    }

    public TypeEvenement getType() {
        return type;
    }

    public void setType(TypeEvenement type) {
        this.type = type;
    }

    public int getNbParticipantsMax() {
        return nbParticipantsMax;
    }

    public void setNbParticipantsMax(int nbParticipantsMax) {
        this.nbParticipantsMax = nbParticipantsMax;
    }

    public double getPrixParParticipant() {
        return prixParParticipant;
    }

    public void setPrixParParticipant(double prixParParticipant) {
        this.prixParParticipant = prixParParticipant;
    }

    public List<Charge> getCharges() {
        return charges;
    }

    public List<ChampPersonnalise> getChampsPersonnalises() {
        return champsPersonnalises;
    }

    public List<Participant> getParticipants() {
        return participants;
    }

    public List<Participant> getPiliers() {
        return piliers;
    }

    public List<RegleCompatibilite> getRegles() {
        return regles;
    }

    public List<Round> getRounds() {
        return rounds;
    }

    public void setRounds(List<Round> rounds) {
        this.rounds = rounds;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return titre;
    }
}
