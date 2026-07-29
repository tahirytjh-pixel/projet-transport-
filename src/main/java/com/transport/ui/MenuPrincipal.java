package com.transport.ui;

import com.transport.dao.*;
import com.transport.model.*;
import com.transport.service.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class MenuPrincipal {

    private final Scanner sc = new Scanner(System.in);
    private final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ClientService clientService = new ClientService();
    private final CommandeService commandeService = new CommandeService();
    private final AffectationService affectationService = new AffectationService();
    private final PaiementService paiementService = new PaiementService();
    private final FactureService factureService = new FactureService();
    private final StatistiqueService statistiqueService = new StatistiqueService();

    private final CamionDAO camionDAO = new CamionDAO();
    private final ChauffeurDAO chauffeurDAO = new ChauffeurDAO();
    private final MarchandiseDAO marchandiseDAO = new MarchandiseDAO();
    private final AffectationDAO affectationDAO = new AffectationDAO();

    public void demarrer() {
        boolean continuer = true;
        while (continuer) {
            afficherMenuPrincipal();
            String choix = sc.nextLine().trim();
            try {
                switch (choix) {
                    case "1": menuClients(); break;
                    case "2": menuCamions(); break;
                    case "3": menuChauffeurs(); break;
                    case "4": menuMarchandises(); break;
                    case "5": menuCommandes(); break;
                    case "6": menuAffectations(); break;
                    case "7": menuPaiementsFactures(); break;
                    case "8": menuStatistiques(); break;
                    case "0": continuer = false; break;
                    default: System.out.println("Choix invalide.");
                }
            } catch (SQLException e) {
                System.out.println("Erreur base de donnees : " + e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Regle de gestion : " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Erreur inattendue : " + e.getMessage());
            }
        }
        System.out.println("Au revoir !");
    }

    private void afficherMenuPrincipal() {
        System.out.println("\n===== GESTION DE TRANSPORT DE MARCHANDISES =====");
        System.out.println("1. Gestion des clients");
        System.out.println("2. Gestion des camions");
        System.out.println("3. Gestion des chauffeurs");
        System.out.println("4. Gestion des marchandises");
        System.out.println("5. Gestion des commandes");
        System.out.println("6. Affectations (camion + chauffeur)");
        System.out.println("7. Paiements et factures");
        System.out.println("8. Etats et statistiques");
        System.out.println("0. Quitter");
        System.out.print("Votre choix : ");
    }

    // ================= CLIENTS =================
    private void menuClients() throws SQLException {
        System.out.println("\n-- Clients --");
        System.out.println("1.Ajouter 2.Modifier 3.Supprimer 4.Lister 5.Rechercher par nom 0.Retour");
        System.out.print("Choix : ");
        switch (sc.nextLine().trim()) {
            case "1": {
                System.out.print("Numero client : "); String num = sc.nextLine();
                System.out.print("Nom : "); String nom = sc.nextLine();
                System.out.print("Adresse : "); String adr = sc.nextLine();
                System.out.print("Email : "); String email = sc.nextLine();
                System.out.print("Telephone : "); String tel = sc.nextLine();
                Client c = clientService.creerClient(num, nom, adr, email, tel);
                System.out.println("Client cree : " + c);
                break;
            }
            case "2": {
                System.out.print("ID client a modifier : "); int id = Integer.parseInt(sc.nextLine());
                Client c = clientService.trouverParId(id);
                if (c == null) { System.out.println("Introuvable."); break; }
                System.out.print("Nouveau nom (" + c.getNomClient() + ") : "); String nom = sc.nextLine();
                if (!nom.isBlank()) c.setNomClient(nom);
                System.out.print("Nouvelle adresse (" + c.getAdresse() + ") : "); String adr = sc.nextLine();
                if (!adr.isBlank()) c.setAdresse(adr);
                System.out.print("Nouveau telephone (" + c.getTelephone() + ") : "); String tel = sc.nextLine();
                if (!tel.isBlank()) c.setTelephone(tel);
                System.out.println(clientService.modifierClient(c) ? "Modifie." : "Echec.");
                break;
            }
            case "3": {
                System.out.print("ID client a supprimer : "); int id = Integer.parseInt(sc.nextLine());
                System.out.println(clientService.supprimerClient(id) ? "Supprime." : "Echec.");
                break;
            }
            case "4": {
                for (Client c : clientService.listerTout()) System.out.println(c);
                break;
            }
            case "5": {
                System.out.print("Nom (ou partie) : "); String nom = sc.nextLine();
                for (Client c : clientService.rechercherParNom(nom)) System.out.println(c);
                break;
            }
            default: break;
        }
    }

    // ================= CAMIONS =================
    private void menuCamions() throws SQLException {
        System.out.println("\n-- Camions --");
        System.out.println("1.Ajouter 2.Modifier 3.Supprimer 4.Lister 5.Disponibles 0.Retour");
        System.out.print("Choix : ");
        switch (sc.nextLine().trim()) {
            case "1": {
                System.out.print("Numero camion : "); String num = sc.nextLine();
                System.out.print("Immatriculation : "); String imm = sc.nextLine();
                System.out.print("Type : "); String type = sc.nextLine();
                System.out.print("Capacite (tonnes) : "); BigDecimal cap = new BigDecimal(sc.nextLine());
                System.out.print("Volume (m3) : "); BigDecimal vol = new BigDecimal(sc.nextLine());
                Camion camion = new Camion(num, imm, type, cap, vol);
                camionDAO.creer(camion);
                System.out.println("Camion cree : " + camion);
                break;
            }
            case "2": {
                System.out.print("ID camion : "); int id = Integer.parseInt(sc.nextLine());
                Camion c = camionDAO.trouverParId(id);
                if (c == null) { System.out.println("Introuvable."); break; }
                System.out.print("Statut (disponible/en mission/en reparation) [" + c.getStatutCamion() + "] : ");
                String statut = sc.nextLine();
                if (!statut.isBlank()) {
                    if (statut.equalsIgnoreCase("disponible")) c.setStatutCamion(Camion.Statut.DISPONIBLE);
                    else if (statut.equalsIgnoreCase("en mission")) c.setStatutCamion(Camion.Statut.EN_MISSION);
                    else if (statut.equalsIgnoreCase("en reparation")) c.setStatutCamion(Camion.Statut.EN_REPARATION);
                }
                System.out.println(camionDAO.modifier(c) ? "Modifie." : "Echec.");
                break;
            }
            case "3": {
                System.out.print("ID camion a supprimer : "); int id = Integer.parseInt(sc.nextLine());
                System.out.println(camionDAO.supprimer(id) ? "Supprime." : "Echec.");
                break;
            }
            case "4": {
                for (Camion c : camionDAO.listerTout()) System.out.println(c);
                break;
            }
            case "5": {
                for (Camion c : camionDAO.listerDisponibles()) System.out.println(c);
                break;
            }
            default: break;
        }
    }

    // ================= CHAUFFEURS =================
    private void menuChauffeurs() throws SQLException {
        System.out.println("\n-- Chauffeurs --");
        System.out.println("1.Ajouter 2.Modifier 3.Supprimer 4.Lister 5.Disponibles 0.Retour");
        System.out.print("Choix : ");
        switch (sc.nextLine().trim()) {
            case "1": {
                System.out.print("Nom : "); String nom = sc.nextLine();
                System.out.print("Prenom : "); String prenom = sc.nextLine();
                System.out.print("Telephone : "); String tel = sc.nextLine();
                System.out.print("Numero de permis : "); String permis = sc.nextLine();
                System.out.print("Date d'embauche (yyyy-MM-dd) : "); LocalDate date = LocalDate.parse(sc.nextLine(), FMT_DATE);
                Chauffeur ch = new Chauffeur(nom, prenom, tel, permis, date);
                chauffeurDAO.creer(ch);
                System.out.println("Chauffeur cree : " + ch);
                break;
            }
            case "2": {
                System.out.print("ID chauffeur : "); int id = Integer.parseInt(sc.nextLine());
                Chauffeur ch = chauffeurDAO.trouverParId(id);
                if (ch == null) { System.out.println("Introuvable."); break; }
                System.out.print("Statut (Disponible/En Mission/Absent) [" + ch.getStatut() + "] : ");
                String statut = sc.nextLine();
                if (statut.equalsIgnoreCase("Disponible")) ch.setStatut(Chauffeur.Statut.DISPONIBLE);
                else if (statut.equalsIgnoreCase("En Mission")) ch.setStatut(Chauffeur.Statut.EN_MISSION);
                else if (statut.equalsIgnoreCase("Absent")) ch.setStatut(Chauffeur.Statut.ABSENT);
                System.out.println(chauffeurDAO.modifier(ch) ? "Modifie." : "Echec.");
                break;
            }
            case "3": {
                System.out.print("ID chauffeur a supprimer : "); int id = Integer.parseInt(sc.nextLine());
                System.out.println(chauffeurDAO.supprimer(id) ? "Supprime." : "Echec.");
                break;
            }
            case "4": {
                for (Chauffeur ch : chauffeurDAO.listerTout()) System.out.println(ch);
                break;
            }
            case "5": {
                for (Chauffeur ch : chauffeurDAO.listerDisponibles()) System.out.println(ch);
                break;
            }
            default: break;
        }
    }

    // ================= MARCHANDISES =================
    private void menuMarchandises() throws SQLException {
        System.out.println("\n-- Marchandises --");
        System.out.println("1.Ajouter 2.Modifier 3.Supprimer 4.Lister 0.Retour");
        System.out.print("Choix : ");
        switch (sc.nextLine().trim()) {
            case "1": {
                System.out.print("Numero marchandise : "); String num = sc.nextLine();
                System.out.print("Designation : "); String des = sc.nextLine();
                System.out.print("Poids (kg) : "); BigDecimal poids = new BigDecimal(sc.nextLine());
                System.out.print("Volume (m3) : "); BigDecimal vol = new BigDecimal(sc.nextLine());
                System.out.print("Type (alimentaire/fragile/standard/dangereuse) : ");
                Marchandise.Type type = Marchandise.Type.valueOf(sc.nextLine().trim().toUpperCase());
                System.out.print("Instructions particulieres : "); String instr = sc.nextLine();
                if (poids.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Regle de gestion : poids_kg doit etre > 0."); break;
                }
                Marchandise m = new Marchandise(num, des, poids, vol, type, instr);
                marchandiseDAO.creer(m);
                System.out.println("Marchandise creee : " + m);
                break;
            }
            case "2": {
                System.out.print("ID marchandise : "); int id = Integer.parseInt(sc.nextLine());
                Marchandise m = marchandiseDAO.trouverParId(id);
                if (m == null) { System.out.println("Introuvable."); break; }
                System.out.print("Nouvelle designation (" + m.getDesignation() + ") : "); String des = sc.nextLine();
                if (!des.isBlank()) m.setDesignation(des);
                System.out.println(marchandiseDAO.modifier(m) ? "Modifie." : "Echec.");
                break;
            }
            case "3": {
                System.out.print("ID marchandise a supprimer : "); int id = Integer.parseInt(sc.nextLine());
                System.out.println(marchandiseDAO.supprimer(id) ? "Supprime." : "Echec.");
                break;
            }
            case "4": {
                for (Marchandise m : marchandiseDAO.listerTout()) System.out.println(m);
                break;
            }
            default: break;
        }
    }

    // ================= COMMANDES =================
    private void menuCommandes() throws SQLException {
        System.out.println("\n-- Commandes de transport --");
        System.out.println("1.Creer 2.Annuler 3.Changer statut 4.Rechercher par numero");
        System.out.println("5.Historique client 6.Transports par camion 7.Par periode 8.Lister tout 0.Retour");
        System.out.print("Choix : ");
        switch (sc.nextLine().trim()) {
            case "1": {
                System.out.print("Numero commande : "); String num = sc.nextLine();
                System.out.print("ID client : "); int idClient = Integer.parseInt(sc.nextLine());
                System.out.print("ID marchandise : "); int idMarch = Integer.parseInt(sc.nextLine());
                System.out.print("Lieu de depart : "); String depart = sc.nextLine();
                System.out.print("Lieu de destination : "); String dest = sc.nextLine();
                System.out.print("Date commande (yyyy-MM-dd) : "); LocalDate dc = LocalDate.parse(sc.nextLine(), FMT_DATE);
                System.out.print("Date livraison souhaitee (yyyy-MM-dd) : "); LocalDate dl = LocalDate.parse(sc.nextLine(), FMT_DATE);
                System.out.print("Prix transport : "); BigDecimal prix = new BigDecimal(sc.nextLine());
                System.out.print("Commentaire : "); String comm = sc.nextLine();

                if (dc.isAfter(dl)) {
                    System.out.println("Regle de gestion : la date de livraison souhaitee doit etre >= date de commande.");
                    break;
                }

                CommandeTransport c = commandeService.creerCommande(num, idClient, idMarch, depart, dest, dc, dl, prix, comm);
                System.out.println("Commande creee (statut En attente) : " + c);
                break;
            }
            case "2": {
                System.out.print("ID commande a annuler : "); int id = Integer.parseInt(sc.nextLine());
                commandeService.annulerCommande(id, affectationDAO);
                System.out.println("Commande annulee.");
                break;
            }
            case "3": {
                System.out.print("ID commande : "); int id = Integer.parseInt(sc.nextLine());
                System.out.print("Nouveau statut (En attente/Confirmee/En cours/Livree/Annulee) : ");
                String s = sc.nextLine().trim();
                CommandeTransport.Statut statut = mapperStatutCommande(s);
                commandeService.changerStatut(id, statut);
                System.out.println("Statut mis a jour.");
                break;
            }
            case "4": {
                System.out.print("Numero de commande : "); String num = sc.nextLine();
                CommandeTransport c = commandeService.trouverParNumero(num);
                System.out.println(c != null ? c : "Introuvable.");
                break;
            }
            case "5": {
                System.out.print("ID client : "); int id = Integer.parseInt(sc.nextLine());
                for (CommandeTransport c : commandeService.historiqueClient(id)) System.out.println(c);
                break;
            }
            case "6": {
                System.out.print("ID camion : "); int id = Integer.parseInt(sc.nextLine());
                for (CommandeTransport c : commandeService.transportsParCamion(id)) System.out.println(c);
                break;
            }
            case "7": {
                System.out.print("Date debut (yyyy-MM-dd) : "); LocalDate debut = LocalDate.parse(sc.nextLine(), FMT_DATE);
                System.out.print("Date fin (yyyy-MM-dd) : "); LocalDate fin = LocalDate.parse(sc.nextLine(), FMT_DATE);
                System.out.print("Par date de livraison ? (o/n) : "); boolean parLivraison = sc.nextLine().trim().equalsIgnoreCase("o");
                for (CommandeTransport c : commandeService.parPeriode(debut, fin, parLivraison)) System.out.println(c);
                break;
            }
            case "8": {
                for (CommandeTransport c : commandeService.listerTout()) System.out.println(c);
                break;
            }
            default: break;
        }
    }

    private CommandeTransport.Statut mapperStatutCommande(String s) {
        if (s.equalsIgnoreCase("Confirmee")) return CommandeTransport.Statut.CONFIRMEE;
        if (s.equalsIgnoreCase("En cours")) return CommandeTransport.Statut.EN_COURS;
        if (s.equalsIgnoreCase("Livree")) return CommandeTransport.Statut.LIVREE;
        if (s.equalsIgnoreCase("Annulee")) return CommandeTransport.Statut.ANNULEE;
        return CommandeTransport.Statut.EN_ATTENTE;
    }

    // ================= AFFECTATIONS =================
    private void menuAffectations() throws SQLException {
        System.out.println("\n-- Affectations --");
        System.out.println("1.Affecter camion+chauffeur 2.Demarrer mission 3.Terminer mission 4.Lister 0.Retour");
        System.out.print("Choix : ");
        switch (sc.nextLine().trim()) {
            case "1": {
                System.out.print("ID commande : "); int idCommande = Integer.parseInt(sc.nextLine());
                System.out.print("ID camion : "); int idCamion = Integer.parseInt(sc.nextLine());
                System.out.print("ID chauffeur : "); int idChauffeur = Integer.parseInt(sc.nextLine());
                System.out.print("Date livraison prevue (yyyy-MM-dd HH:mm) : ");
                LocalDateTime dlp = LocalDateTime.parse(sc.nextLine().replace(" ", "T"));
                Affectation a = affectationService.affecter(idCommande, idCamion, idChauffeur, dlp);
                System.out.println("Affectation creee : " + a);
                break;
            }
            case "2": {
                System.out.print("ID affectation : "); int idAff = Integer.parseInt(sc.nextLine());
                System.out.print("ID commande liee : "); int idCommande = Integer.parseInt(sc.nextLine());
                affectationService.demarrerMission(idAff, idCommande);
                System.out.println("Mission demarree.");
                break;
            }
            case "3": {
                System.out.print("ID affectation : "); int idAff = Integer.parseInt(sc.nextLine());
                System.out.print("ID commande : "); int idCommande = Integer.parseInt(sc.nextLine());
                System.out.print("ID camion : "); int idCamion = Integer.parseInt(sc.nextLine());
                System.out.print("ID chauffeur : "); int idChauffeur = Integer.parseInt(sc.nextLine());
                Affectation existante = affectationDAO.trouverParId(idAff);
                System.out.print("Date livraison reelle (yyyy-MM-dd HH:mm) : ");
                LocalDateTime dlr = LocalDateTime.parse(sc.nextLine().replace(" ", "T"));
                affectationService.terminerMission(idAff, idCommande, idCamion, idChauffeur,
                        existante != null ? existante.getDateDepartReelle() : null, dlr);
                System.out.println("Mission terminee, livraison enregistree.");
                break;
            }
            case "4": {
                for (Affectation a : affectationDAO.listerTout()) System.out.println(a);
                break;
            }
            default: break;
        }
    }

    // ================= PAIEMENTS & FACTURES =================
    private void menuPaiementsFactures() throws Exception {
        System.out.println("\n-- Paiements et factures --");
        System.out.println("1.Enregistrer paiement 2.Historique paiements (commande) 3.Historique paiements (client)");
        System.out.println("4.Editer facture 5.Factures d'une commande 0.Retour");
        System.out.print("Choix : ");
        switch (sc.nextLine().trim()) {
            case "1": {
                System.out.print("Numero paiement : "); String num = sc.nextLine();
                System.out.print("ID commande : "); int idCommande = Integer.parseInt(sc.nextLine());
                System.out.print("Date paiement (yyyy-MM-dd) : "); LocalDate date = LocalDate.parse(sc.nextLine(), FMT_DATE);
                System.out.print("Montant : "); BigDecimal montant = new BigDecimal(sc.nextLine());
                System.out.print("Mode de paiement : "); String mode = sc.nextLine();
                System.out.print("Reference transaction : "); String ref = sc.nextLine();
                Paiement p = paiementService.enregistrerPaiement(num, idCommande, date, montant, mode, ref);
                System.out.println("Paiement enregistre : " + p);
                break;
            }
            case "2": {
                System.out.print("ID commande : "); int id = Integer.parseInt(sc.nextLine());
                for (Paiement p : paiementService.historiqueParCommande(id)) System.out.println(p);
                break;
            }
            case "3": {
                System.out.print("ID client : "); int id = Integer.parseInt(sc.nextLine());
                for (Paiement p : paiementService.historiqueParClient(id)) System.out.println(p);
                break;
            }
            case "4": {
                System.out.print("Numero facture : "); String num = sc.nextLine();
                System.out.print("ID commande : "); int idCommande = Integer.parseInt(sc.nextLine());
                Facture f = factureService.editerFacture(num, idCommande);
                System.out.println("Facture editee : " + f + " -> fichier : " + f.getFichierPdf());
                break;
            }
            case "5": {
                System.out.print("ID commande : "); int id = Integer.parseInt(sc.nextLine());
                for (Facture f : new FactureDAO().parCommande(id)) System.out.println(f);
                break;
            }
            default: break;
        }
    }

    // ================= STATISTIQUES =================
    private void menuStatistiques() throws SQLException {
        System.out.println("\n-- Etats et statistiques --");
        System.out.println("1.Transports entre deux dates 2.Marchandises livrees 3.Transports en cours");
        System.out.println("4.CA par annee 5.CA par mois 6.Classement clients (nb commandes)");
        System.out.println("7.Classement clients (CA) 8.Classement camions (utilisation) 0.Retour");
        System.out.print("Choix : ");
        switch (sc.nextLine().trim()) {
            case "1": {
                System.out.print("Date debut (yyyy-MM-dd) : "); LocalDate debut = LocalDate.parse(sc.nextLine(), FMT_DATE);
                System.out.print("Date fin (yyyy-MM-dd) : "); LocalDate fin = LocalDate.parse(sc.nextLine(), FMT_DATE);
                for (CommandeTransport c : statistiqueService.transportsEntreDeuxDates(debut, fin)) System.out.println(c);
                break;
            }
            case "2": {
                for (CommandeTransport c : statistiqueService.marchandisesLivrees()) System.out.println(c);
                break;
            }
            case "3": {
                for (CommandeTransport c : statistiqueService.transportsEnCours()) System.out.println(c);
                break;
            }
            case "4": {
                System.out.print("Annee : "); int annee = Integer.parseInt(sc.nextLine());
                System.out.println("CA " + annee + " : " + statistiqueService.chiffreAffairesAnnuel(annee));
                break;
            }
            case "5": {
                System.out.print("Annee : "); int annee = Integer.parseInt(sc.nextLine());
                for (Object[] ligne : statistiqueService.chiffreAffairesMensuel(annee)) {
                    System.out.println("Mois " + ligne[0] + " : " + ligne[1]);
                }
                break;
            }
            case "6": {
                for (Object[] ligne : statistiqueService.classementClientsParNombreCommandes()) {
                    System.out.println(ligne[0] + " : " + ligne[1] + " commande(s)");
                }
                break;
            }
            case "7": {
                for (Object[] ligne : statistiqueService.classementClientsParCA()) {
                    System.out.println(ligne[0] + " : " + ligne[1]);
                }
                break;
            }
            case "8": {
                for (Object[] ligne : statistiqueService.classementCamionsParUtilisation()) {
                    System.out.println(ligne[0] + " : " + ligne[1] + " affectation(s)");
                }
                break;
            }
            default: break;
        }
    }
}
