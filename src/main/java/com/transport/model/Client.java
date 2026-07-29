package com.transport.model;

public class Client {
    private int idClient;
    private String numeroClient;
    private String nomClient;
    private String adresse;
    private String email;
    private String telephone;
    private boolean bloque;

    public Client() {}

    public Client(String numeroClient, String nomClient, String adresse, String email, String telephone) {
        this.numeroClient = numeroClient;
        this.nomClient = nomClient;
        this.adresse = adresse;
        this.email = email;
        this.telephone = telephone;
        this.bloque = false;
    }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public String getNumeroClient() { return numeroClient; }
    public void setNumeroClient(String numeroClient) { this.numeroClient = numeroClient; }

    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public boolean isBloque() { return bloque; }
    public void setBloque(boolean bloque) { this.bloque = bloque; }

    @Override
    public String toString() {
        return String.format("[%d] %s - %s (tel: %s)%s",
                idClient, numeroClient, nomClient, telephone, bloque ? " [BLOQUE]" : "");
    }
}
