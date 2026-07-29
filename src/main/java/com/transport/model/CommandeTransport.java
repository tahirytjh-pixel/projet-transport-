package com.transport.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CommandeTransport {
    public enum Statut { EN_ATTENTE, CONFIRMEE, EN_COURS, LIVREE, ANNULEE }

    private int idCommande;
    private String numeroCommande;
    private int idClient;
    private int idMarchandise;
    private String lieuDepart;
    private String lieuDestination;
    private LocalDate dateCommande;
    private LocalDate dateLivraisonSouhaiteeParClient;
    private BigDecimal prixTransport;
    private Statut statutCommande;
    private String commentaire;

    public CommandeTransport() {}

    public CommandeTransport(String numeroCommande, int idClient, int idMarchandise, String lieuDepart,
                              String lieuDestination, LocalDate dateCommande,
                              LocalDate dateLivraisonSouhaiteeParClient, BigDecimal prixTransport,
                              String commentaire) {
        this.numeroCommande = numeroCommande;
        this.idClient = idClient;
        this.idMarchandise = idMarchandise;
        this.lieuDepart = lieuDepart;
        this.lieuDestination = lieuDestination;
        this.dateCommande = dateCommande;
        this.dateLivraisonSouhaiteeParClient = dateLivraisonSouhaiteeParClient;
        this.prixTransport = prixTransport;
        this.commentaire = commentaire;
        this.statutCommande = Statut.EN_ATTENTE;
    }

    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int idCommande) { this.idCommande = idCommande; }

    public String getNumeroCommande() { return numeroCommande; }
    public void setNumeroCommande(String numeroCommande) { this.numeroCommande = numeroCommande; }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public int getIdMarchandise() { return idMarchandise; }
    public void setIdMarchandise(int idMarchandise) { this.idMarchandise = idMarchandise; }

    public String getLieuDepart() { return lieuDepart; }
    public void setLieuDepart(String lieuDepart) { this.lieuDepart = lieuDepart; }

    public String getLieuDestination() { return lieuDestination; }
    public void setLieuDestination(String lieuDestination) { this.lieuDestination = lieuDestination; }

    public LocalDate getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDate dateCommande) { this.dateCommande = dateCommande; }

    public LocalDate getDateLivraisonSouhaiteeParClient() { return dateLivraisonSouhaiteeParClient; }
    public void setDateLivraisonSouhaiteeParClient(LocalDate d) { this.dateLivraisonSouhaiteeParClient = d; }

    public BigDecimal getPrixTransport() { return prixTransport; }
    public void setPrixTransport(BigDecimal prixTransport) { this.prixTransport = prixTransport; }

    public Statut getStatutCommande() { return statutCommande; }
    public void setStatutCommande(Statut statutCommande) { this.statutCommande = statutCommande; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    @Override
    public String toString() {
        return String.format("[%d] %s - %s -> %s - prix: %s - statut: %s",
                idCommande, numeroCommande, lieuDepart, lieuDestination, prixTransport, statutCommande);
    }
}
