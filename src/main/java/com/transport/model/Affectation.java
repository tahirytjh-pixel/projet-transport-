package com.transport.model;

import java.time.LocalDateTime;

public class Affectation {
    public enum StatutLivraison { PLANIFIEE, EN_COURS, LIVREE, RETARDEE }

    private int idAffectation;
    private int idCommande;
    private int idCamion;
    private int idChauffeur;
    private LocalDateTime dateDepartReelle;
    private LocalDateTime dateLivraisonPrevue;
    private LocalDateTime dateLivraisonReelle;
    private StatutLivraison statutLivraison;

    public Affectation() {}

    public Affectation(int idCommande, int idCamion, int idChauffeur, LocalDateTime dateLivraisonPrevue) {
        this.idCommande = idCommande;
        this.idCamion = idCamion;
        this.idChauffeur = idChauffeur;
        this.dateLivraisonPrevue = dateLivraisonPrevue;
        this.statutLivraison = StatutLivraison.PLANIFIEE;
    }

    public int getIdAffectation() { return idAffectation; }
    public void setIdAffectation(int idAffectation) { this.idAffectation = idAffectation; }

    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int idCommande) { this.idCommande = idCommande; }

    public int getIdCamion() { return idCamion; }
    public void setIdCamion(int idCamion) { this.idCamion = idCamion; }

    public int getIdChauffeur() { return idChauffeur; }
    public void setIdChauffeur(int idChauffeur) { this.idChauffeur = idChauffeur; }

    public LocalDateTime getDateDepartReelle() { return dateDepartReelle; }
    public void setDateDepartReelle(LocalDateTime d) { this.dateDepartReelle = d; }

    public LocalDateTime getDateLivraisonPrevue() { return dateLivraisonPrevue; }
    public void setDateLivraisonPrevue(LocalDateTime d) { this.dateLivraisonPrevue = d; }

    public LocalDateTime getDateLivraisonReelle() { return dateLivraisonReelle; }
    public void setDateLivraisonReelle(LocalDateTime d) { this.dateLivraisonReelle = d; }

    public StatutLivraison getStatutLivraison() { return statutLivraison; }
    public void setStatutLivraison(StatutLivraison statutLivraison) { this.statutLivraison = statutLivraison; }

    @Override
    public String toString() {
        return String.format("[%d] commande=%d camion=%d chauffeur=%d - %s",
                idAffectation, idCommande, idCamion, idChauffeur, statutLivraison);
    }
}
