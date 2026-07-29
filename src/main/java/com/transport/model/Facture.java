package com.transport.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Facture {
    private int idFacture;
    private String numeroFacture;
    private int idCommande;
    private LocalDate dateEdition;
    private BigDecimal montantTotal;
    private String fichierPdf;

    public Facture() {}

    public Facture(String numeroFacture, int idCommande, LocalDate dateEdition,
                    BigDecimal montantTotal, String fichierPdf) {
        this.numeroFacture = numeroFacture;
        this.idCommande = idCommande;
        this.dateEdition = dateEdition;
        this.montantTotal = montantTotal;
        this.fichierPdf = fichierPdf;
    }

    public int getIdFacture() { return idFacture; }
    public void setIdFacture(int idFacture) { this.idFacture = idFacture; }

    public String getNumeroFacture() { return numeroFacture; }
    public void setNumeroFacture(String numeroFacture) { this.numeroFacture = numeroFacture; }

    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int idCommande) { this.idCommande = idCommande; }

    public LocalDate getDateEdition() { return dateEdition; }
    public void setDateEdition(LocalDate dateEdition) { this.dateEdition = dateEdition; }

    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }

    public String getFichierPdf() { return fichierPdf; }
    public void setFichierPdf(String fichierPdf) { this.fichierPdf = fichierPdf; }

    @Override
    public String toString() {
        return String.format("[%d] %s - commande=%d - %s - total: %s",
                idFacture, numeroFacture, idCommande, dateEdition, montantTotal);
    }
}
