package com.transport.model;

import java.math.BigDecimal;

public class Marchandise {
    public enum Type { ALIMENTAIRE, FRAGILE, STANDARD, DANGEREUSE }

    private int idMarchandise;
    private String numeroMarchandise;
    private String designation;
    private BigDecimal poidsKg;
    private BigDecimal volumeM3;
    private Type typeMarchandise;
    private String instructionsParticulieres;

    public Marchandise() {}

    public Marchandise(String numeroMarchandise, String designation, BigDecimal poidsKg,
                        BigDecimal volumeM3, Type typeMarchandise, String instructionsParticulieres) {
        this.numeroMarchandise = numeroMarchandise;
        this.designation = designation;
        this.poidsKg = poidsKg;
        this.volumeM3 = volumeM3;
        this.typeMarchandise = typeMarchandise;
        this.instructionsParticulieres = instructionsParticulieres;
    }

    public int getIdMarchandise() { return idMarchandise; }
    public void setIdMarchandise(int idMarchandise) { this.idMarchandise = idMarchandise; }

    public String getNumeroMarchandise() { return numeroMarchandise; }
    public void setNumeroMarchandise(String numeroMarchandise) { this.numeroMarchandise = numeroMarchandise; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public BigDecimal getPoidsKg() { return poidsKg; }
    public void setPoidsKg(BigDecimal poidsKg) { this.poidsKg = poidsKg; }

    public BigDecimal getVolumeM3() { return volumeM3; }
    public void setVolumeM3(BigDecimal volumeM3) { this.volumeM3 = volumeM3; }

    public Type getTypeMarchandise() { return typeMarchandise; }
    public void setTypeMarchandise(Type typeMarchandise) { this.typeMarchandise = typeMarchandise; }

    public String getInstructionsParticulieres() { return instructionsParticulieres; }
    public void setInstructionsParticulieres(String instructionsParticulieres) { this.instructionsParticulieres = instructionsParticulieres; }

    @Override
    public String toString() {
        return String.format("[%d] %s - %s - %s kg / %s m3 - %s",
                idMarchandise, numeroMarchandise, designation, poidsKg, volumeM3, typeMarchandise);
    }
}
