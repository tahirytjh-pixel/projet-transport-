package com.transport.model;

import java.math.BigDecimal;

public class Camion {
    public enum Statut { DISPONIBLE, EN_MISSION, EN_REPARATION }

    private int idCamion;
    private String numeroCamion;
    private String immatriculation;
    private String typeCamion;
    private BigDecimal capaciteTonnes;
    private BigDecimal volumeM3;
    private Statut statutCamion;

    public Camion() {}

    public Camion(String numeroCamion, String immatriculation, String typeCamion,
                  BigDecimal capaciteTonnes, BigDecimal volumeM3) {
        this.numeroCamion = numeroCamion;
        this.immatriculation = immatriculation;
        this.typeCamion = typeCamion;
        this.capaciteTonnes = capaciteTonnes;
        this.volumeM3 = volumeM3;
        this.statutCamion = Statut.DISPONIBLE;
    }

    public int getIdCamion() { return idCamion; }
    public void setIdCamion(int idCamion) { this.idCamion = idCamion; }

    public String getNumeroCamion() { return numeroCamion; }
    public void setNumeroCamion(String numeroCamion) { this.numeroCamion = numeroCamion; }

    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }

    public String getTypeCamion() { return typeCamion; }
    public void setTypeCamion(String typeCamion) { this.typeCamion = typeCamion; }

    public BigDecimal getCapaciteTonnes() { return capaciteTonnes; }
    public void setCapaciteTonnes(BigDecimal capaciteTonnes) { this.capaciteTonnes = capaciteTonnes; }

    public BigDecimal getVolumeM3() { return volumeM3; }
    public void setVolumeM3(BigDecimal volumeM3) { this.volumeM3 = volumeM3; }

    public Statut getStatutCamion() { return statutCamion; }
    public void setStatutCamion(Statut statutCamion) { this.statutCamion = statutCamion; }

    @Override
    public String toString() {
        return String.format("[%d] %s (%s) - %s - %s tonnes / %s m3 - %s",
                idCamion, numeroCamion, immatriculation, typeCamion, capaciteTonnes, volumeM3, statutCamion);
    }
}
