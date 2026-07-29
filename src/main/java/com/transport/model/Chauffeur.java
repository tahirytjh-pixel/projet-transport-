package com.transport.model;

import java.time.LocalDate;

public class Chauffeur {
    public enum Statut { DISPONIBLE, EN_MISSION, ABSENT }

    private int idChauffeur;
    private String nomChauffeur;
    private String prenomChauffeur;
    private String telephoneChauffeur;
    private String permisNumero;
    private LocalDate dateEmbauche;
    private Statut statut;

    public Chauffeur() {}

    public Chauffeur(String nomChauffeur, String prenomChauffeur, String telephoneChauffeur,
                      String permisNumero, LocalDate dateEmbauche) {
        this.nomChauffeur = nomChauffeur;
        this.prenomChauffeur = prenomChauffeur;
        this.telephoneChauffeur = telephoneChauffeur;
        this.permisNumero = permisNumero;
        this.dateEmbauche = dateEmbauche;
        this.statut = Statut.DISPONIBLE;
    }

    public int getIdChauffeur() { return idChauffeur; }
    public void setIdChauffeur(int idChauffeur) { this.idChauffeur = idChauffeur; }

    public String getNomChauffeur() { return nomChauffeur; }
    public void setNomChauffeur(String nomChauffeur) { this.nomChauffeur = nomChauffeur; }

    public String getPrenomChauffeur() { return prenomChauffeur; }
    public void setPrenomChauffeur(String prenomChauffeur) { this.prenomChauffeur = prenomChauffeur; }

    public String getTelephoneChauffeur() { return telephoneChauffeur; }
    public void setTelephoneChauffeur(String telephoneChauffeur) { this.telephoneChauffeur = telephoneChauffeur; }

    public String getPermisNumero() { return permisNumero; }
    public void setPermisNumero(String permisNumero) { this.permisNumero = permisNumero; }

    public LocalDate getDateEmbauche() { return dateEmbauche; }
    public void setDateEmbauche(LocalDate dateEmbauche) { this.dateEmbauche = dateEmbauche; }

    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }

    @Override
    public String toString() {
        return String.format("[%d] %s %s - permis %s - %s",
                idChauffeur, prenomChauffeur, nomChauffeur, permisNumero, statut);
    }
}
