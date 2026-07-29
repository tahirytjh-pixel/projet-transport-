package com.transport.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Paiement {
    public enum Statut { PAYE, PARTIEL, IMPAYE }

    private int idPaiement;
    private String numeroPaiement;
    private int idCommande;
    private LocalDate datePaiement;
    private BigDecimal montant;
    private String modePaiement;
    private String referenceTransaction;
    private Statut statutPaiement;

    public Paiement() {}

    public Paiement(String numeroPaiement, int idCommande, LocalDate datePaiement, BigDecimal montant,
                     String modePaiement, String referenceTransaction, Statut statutPaiement) {
        this.numeroPaiement = numeroPaiement;
        this.idCommande = idCommande;
        this.datePaiement = datePaiement;
        this.montant = montant;
        this.modePaiement = modePaiement;
        this.referenceTransaction = referenceTransaction;
        this.statutPaiement = statutPaiement;
    }

    public int getIdPaiement() { return idPaiement; }
    public void setIdPaiement(int idPaiement) { this.idPaiement = idPaiement; }

    public String getNumeroPaiement() { return numeroPaiement; }
    public void setNumeroPaiement(String numeroPaiement) { this.numeroPaiement = numeroPaiement; }

    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int idCommande) { this.idCommande = idCommande; }

    public LocalDate getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDate datePaiement) { this.datePaiement = datePaiement; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }

    public String getReferenceTransaction() { return referenceTransaction; }
    public void setReferenceTransaction(String referenceTransaction) { this.referenceTransaction = referenceTransaction; }

    public Statut getStatutPaiement() { return statutPaiement; }
    public void setStatutPaiement(Statut statutPaiement) { this.statutPaiement = statutPaiement; }

    @Override
    public String toString() {
        return String.format("[%d] %s - commande=%d - %s - montant: %s - %s",
                idPaiement, numeroPaiement, idCommande, datePaiement, montant, statutPaiement);
    }
}
